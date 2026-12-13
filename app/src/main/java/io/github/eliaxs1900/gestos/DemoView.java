// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

import io.github.eliaxs1900.gestos.core.Gesture;
import io.github.eliaxs1900.gestos.core.Script;
import io.github.eliaxs1900.gestos.core.Scripts;

import java.util.ArrayList;
import java.util.List;

/**
 * «Cómo se hace»: una miniatura de la zona de la prueba con los dedos simulados haciendo el
 * gesto, en bucle y más despacio que de verdad. Usa el mismo guion que la autoprueba y las
 * pruebas automáticas, así que lo que se enseña es exactamente lo que se comprueba.
 *
 * <p>Si el sistema tiene las animaciones quitadas (Accesibilidad › Quitar animaciones, o la escala
 * de animación a 0, como en los emuladores de prueba), no se mueve: dibuja de una vez el recorrido
 * de cada dedo, con un aro donde se apoya y un círculo donde se levanta.
 */
public final class DemoView extends View implements Scripts.ChipLayout {
    /** Más lento que de verdad, para que se vea (un toque dura 60 ms). */
    private static final float SLOWER = 2.2f;
    private static final long PAUSE_MS = 900;
    private static final long RIPPLE_MS = 500;

    private final float density;
    private final Paint frame = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint photo = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint finger = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ripple = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint chipPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint zonePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trail = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private Gesture gesture;
    private Script script;
    private long start;
    /** Dónde y cuándo se levantó cada dedo, para dibujar una onda que se apaga. */
    private final List<float[]> ripples = new ArrayList<>();
    private int lastFrame = -1;

