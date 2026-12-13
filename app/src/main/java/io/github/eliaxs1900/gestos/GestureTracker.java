// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.content.Context;
import android.graphics.PointF;
import android.util.SparseArray;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.ViewConfiguration;

import io.github.eliaxs1900.gestos.core.Geometry;
import io.github.eliaxs1900.gestos.core.Gesture;
import io.github.eliaxs1900.gestos.core.GestureClassifier;
import io.github.eliaxs1900.gestos.core.RotationTracker;

import java.util.Locale;

/**
 * Reconoce los gestos de la zona de la foto con los detectores de Android (GestureDetector y
 * ScaleGestureDetector), que son los que usan las apps, y añade lo que ellos no traen: el giro con
 * dos dedos (RotationTracker) y los toques y deslizamientos con varios dedos (GestureClassifier).
 * Mueve la foto y avisa a la sesión.
 *
 * Un «gesto» va del primer dedo que baja (ACTION_DOWN) al último que sube (ACTION_UP), o hasta
 * que Android lo cancela (ACTION_CANCEL), y entonces no cuenta.
 */
final class GestureTracker {
    /** Cambio de tamaño mínimo para que un pellizco cuente (un 6 %). */
    static final float SCALE_MIN_CHANGE = 0.06f;
    /** Desde aquí, un pellizco o un giro que no llega al umbral se avisa como «casi». */
    static final float NEAR_SCALE_CHANGE = 0.02f;
    static final float NEAR_ROTATION_DEG = 5f;

    private final Context context;
    private final Session session;
    private final PhotoCard card;
    private final GestureDetector detector;
    private final ScaleGestureDetector scaler;
    private final RotationTracker rotation = new RotationTracker();
    private final GestureClassifier.Stroke stroke = new GestureClassifier.Stroke();
    private final float panStart;
    private final SparseArray<PointF> downAt = new SparseArray<>();

    /** Dedos del evento que se está tratando (para saber si el zoom empieza con uno o con dos). */
    private int pointers;
    private long downTime;
    private boolean quickScale;
    private float scaleTotal = 1f;
    private boolean doubleTapPending;

    GestureTracker(Context context, PhotoCard card) {
        this.context = context;
        this.session = Session.get(context);
        this.card = card;
        float density = context.getResources().getDisplayMetrics().density;
        stroke.density = density;
        stroke.tapSlopPx = ViewConfiguration.get(context).getScaledTouchSlop() * 2f;
        panStart = 24f * density;
        Listener listener = new Listener();
        detector = new GestureDetector(context, listener);
        detector.setOnDoubleTapListener(listener);
        scaler = new ScaleGestureDetector(context, new ScaleListener());
        scaler.setQuickScaleEnabled(true);
    }

    void onTouchEvent(MotionEvent ev) {
        final int action = ev.getActionMasked();
        pointers = ev.getPointerCount();
        if (action == MotionEvent.ACTION_DOWN) {
            start(ev);
        } else if (action == MotionEvent.ACTION_POINTER_DOWN) {
            int i = ev.getActionIndex();
            downAt.put(ev.getPointerId(i), new PointF(ev.getX(i), ev.getY(i)));
        }
        stroke.maxPointers = Math.max(stroke.maxPointers, pointers);
        measureMovement(ev);
        scaler.onTouchEvent(ev);
        detector.onTouchEvent(ev);
        trackRotation(ev, action);
        if (action == MotionEvent.ACTION_UP) {
            finish(ev, false);
        } else if (action == MotionEvent.ACTION_CANCEL) {
            finish(ev, true);
        }
    }

