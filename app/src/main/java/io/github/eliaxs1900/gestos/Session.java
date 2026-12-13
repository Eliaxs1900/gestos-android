// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.MotionEvent;

import io.github.eliaxs1900.gestos.core.Gesture;
import io.github.eliaxs1900.gestos.core.Results;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Locale;

/**
 * El estado de la app, el mismo para todas las pantallas: el resultado de cada prueba (guardado
 * para que sobreviva a cerrar la app), los últimos mensajes, cuántos dedos hay ahora y cuántos
 * hubo como mucho, y la frecuencia de los eventos táctiles. Las vistas le cuentan lo que ven y
 * las pantallas que están a la vista se repintan cuando cambia.
 *
 * Todo va también a logcat con la etiqueta «Gestos», para comprobarlo desde adb:
 * «HIT PINCH_OUT: …» (gesto reconocido), «MARK BACK FAILED» (marcado a mano), «NOTE …» y «RESET».
 */
final class Session {
    static final String TAG = "Gestos";
    private static final String PREFS = "gestos";
    private static final String KEY_RESULTS = "resultados";
    private static final String KEY_VARIANT = "variante";
    private static final String KEY_MAX_FINGERS = "max_dedos";
    private static final int RECENT = 3;
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ROOT);

    interface Listener {
        void onSessionChanged();
    }

    private static Session instance;

    private final Context app;
    private final SharedPreferences prefs;
    private final Results results;
    private final ArrayList<Listener> listeners = new ArrayList<>();
    private final ArrayDeque<String> recent = new ArrayDeque<>();
    private final IdentityHashMap<Object, Integer> fingersBySource = new IdentityHashMap<>();
    private final long[] lastHit = new long[Gesture.values().length];
    private String live;
    private int fingersNow;
    private int maxFingers;
    private int cancels;
    private int toolType = -1;
    private boolean fiveLatched;
    private String variant;
    /** Eventos táctiles por segundo, medidos con las muestras de los movimientos. */
    private int sampleRate;

    static synchronized Session get(Context context) {
        if (instance == null) {
            instance = new Session(context.getApplicationContext());
        }
        return instance;
    }

    private Session(Context app) {
        this.app = app;
        prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        results = Results.load(prefs.getString(KEY_RESULTS, null));
        variant = prefs.getString(KEY_VARIANT, null);
        maxFingers = prefs.getInt(KEY_MAX_FINGERS, 0);
    }

    // --- quién escucha -------------------------------------------------------------------------

    void addListener(Listener l) {
        if (!listeners.contains(l)) {
            listeners.add(l);
        }
    }

    void removeListener(Listener l) {
        listeners.remove(l);
    }

    // --- pruebas -------------------------------------------------------------------------------

    Results results() {
        return results;
    }

    /** Un gesto reconocido: supera su prueba y pasa a ser el último mensaje. */
    void hit(Gesture g, String message) {
        results.hit(g, message, System.currentTimeMillis());
        lastHit[g.ordinal()] = android.os.SystemClock.uptimeMillis();
        Log.i(TAG, "HIT " + g.name() + ": " + message);
        save();
        push(message);
    }

    /** Marcado a mano: no funciona, omitida o pendiente otra vez. */
    void mark(Gesture g, Results.Status status) {
        results.mark(g, status, System.currentTimeMillis());
        Log.i(TAG, "MARK " + g.name() + " " + status.name());
        save();
        changed();
    }

    /** Cuándo se reconoció por última vez (reloj de uptime), para resaltarlo un momento. */
    long lastHit(Gesture g) {
        return lastHit[g.ordinal()];
    }

    void reset() {
        results.reset();
        java.util.Arrays.fill(lastHit, 0);
        recent.clear();
        live = null;
        maxFingers = fingersNow;
        cancels = 0;
        Log.i(TAG, "RESET");
        save();
        changed();
    }

    // --- variante de la comparación ----------------------------------------------------------

    /** Qué emulador es («modificado», «original» u otro texto), si lo dice quien abre la app. */
    String variant() {
        return variant;
    }

    void setVariant(String v) {
        variant = v == null || v.isEmpty() ? null : v;
        prefs.edit().putString(KEY_VARIANT, variant).apply();
        changed();
    }

    // --- mensajes ------------------------------------------------------------------------------

    /** Un mensaje que no supera ninguna prueba (por ejemplo, una cancelación). */
    void note(String message) {
        Log.i(TAG, "NOTE " + message);
        push(message);
    }

    /** El gesto que está en marcha (pellizco, giro…): se ve arriba hasta que termina. */
    void live(String message) {
        if (message.equals(live)) {
            return;
        }
        live = message;
        changed();
    }

    /** Termina un gesto en marcha que no ha llegado a contar. */
    void endLive() {
        if (live != null) {
            live = null;
            changed();
        }
    }

    /** Android ha cancelado los toques (ACTION_CANCEL): el gesto se descarta entero. */
    void cancelled(int fingers) {
        cancels++;
        note(fingers == 1 ? Lang.localized(app).getString(R.string.msg_cancelled_one)
                : String.format(Locale.ROOT, Lang.localized(app).getString(R.string.msg_cancelled_many), fingers));
    }

    String liveOrLast(Context c) {
        if (live != null) {
            return live;
        }
        String first = recent.peekFirst();
        return first != null ? first : c.getString(R.string.try_gestures);
    }

    String olderLines() {
        StringBuilder sb = new StringBuilder();
        Iterator<String> it = recent.iterator();
        if (live == null && it.hasNext()) {
            it.next();
        }
        for (int i = 0; i < 2 && it.hasNext(); i++) {
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(it.next());
        }
        return sb.toString();
    }

    String statusLine(Context c) {
        return String.format(Locale.ROOT, c.getString(R.string.status_line), fingersNow, maxFingers, toolName(c, toolType),
                cancels);
    }

    // --- dedos ---------------------------------------------------------------------------------

    /**
     * Dedos que hay ahora sobre una vista. Se suman los de todas, así que cinco dedos repartidos
     * entre la zona de gestos y las fichas también cuentan.
     */
    void fingers(Object source, int count, int tool) {
        if (count > 0) {
            fingersBySource.put(source, count);
        } else {
            fingersBySource.remove(source);
        }
        int total = 0;
        for (int n : fingersBySource.values()) {
            total += n;
        }
        boolean changed = total != fingersNow || (tool != toolType && count > 0);
        fingersNow = total;
        if (count > 0) {
            toolType = tool;
        }
        if (total > maxFingers) {
            maxFingers = total;
            prefs.edit().putInt(KEY_MAX_FINGERS, maxFingers).apply();
            changed = true;
        }
        if (total >= 5 && !fiveLatched) {
            fiveLatched = true;
            hit(Gesture.FIVE, String.format(Locale.ROOT, Lang.localized(app).getString(R.string.msg_five), total));
            return;
        }
        if (total == 0) {
            fiveLatched = false;
        }
        if (changed) {
            changed();
        }
    }

    int fingersNow() {
        return fingersNow;
    }

    int maxFingers() {
        return maxFingers;
    }

    void setSampleRate(int eventsPerSecond) {
        sampleRate = eventsPerSecond;
    }

    /** Eventos táctiles por segundo con los dedos en movimiento, o 0 si aún no se ha medido. */
    int sampleRate() {
        return sampleRate;
    }

    /** Dedos que quedan tras este evento: el que se levanta aún viene en UP y POINTER_UP. */
    static int remaining(MotionEvent ev) {
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                return 0;
            case MotionEvent.ACTION_POINTER_UP:
                return ev.getPointerCount() - 1;
            default:
                return ev.getPointerCount();
        }
    }

    static String toolName(Context c, int tool) {
        switch (tool) {
            case MotionEvent.TOOL_TYPE_FINGER:
                return c.getString(R.string.tool_finger);
            case MotionEvent.TOOL_TYPE_MOUSE:
                return c.getString(R.string.tool_mouse);
            case MotionEvent.TOOL_TYPE_STYLUS:
                return c.getString(R.string.tool_stylus);
            case MotionEvent.TOOL_TYPE_ERASER:
                return c.getString(R.string.tool_eraser);
            case -1:
                return "—";
            default:
                return c.getString(R.string.tool_other);
        }
    }

    static String clock(long epochMillis) {
        return java.time.Instant.ofEpochMilli(epochMillis).atZone(java.time.ZoneId.systemDefault())
                .toLocalTime().format(CLOCK);
    }

    private void push(String message) {
        live = null;
        recent.addFirst(LocalTime.now().format(CLOCK) + "  " + message);
        while (recent.size() > RECENT) {
            recent.removeLast();
        }
        changed();
    }

    private void save() {
        prefs.edit().putString(KEY_RESULTS, results.save()).apply();
    }

    private void changed() {
        for (Listener l : new ArrayList<>(listeners)) {
            l.onSessionChanged();
        }
    }
}
