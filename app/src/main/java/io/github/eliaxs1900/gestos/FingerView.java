// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.util.SparseArray;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Lienzo que enseña cada dedo: un círculo de su color con su número, su rastro y, si se pide, una
 * cruz que atraviesa la pantalla y una franja de datos arriba (dedos ahora y como mucho,
 * posición, velocidad, presión y tamaño del último dedo que se ha movido, y eventos por segundo),
 * a la manera de «Ubicación del puntero» de las opciones de desarrollador de Android.
 *
 * Al levantar los dedos, su rastro se queda en gris hasta el siguiente toque, para ver el
 * recorrido completo. Si Android cancela los toques (ACTION_CANCEL), se borra todo.
 * Las subclases dibujan debajo de los dedos (drawContent) y reciben cada evento (onTouch).
 */
public class FingerView extends View {
    /** Puntos de rastro que se guardan por dedo. */
    private static final int TRAIL = 64;
    private static final int[] COLORS = {
        0xFF1E88E5, 0xFFE53935, 0xFF43A047, 0xFFFB8C00, 0xFF8E24AA,
        0xFF00ACC1, 0xFFD81B60, 0xFF6D4C41, 0xFF3949AB, 0xFF7CB342,
    };

    /** Un dedo: dónde está, sus datos y su rastro (un anillo de puntos). */
    static final class Finger {
        int id;
        float x;
        float y;
        float pressure;
        float size;
        float touchMajor;
        int tool;
        float vx;
        float vy;
        final float[] tx = new float[TRAIL];
        final float[] ty = new float[TRAIL];
        /** Si el punto llegó agrupado en el historial de un evento (no como su posición actual). */
        final boolean[] historical = new boolean[TRAIL];
        int head;
        int count;

        void add(float px, float py, boolean fromHistory) {
            tx[head] = px;
            ty[head] = py;
            historical[head] = fromHistory;
            head = (head + 1) % TRAIL;
            count = Math.min(count + 1, TRAIL);
        }
    }

    private final SparseArray<Finger> fingers = new SparseArray<>();
    /** Dedos ya levantados de este gesto: su rastro se ve en gris hasta el siguiente toque. */
    private final ArrayList<Finger> lifted = new ArrayList<>();
    /**
     * Dedos que el sistema canceló (ACTION_CANCEL): se ven solo con el contorno y una cruz, para
     * distinguirlos de los que se levantaron (idea de la vista de depuración de libinput).
     */
    private final ArrayList<Finger> cancelled = new ArrayList<>();
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint circle = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trail = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint cross = new Paint();
    private final Paint grid = new Paint();
    private final Paint strip = new Paint();
    private final Paint stripText = new Paint(Paint.ANTI_ALIAS_FLAG);
    protected final float density;
    private VelocityTracker velocity;
    private int lastMoved = -1;
    private int maxHere;
    /** Media móvil del tiempo entre muestras, para las muestras por segundo. */
    private float meanGapMs;
    /** Media móvil de muestras por evento de movimiento: más de 1 si Android las agrupa. */
    private float meanBatch;
    private long lastSampleTime;
    private boolean showData;
    private boolean showCrosshair;
    private boolean showGrid = true;
    private boolean detailed;