    public DemoView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        frame.setStyle(Paint.Style.STROKE);
        frame.setStrokeWidth(1.5f * density);
        frame.setColor(0x33000000);
        photo.setColor(0xFFB3E5FC);
        finger.setColor(0xAA1E88E5);
        ripple.setStyle(Paint.Style.STROKE);
        ripple.setStrokeWidth(2f * density);
        zonePaint.setStyle(Paint.Style.STROKE);
        zonePaint.setStrokeWidth(1.5f * density);
        zonePaint.setColor(0xFFFFD060);
        chipPaint.setColor(0xFFFFCDD2);
        trail.setColor(0x661E88E5);
    }

    public void setGesture(Gesture g) {
        gesture = g;
        script = null;
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        script = null;
    }

    // Fichas en fila en la bandeja de abajo a la izquierda y dos cestas a la derecha, como en la app.
    @Override
    public void chip(int chip, float[] out) {
        float w = getWidth() / 3f;
        out[0] = w * 0.5f + (chip - 1.5f) * w * 0.22f;
        out[1] = getHeight() * 0.7f;
    }

    @Override
    public void zone(int zone, float[] out) {
        out[0] = getWidth() / 3f * (zone + 0.5f);
        out[1] = getHeight() * 0.7f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (gesture == null || getWidth() == 0) {
            return;
        }
        if (script == null) {
            script = Scripts.forGesture(gesture, getWidth(), getHeight(), this);
            start = SystemClock.uptimeMillis();
            lastFrame = -1;
            ripples.clear();
        }
        rect.set(0, 0, getWidth(), getHeight());
        canvas.drawRoundRect(rect, 8f * density, 8f * density, frame);
        drawScene(canvas);
        if (!ValueAnimator.areAnimatorsEnabled()) {
            drawStill(canvas);
            return;
        }

        long cycle = (long) (script.duration() * SLOWER) + PAUSE_MS;
        long now = SystemClock.uptimeMillis();
        long t = (long) (((now - start) % cycle) / SLOWER);
        List<Script.Frame> frames = script.frames();
        int current = -1;
        for (int i = 0; i < frames.size(); i++) {
            if (frames.get(i).time <= t) {
                current = i;
            }
        }
        if (current < lastFrame) {
            ripples.clear();   // empieza otra vuelta
        }
        for (int i = Math.max(0, lastFrame + 1); i <= current; i++) {
            Script.Frame f = frames.get(i);
            if (f.action == Script.UP || f.action == Script.CANCEL) {
                for (int p = 0; p < f.pointers(); p++) {
                    ripples.add(new float[] {f.x[p], f.y[p], now});
                }
            } else if (f.action == Script.POINTER_UP) {
                ripples.add(new float[] {f.x[f.index], f.y[f.index], now});
            }
        }
        lastFrame = current;
        if (current >= 0) {
            Script.Frame f = frames.get(current);
            boolean lifted = f.action == Script.UP || f.action == Script.CANCEL;
            if (!lifted) {
                for (int p = 0; p < f.pointers(); p++) {
                    if (f.action == Script.POINTER_UP && p == f.index) {
                        continue;
                    }
                    canvas.drawCircle(f.x[p], f.y[p], 11f * density, finger);
                }
            }
        }
        for (int i = ripples.size() - 1; i >= 0; i--) {
            float[] r = ripples.get(i);
            float age = (now - (long) r[2]) / (float) RIPPLE_MS;
            if (age >= 1f) {
                ripples.remove(i);
                continue;
            }
            ripple.setColor(0x1E88E5 | ((int) (170 * (1f - age)) << 24));
            canvas.drawCircle(r[0], r[1], (11f + 14f * age) * density, ripple);
        }
        postInvalidateOnAnimation();
    }

    /**
     * El gesto entero, quieto: un punto por cada posición de cada dedo (el recorrido), un aro
     * donde se apoya cada dedo y un círculo lleno donde se levanta.
     */
    private void drawStill(Canvas canvas) {
        List<Script.Frame> frames = script.frames();
        ripple.setColor(0xAA1E88E5);
        for (Script.Frame f : frames) {
            for (int p = 0; p < f.pointers(); p++) {
                canvas.drawCircle(f.x[p], f.y[p], 2.5f * density, trail);
            }
        }
        for (Script.Frame f : frames) {
            switch (f.action) {
                case Script.DOWN:
                    canvas.drawCircle(f.x[0], f.y[0], 11f * density, ripple);
                    break;
                case Script.POINTER_DOWN:
                    canvas.drawCircle(f.x[f.index], f.y[f.index], 11f * density, ripple);
                    break;
                case Script.POINTER_UP:
                    canvas.drawCircle(f.x[f.index], f.y[f.index], 8f * density, finger);
                    break;
                case Script.UP:
                case Script.CANCEL:
                    for (int p = 0; p < f.pointers(); p++) {
                        canvas.drawCircle(f.x[p], f.y[p], 8f * density, finger);
                    }
                    break;
                default:
                    break;
            }
        }
    }

    /** La miniatura de la zona: la foto, las fichas o los bordes. */
    private void drawScene(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        switch (gesture.target) {
            case CHIPS:
                for (int z = 0; z < 3; z++) {
                    rect.set(w / 3f * z + 4 * density, h * 0.5f, w / 3f * (z + 1) - 4 * density, h * 0.9f);
                    canvas.drawRoundRect(rect, 6 * density, 6 * density, zonePaint);
                }
                float[] p = new float[2];
                for (int c = 0; c < 4; c++) {
                    chip(c, p);
                    float s = 7f * density;
                    canvas.drawRect(p[0] - s, p[1] - s, p[0] + s, p[1] + s, chipPaint);
                }
                break;
            case EDGE:
                rect.set(0, 0, 4 * density, h);
                canvas.drawRect(rect, photo);
                rect.set(w - 4 * density, 0, w, h);
                canvas.drawRect(rect, photo);
                break;
            default:
                rect.set(w * 0.3f, h * 0.3f, w * 0.7f, h * 0.7f);
                canvas.drawRoundRect(rect, 4 * density, 4 * density, photo);
                break;
        }
    }
}