    private void start(MotionEvent ev) {
        downTime = ev.getEventTime();
        downAt.clear();
        downAt.put(ev.getPointerId(0), new PointF(ev.getX(0), ev.getY(0)));
        float density = stroke.density;
        float slop = stroke.tapSlopPx;
        stroke.maxPointers = 1;
        stroke.durationMs = 0;
        stroke.maxMovePx = 0f;
        stroke.shaped = false;
        stroke.flung = false;
        stroke.flingVx = 0f;
        stroke.flingVy = 0f;
        stroke.panning = false;
        stroke.panPointers = 0;
        stroke.panX = 0f;
        stroke.panY = 0f;
        stroke.density = density;
        stroke.tapSlopPx = slop;
        quickScale = false;
        doubleTapPending = false;
        rotation.reset();
    }

    private void measureMovement(MotionEvent ev) {
        for (int i = 0; i < ev.getPointerCount(); i++) {
            PointF p = downAt.get(ev.getPointerId(i));
            if (p != null) {
                stroke.maxMovePx = Math.max(stroke.maxMovePx, Geometry.distance(p.x, p.y, ev.getX(i), ev.getY(i)));
            }
        }
    }

    // --- giro con dos dedos ----------------------------------------------------------------------

    private void trackRotation(MotionEvent ev, int action) {
        boolean ending = action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL
                || (action == MotionEvent.ACTION_POINTER_UP && pointers - 1 < 2);
        if (ending) {
            if (rotation.isRotating() && action != MotionEvent.ACTION_CANCEL) {
                stroke.shaped = true;
                session.hit(Gesture.ROTATE, rotationText());
            } else if (action != MotionEvent.ACTION_CANCEL && !stroke.shaped
                    && Math.abs(rotation.total()) >= NEAR_ROTATION_DEG) {
                // Casi: dice qué faltó, en vez de no decir nada (como ChromeOS Factory y Checkbox).
                session.note(context.getString(R.string.near_rotate, Math.round(Math.abs(rotation.total()))));
            }
            rotation.reset();
            return;
        }
        if (pointers < 2) {
            return;
        }
        float delta = rotation.update(ev.getPointerId(0), ev.getPointerId(1), ev.getX(0), ev.getY(0),
                ev.getX(1), ev.getY(1), action == MotionEvent.ACTION_MOVE);
        card.rotateBy(delta);
        if (rotation.isRotating()) {
            session.live(rotationText());
        }
    }

    private String rotationText() {
        float total = rotation.total();
        return context.getString(total > 0 ? R.string.msg_rotate_cw : R.string.msg_rotate_ccw, Math.round(Math.abs(total)));
    }

    // --- final del gesto -------------------------------------------------------------------------

    private void finish(MotionEvent ev, boolean cancelled) {
        if (cancelled) {
            session.cancelled(stroke.maxPointers);
            return;
        }
        stroke.durationMs = ev.getEventTime() - downTime;
        GestureClassifier.Outcome o = GestureClassifier.classify(stroke);
        if (o == null) {
            if (stroke.maxPointers >= 2 && !stroke.shaped && stroke.maxMovePx <= stroke.tapSlopPx
                    && stroke.durationMs > GestureClassifier.MULTI_TAP_MAX_MS) {
                session.note(context.getString(R.string.near_tap_n, stroke.maxPointers, (int) stroke.durationMs));
            } else {
                session.endLive();
            }
            return;
        }
        String text;
        switch (o.gesture) {
            case FLING:
                text = context.getString(R.string.msg_fling, Texts.direction(context, o.direction), o.speedDpS);
                break;
            case SWIPE_3:
                text = context.getString(R.string.msg_swipe_n, o.fingers, Texts.direction(context, o.direction));
                break;
            case PAN_2:
                text = o.speedDpS > 0
                        ? context.getString(R.string.msg_swipe_n, 2, Texts.direction(context, o.direction))
                        : context.getString(R.string.msg_drag_n, 2, o.distanceDp);
                break;
            case DRAG:
                text = context.getString(R.string.msg_drag, o.distanceDp);
                break;
            default:
                text = context.getString(R.string.msg_tap_n, o.fingers);
                break;
        }
        session.hit(o.gesture, text);
    }