    public FingerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = context.getResources().getDisplayMetrics().density;
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(3f * density);
        trail.setStyle(Paint.Style.STROKE);
        trail.setStrokeWidth(3f * density);
        trail.setStrokeCap(Paint.Cap.ROUND);
        label.setTextSize(15f * density);
        label.setFakeBoldText(true);
        label.setTextAlign(Paint.Align.CENTER);
        label.setColor(0xFFFFFFFF);
        cross.setStrokeWidth(1f * density);
        grid.setColor(0x0F000000);
        grid.setStrokeWidth(1f);
        strip.setColor(0xE6263238);
        stripText.setColor(0xFFFFFFFF);
        stripText.setTypeface(android.graphics.Typeface.MONOSPACE);
        stripText.setTextSize(11.5f * density);
    }

    /** La franja de datos de arriba y la cruz de cada dedo, como «Ubicación del puntero». */
    public void setPointerLocation(boolean data, boolean crosshair, boolean detailedRows) {
        showData = data;
        showCrosshair = crosshair;
        detailed = detailedRows;
        invalidate();
    }

    public void setGrid(boolean show) {
        showGrid = show;
        invalidate();
    }

    /** Borra los dedos y los rastros (p. ej., al reiniciar). */
    public void clearFingers() {
        fingers.clear();
        lifted.clear();
        cancelled.clear();
        lastMoved = -1;
        maxHere = 0;
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        final int action = ev.getActionMasked();
        if (velocity == null) {
            velocity = VelocityTracker.obtain();
        }
        velocity.addMovement(ev);
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                lifted.clear();
                cancelled.clear();
                fingers.clear();
                velocity.clear();
                velocity.addMovement(ev);
                lastSampleTime = 0;
                maxHere = 0;
                put(ev, 0);
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
                put(ev, ev.getActionIndex());
                break;
            case MotionEvent.ACTION_MOVE:
                move(ev);
                break;
            case MotionEvent.ACTION_POINTER_UP:
            case MotionEvent.ACTION_UP:
                lift(ev.getPointerId(ev.getActionIndex()));
                break;
            case MotionEvent.ACTION_CANCEL:
                for (int i = 0; i < fingers.size(); i++) {
                    cancelled.add(fingers.valueAt(i));
                }
                fingers.clear();
                break;
            default:
                break;
        }
        maxHere = Math.max(maxHere, fingers.size());
        onTouch(ev);
        Session.get(getContext()).fingers(this, Session.remaining(ev), ev.getToolType(0));
        invalidate();
        return true;
    }

    /** Para las subclases: cada evento, después de actualizar los dedos. */
    protected void onTouch(MotionEvent ev) {
    }

    /** Para las subclases: lo que va debajo de los dedos. */
    protected void drawContent(Canvas canvas) {
    }

    private void put(MotionEvent ev, int index) {
        Finger f = new Finger();
        f.id = ev.getPointerId(index);
        read(ev, index, f);
        f.add(f.x, f.y, false);
        fingers.put(f.id, f);
        lastMoved = f.id;
    }

    private void move(MotionEvent ev) {
        velocity.computeCurrentVelocity(1000);
        int history = ev.getHistorySize();
        for (int i = 0; i < ev.getPointerCount(); i++) {
            Finger f = fingers.get(ev.getPointerId(i));
            if (f == null) {
                // Un dedo que no vimos bajar (p. ej., si el toque empezó en otra vista): se adopta.
                put(ev, i);
                continue;
            }
            for (int h = 0; h < history; h++) {
                f.add(ev.getHistoricalX(i, h), ev.getHistoricalY(i, h), true);
            }
            float ox = f.x;
            float oy = f.y;
            read(ev, i, f);
            f.add(f.x, f.y, false);
            f.vx = velocity.getXVelocity(f.id) / density;
            f.vy = velocity.getYVelocity(f.id) / density;
            if (ox != f.x || oy != f.y) {
                lastMoved = f.id;
            }
        }
        for (int h = 0; h < history; h++) {
            sample(ev.getHistoricalEventTime(h));
        }
        sample(ev.getEventTime());
        meanBatch = meanBatch == 0 ? history + 1 : meanBatch * 0.9f + (history + 1) * 0.1f;
    }

    /** Tiempo entre muestras (las agrupadas en un evento también cuentan) para los eventos por segundo. */
    private void sample(long time) {
        if (lastSampleTime > 0) {
            long gap = time - lastSampleTime;
            if (gap > 0 && gap < 100) {
                meanGapMs = meanGapMs == 0 ? gap : meanGapMs * 0.9f + gap * 0.1f;
                Session.get(getContext()).setSampleRate(Math.round(1000f / meanGapMs));
            }
        }
        lastSampleTime = time;
    }

    private void lift(int id) {
        Finger f = fingers.get(id);
        if (f != null) {
            fingers.remove(id);
            lifted.add(f);
        }
    }

    private static void read(MotionEvent ev, int i, Finger f) {
        f.x = ev.getX(i);
        f.y = ev.getY(i);
        f.pressure = ev.getPressure(i);
        f.size = ev.getSize(i);
        f.touchMajor = ev.getTouchMajor(i);
        f.tool = ev.getToolType(i);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (showGrid) {
            float step = 48f * density;
            for (float x = step; x < getWidth(); x += step) {
                canvas.drawLine(x, 0, x, getHeight(), grid);
            }
            for (float y = step; y < getHeight(); y += step) {
                canvas.drawLine(0, y, getWidth(), y, grid);
            }
        }
        drawContent(canvas);
        for (Finger f : lifted) {
            drawTrail(canvas, f, 0x55000000);
        }
        for (Finger f : cancelled) {
            drawTrail(canvas, f, 0x55000000);
            drawCancelled(canvas, f);
        }
        for (int i = 0; i < fingers.size(); i++) {
            Finger f = fingers.valueAt(i);
            int color = COLORS[Math.floorMod(f.id, COLORS.length)];
            if (showCrosshair) {
                cross.setColor(color & 0x88FFFFFF);
                canvas.drawLine(0, f.y, getWidth(), f.y, cross);
                canvas.drawLine(f.x, 0, f.x, getHeight(), cross);
            }
            drawTrail(canvas, f, color);
        }
        for (int i = 0; i < fingers.size(); i++) {
            drawFinger(canvas, fingers.valueAt(i));
        }
        if (showData) {
            drawStrip(canvas);
        }
    }

    private void drawTrail(Canvas canvas, Finger f, int color) {
        trail.setColor(color);
        int start = (f.head - f.count + TRAIL) % TRAIL;
        for (int k = 1; k < f.count; k++) {
            int a = (start + k - 1) % TRAIL;
            int b = (start + k) % TRAIL;
            trail.setAlpha(Math.max(40, 255 * k / f.count) * Color.alpha(color) / 255);
            canvas.drawLine(f.tx[a], f.ty[a], f.tx[b], f.ty[b], trail);
        }
        // Las muestras que llegaron agrupadas (historial del evento), con un punto blanco: así se
        // ve si la pantalla o el emulador junta varias en cada evento.
        dot.setColor(0xFFFFFFFF);
        for (int k = 0; k < f.count; k++) {
            int i = (start + k) % TRAIL;
            if (f.historical[i]) {
                canvas.drawCircle(f.tx[i], f.ty[i], 1.6f * density, dot);
            }
        }
    }

    private void drawCancelled(Canvas canvas, Finger f) {
        float radius = 26f * density;
        ring.setColor(0xFF9E9E9E);
        canvas.drawCircle(f.x, f.y, radius, ring);
        float d = radius * 0.5f;
        canvas.drawLine(f.x - d, f.y - d, f.x + d, f.y + d, ring);
        canvas.drawLine(f.x - d, f.y + d, f.x + d, f.y - d, ring);
    }

    private void drawFinger(Canvas canvas, Finger f) {
        int color = COLORS[Math.floorMod(f.id, COLORS.length)];
        // El tamaño del círculo: el del contacto si la pantalla lo da, con un mínimo para que se vea.
        float radius = Math.max(26f * density, Math.min(f.touchMajor / 2f, 60f * density));
        circle.setColor(color & 0x66FFFFFF);
        canvas.drawCircle(f.x, f.y, radius, circle);
        ring.setColor(color);
        canvas.drawCircle(f.x, f.y, radius, ring);
        circle.setColor(color);
        canvas.drawCircle(f.x, f.y, 13f * density, circle);
        Paint.FontMetrics fm = label.getFontMetrics();
        canvas.drawText(String.valueOf(f.id), f.x, f.y - (fm.ascent + fm.descent) / 2f, label);
    }

    private void drawStrip(Canvas canvas) {
        Context c = getContext();
        Session s = Session.get(c);
        int rate = s.sampleRate();
        String head = c.getString(R.string.fingers_header, fingers.size(), Math.max(maxHere, s.maxFingers()),
                rate > 0 ? String.format(Locale.ROOT, c.getString(R.string.fingers_rate), rate, meanBatch) : "—");
        ArrayList<String> lines = new ArrayList<>();
        lines.add(head);
        if (detailed) {
            for (int i = 0; i < fingers.size(); i++) {
                lines.add(row(c, fingers.valueAt(i)));
            }
            if (fingers.size() == 0) {
                lines.add(c.getString(R.string.fingers_empty));
            }
        } else {
            Finger f = fingers.get(lastMoved);
            if (f != null) {
                lines.add(row(c, f));
            }
        }
        float lineHeight = stripText.getTextSize() * 1.35f;
        float pad = 6f * density;
        canvas.drawRect(0, 0, getWidth(), pad * 2 + lineHeight * lines.size(), strip);
        for (int i = 0; i < lines.size(); i++) {
            String text = lines.get(i);
            float room = getWidth() - 2 * pad;
            float needed = stripText.measureText(text);
            stripText.setTextScaleX(needed > room ? room / needed : 1f);
            canvas.drawText(text, pad, pad + lineHeight * (i + 0.8f), stripText);
        }
        stripText.setTextScaleX(1f);
    }

    private String row(Context c, Finger f) {
        int speed = Math.round((float) Math.hypot(f.vx, f.vy));
        return String.format(Locale.ROOT, c.getString(R.string.finger_row), f.id, Math.round(f.x), Math.round(f.y),
                speed, f.pressure, f.size, Session.toolName(c, f.tool));
    }

    /** Dedos que hay ahora sobre esta vista. */
    public int fingerCount() {
        return fingers.size();
    }
}
