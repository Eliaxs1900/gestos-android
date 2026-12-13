// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.app.Activity;
import android.app.Instrumentation;
import android.app.UiAutomation;
import android.os.SystemClock;
import android.view.MotionEvent;

import androidx.test.platform.app.InstrumentationRegistry;

import io.github.eliaxs1900.gestos.core.Gesture;
import io.github.eliaxs1900.gestos.core.Results;
import io.github.eliaxs1900.gestos.core.Script;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Inyecta un guion de dedos simulados en el sistema, como si viniera de la pantalla táctil: pasa
 * por el despachador de entrada de Android (la misma idea que las pruebas de AOSP tests/Input).
 * Es otro camino que la autoprueba de la app, que entrega los eventos directamente a la vista.
 */
final class Inject {
    /** Lo que se espera a que la app reconozca el gesto después del último evento. */
    static final long RESULT_TIMEOUT_MS = 3000;

    private Inject() {
    }

    /** Inyecta el guion con su ritmo, desplazado a la posición de la vista en la pantalla. */
    static void play(Script script, float offsetX, float offsetY) {
        UiAutomation ui = InstrumentationRegistry.getInstrumentation().getUiAutomation();
        int device = ScriptPlayer.touchscreenId();
        long start = SystemClock.uptimeMillis() + 50;
        long downTime = start;
        for (Script.Frame f : script.frames()) {
            long when = start + f.time;
            long now = SystemClock.uptimeMillis();
            if (when > now) {
                SystemClock.sleep(when - now);
            }
            if (f.action == Script.DOWN) {
                downTime = when;
            }
            MotionEvent ev = ScriptPlayer.toEvent(f, downTime, when, offsetX, offsetY, device);
            ui.injectInputEvent(ev, true);
            ev.recycle();
        }
    }

    /**
     * Espera, con un tope, a que la ventana de la pantalla tenga el foco: antes de eso el sistema
     * puede descartar los toques (llegarían a una ventana que aún no se ve) y el gesto se perdería
     * entero. No se espera a que la app quede «ociosa» (waitForIdleSync): la demostración se anima
     * sin parar y esa espera podría no acabar nunca.
     */
    static void awaitWindow(Activity activity) {
        Instrumentation in = InstrumentationRegistry.getInstrumentation();
        long end = SystemClock.uptimeMillis() + RESULT_TIMEOUT_MS;
        AtomicReference<Boolean> ready = new AtomicReference<>(false);
        while (SystemClock.uptimeMillis() < end) {
            in.runOnMainSync(() -> ready.set(activity.hasWindowFocus()
                    && activity.getWindow().getDecorView().isLaidOut()));
            if (ready.get()) {
                break;
            }
            SystemClock.sleep(50);
        }
    }

    /** El estado de una prueba, leído en el hilo de la app. */
    static Results.Status status(Gesture g) {
        Instrumentation in = InstrumentationRegistry.getInstrumentation();
        AtomicReference<Results.Status> s = new AtomicReference<>();
        in.runOnMainSync(() -> s.set(Session.get(in.getTargetContext()).results().get(g).status()));
        return s.get();
    }

    /** Espera, con un tope, a que la prueba quede superada. Devuelve su estado final. */
    static Results.Status awaitPassed(Gesture g) {
        long end = SystemClock.uptimeMillis() + RESULT_TIMEOUT_MS;
        Results.Status s = status(g);
        while (s != Results.Status.PASSED && SystemClock.uptimeMillis() < end) {
            SystemClock.sleep(50);
            s = status(g);
        }
        return s;
    }
}