    private String scaleText() {
        int res = quickScale ? R.string.msg_quick_scale : scaleTotal >= 1f ? R.string.msg_pinch_out : R.string.msg_pinch_in;
        return String.format(Locale.ROOT, context.getString(res), scaleTotal);
    }

    // --- detectores de Android -------------------------------------------------------------------

    private final class Listener extends GestureDetector.SimpleOnGestureListener {
        @Override
        public boolean onDown(MotionEvent e) {
            return true;
        }

        @Override
        public boolean onSingleTapConfirmed(MotionEvent e) {
            session.hit(Gesture.TAP, context.getString(R.string.msg_tap));
            return true;
        }

        @Override
        public boolean onDoubleTap(MotionEvent e) {
            doubleTapPending = true;
            return true;
        }

        @Override
        public boolean onDoubleTapEvent(MotionEvent e) {
            // El doble toque cuenta al levantar el dedo, si no se ha convertido en zoom con un dedo.
            if (e.getActionMasked() == MotionEvent.ACTION_UP && doubleTapPending && !quickScale) {
                doubleTapPending = false;
                card.reset();
                session.hit(Gesture.DOUBLE_TAP, context.getString(R.string.msg_double_tap));
            }
            return true;
        }

        @Override
        public void onLongPress(MotionEvent e) {
            // Android también avisa si el segundo toque de un doble toque se queda pulsado (por
            // ejemplo, en «doble toque y arrastrar»): eso no es una pulsación larga.
            if (doubleTapPending) {
                return;
            }
            session.hit(Gesture.LONG_PRESS, context.getString(R.string.msg_long_press));
        }

        @Override
        public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
            card.translate(-distanceX, -distanceY);
            stroke.panX -= distanceX;
            stroke.panY -= distanceY;
            stroke.panPointers = Math.max(stroke.panPointers, e2.getPointerCount());
            if (!stroke.panning && Math.hypot(stroke.panX, stroke.panY) >= panStart) {
                stroke.panning = true;
            }
            if (stroke.panning && !scaler.isInProgress() && !rotation.isRotating()) {
                int dp = Math.round((float) Math.hypot(stroke.panX, stroke.panY) / stroke.density);
                session.live(stroke.panPointers >= 2
                        ? context.getString(R.string.msg_drag_n, stroke.panPointers, dp)
                        : context.getString(R.string.msg_drag, dp));
            }
            return true;
        }

        @Override
        public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
            stroke.flung = true;
            stroke.flingVx = velocityX;
            stroke.flingVy = velocityY;
            return true;
        }
    }

    private final class ScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener {
        @Override
        public boolean onScaleBegin(ScaleGestureDetector d) {
            // Con un solo dedo, el zoom viene de «doble toque y arrastrar».
            quickScale = pointers == 1;
            scaleTotal = 1f;
            return true;
        }

        @Override
        public boolean onScale(ScaleGestureDetector d) {
            float f = d.getScaleFactor();
            scaleTotal *= f;
            card.scaleBy(f);
            if (Math.abs(scaleTotal - 1f) >= SCALE_MIN_CHANGE / 2f) {
                session.live(scaleText());
            }
            return true;
        }

        @Override
        public void onScaleEnd(ScaleGestureDetector d) {
            if (Math.abs(scaleTotal - 1f) >= SCALE_MIN_CHANGE) {
                stroke.shaped = true;
                Gesture g = quickScale ? Gesture.QUICK_SCALE : scaleTotal > 1f ? Gesture.PINCH_OUT : Gesture.PINCH_IN;
                session.hit(g, scaleText());
            } else if (!quickScale && Math.abs(scaleTotal - 1f) >= NEAR_SCALE_CHANGE) {
                session.note(String.format(Locale.ROOT, context.getString(R.string.near_pinch), scaleTotal));
            }
            scaleTotal = 1f;
        }
    }
}
