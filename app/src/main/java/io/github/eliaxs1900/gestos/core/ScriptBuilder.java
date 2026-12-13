// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Construye guiones de gestos simulados con tiempos realistas. Cada gesto: los dedos bajan uno
 * tras otro (20 ms entre uno y otro), recorren su camino en «steps» pasos de «stepMs», se quedan
 * quietos «holdMs» (para que no cuente como deslizar rápido) y suben del último al primero, o el
 * sistema los cancela.
 */
public final class ScriptBuilder {
    /** Entre dedo y dedo al bajar. */
    static final long FINGER_GAP_MS = 20;
    /** Entre eventos mientras los dedos están quietos. */
    static final long HOLD_STEP_MS = 30;
    /** Entre dedo y dedo al subir. */
    static final long LIFT_GAP_MS = 8;

    private final List<Script.Frame> frames = new ArrayList<>();
    private long at;

    /** Espera antes del próximo gesto (p. ej., entre los dos toques de un doble toque). */
    public ScriptBuilder pause(long ms) {
        at += ms;
        return this;
    }

    public ScriptBuilder gesture(int fingers, Route route, int steps, long stepMs, long holdMs, boolean cancel) {
        if (fingers < 1) {
            throw new IllegalArgumentException("al menos un dedo");
        }
        route.begin();
        for (int k = 1; k <= fingers; k++) {
            if (k > 1) {
                at += FINGER_GAP_MS;
            }
            add(k == 1 ? Script.DOWN : Script.POINTER_DOWN, k - 1, k, 0f, route);
        }
        for (int s = 1; s <= steps; s++) {
            at += stepMs;
            add(Script.MOVE, 0, fingers, s / (float) steps, route);
        }
        for (long t = HOLD_STEP_MS; t <= holdMs; t += HOLD_STEP_MS) {
            at += HOLD_STEP_MS;
            add(Script.MOVE, 0, fingers, 1f, route);
        }
        if (cancel) {
            at += FINGER_GAP_MS;
            add(Script.CANCEL, 0, fingers, 1f, route);
            return this;
        }
        for (int k = fingers; k >= 1; k--) {
            // El primero que sube espera al menos 40 ms tras el último movimiento: así un toque
            // dura lo que un toque de verdad.
            at += k == fingers ? (steps == 0 ? Math.max(stepMs, 40) : LIFT_GAP_MS) : LIFT_GAP_MS;
            add(k == 1 ? Script.UP : Script.POINTER_UP, k - 1, k, 1f, route);
        }
        return this;
    }

    public Script build(Gesture gesture, Script.Target target) {
        return new Script(gesture, target, frames);
    }

    private void add(int action, int index, int count, float progress, Route route) {
        float[] xs = new float[count];
        float[] ys = new float[count];
        float[] p = new float[2];
        for (int i = 0; i < count; i++) {
            route.at(i, progress, p);
            xs[i] = p[0];
            ys[i] = p[1];
        }
        frames.add(new Script.Frame(at, action, index, xs, ys));
    }
}
