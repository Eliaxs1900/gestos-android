// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos.core;

/** Recorrido de cada dedo de un gesto simulado. */
public interface Route {
    /** Se llama al bajar el primer dedo (p. ej., para medir dónde están las fichas en ese momento). */
    default void begin() {
    }

    /** Dónde está el dedo «finger» cuando el gesto va por «progress» (de 0 a 1): en out[0] y out[1]. */
    void at(int finger, float progress, float[] out);

    static Route fixed(float x, float y) {
        return (f, p, o) -> {
            o[0] = x;
            o[1] = y;
        };
    }

    static Route line(float x0, float y0, float x1, float y1) {
        return (f, p, o) -> {
            o[0] = x0 + (x1 - x0) * p;
            o[1] = y0 + (y1 - y0) * p;
        };
    }
}
