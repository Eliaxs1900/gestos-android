// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import io.github.eliaxs1900.gestos.core.Gesture;
import io.github.eliaxs1900.gestos.core.Results;
import io.github.eliaxs1900.gestos.core.Script;
import io.github.eliaxs1900.gestos.core.Scripts;

import java.util.Locale;

/**
 * Autoprueba de la zona libre: recorre todas las pruebas con dedos simulados (los guiones de
 * core.Scripts entregados a las vistas), salvo «atrás desde el borde», que lo reconoce el sistema,
 * y termina con una cancelación que no debe contar. Comprueba el reconocimiento de la app, no el
 * camino del toque desde la pantalla: eso se prueba con los dedos. El resultado va a logcat
 * (etiqueta «Gestos», líneas «AUTOPRUEBA»):
 *
 *   adb shell am start -n io.github.eliaxs1900.gestos/.PlaygroundActivity --ez autoprueba true
 */
final class SelfTest {
    /** Las pruebas en el orden de la autoprueba y la pausa después de cada una. */
    private static final Object[][] PLAN = {
        {Gesture.TAP, 600L}, {Gesture.DOUBLE_TAP, 600L}, {Gesture.LONG_PRESS, 500L}, {Gesture.DRAG, 500L},
        {Gesture.FLING, 600L}, {Gesture.QUICK_SCALE, 700L}, {Gesture.PINCH_OUT, 500L}, {Gesture.PINCH_IN, 500L},
        {Gesture.ROTATE, 500L}, {Gesture.PAN_2, 500L}, {Gesture.TAP_2, 500L}, {Gesture.TAP_3, 500L},
        {Gesture.SWIPE_3, 600L}, {Gesture.FIVE, 600L}, {null, 600L}, {Gesture.DRAG_DROP, 600L},
        {Gesture.DRAG_TWO, 800L},
    };

    private final Context context;
    private final GestureAreaView area;
    private final ChipsView chips;
    private final Handler handler = new Handler(Looper.getMainLooper());

    SelfTest(Context context, GestureAreaView area, ChipsView chips) {
        this.context = context;
        this.area = area;
        this.chips = chips;
    }

    void run() {
        Session session = Session.get(context);
        session.note(context.getString(R.string.selftest_start));
        int device = ScriptPlayer.touchscreenId();
        long at = SystemClock.uptimeMillis() + 300;
        for (Object[] step : PLAN) {
            Gesture g = (Gesture) step[0];
            long pauseAfter = (Long) step[1];
            if (g == null) {
                Script s = Scripts.cancelled(area.getWidth(), area.getHeight());
                at = ScriptPlayer.play(handler, area, s, at, device) + pauseAfter;
            } else if (g.target == Script.Target.CHIPS) {
                // Las fichas cambian de sitio con cada gesto: su guion se construye justo cuando
                // empieza, midiendo dónde están entonces. Lo que dura no depende de eso.
                final long when = at;
                long duration = Scripts.forGesture(g, chips.getWidth(), chips.getHeight(), chips).duration();
                handler.postAtTime(() -> ScriptPlayer.play(handler, chips,
                        Scripts.forGesture(g, chips.getWidth(), chips.getHeight(), chips), when, device), when);
                at += duration + pauseAfter;
            } else {
                Script s = Scripts.forGesture(g, area.getWidth(), area.getHeight(), null);
                at = ScriptPlayer.play(handler, area, s, at, device) + pauseAfter;
            }
        }
        handler.postAtTime(this::report, at);
    }

    private void report() {
        Session session = Session.get(context);
        Results r = session.results();
        for (Gesture g : Gesture.values()) {
            Results.Entry e = r.get(g);
            Log.i(Session.TAG, String.format(Locale.ROOT, "AUTOPRUEBA %s %s ×%d",
                    e.status() == Results.Status.PASSED ? "ok   " : "FALTA", g.name(), e.count()));
        }
        // Línea fija, en cualquier idioma, para los scripts que esperan a que termine.
        Log.i(Session.TAG, String.format(Locale.ROOT, "AUTOPRUEBA FIN %d/%d",
                r.count(Results.Status.PASSED, null), Gesture.values().length));
        session.note(context.getString(R.string.selftest_done, r.count(Results.Status.PASSED, null),
                Gesture.values().length));
    }
}
