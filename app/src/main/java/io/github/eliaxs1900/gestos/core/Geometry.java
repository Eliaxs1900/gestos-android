// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos.core;

/** Cuentas de geometría de los gestos, sin nada de Android para poder probarlas en la JVM. */
public final class Geometry {
    /** Hacia dónde va un movimiento, el eje que más cambia. En pantalla, la «y» crece hacia abajo. */
    public enum Direction {
        RIGHT, LEFT, UP, DOWN
    }

    private Geometry() {
    }

    /** Ángulo en grados de la recta que va de (x0, y0) a (x1, y1), entre -180 y 180. */
    public static float angle(float x0, float y0, float x1, float y1) {
        return (float) Math.toDegrees(Math.atan2(y1 - y0, x1 - x0));
    }

    /**
     * Diferencia entre dos ángulos llevada a (-180, 180]: al cruzar de 179° a -179° el giro es de
     * 2°, no de -358°.
     */
    public static float angleDelta(float from, float to) {
        float d = (to - from) % 360f;
        if (d > 180f) {
            d -= 360f;
        } else if (d <= -180f) {
            d += 360f;
        }
        return d;
    }

    public static float distance(float x0, float y0, float x1, float y1) {
        return (float) Math.hypot(x1 - x0, y1 - y0);
    }

    public static Direction direction(float dx, float dy) {
        if (Math.abs(dx) >= Math.abs(dy)) {
            return dx >= 0 ? Direction.RIGHT : Direction.LEFT;
        }
        return dy >= 0 ? Direction.DOWN : Direction.UP;
    }

    public static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
