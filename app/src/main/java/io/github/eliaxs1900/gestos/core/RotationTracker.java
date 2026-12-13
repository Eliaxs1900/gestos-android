// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos.core;

/**
 * Giro con dos dedos: el ángulo de la recta entre los dos primeros dedos, sumado evento a evento.
 * Android no trae un detector de giro (sí de escala), así que se calcula aquí. Si cambian los
 * dedos (sube uno y baja otro), se toma el ángulo nuevo como punto de partida, sin salto.
 */
public final class RotationTracker {
    /** Grados de giro a partir de los cuales el giro cuenta como gesto. */
    public static final float START_DEG = 12f;

    private int idA = -1;
    private int idB = -1;
    private float lastAngle;
    private float total;
    private boolean rotating;

    /**
     * Un evento con al menos dos dedos. «moved» es falso en los eventos en que baja o sube un
     * dedo: entonces solo se toma referencia. Devuelve los grados girados desde el evento anterior.
     */
    public float update(int a, int b, float xa, float ya, float xb, float yb, boolean moved) {
        float angle = Geometry.angle(xa, ya, xb, yb);
        if (a != idA || b != idB || !moved) {
            idA = a;
            idB = b;
            lastAngle = angle;
            return 0f;
        }
        float delta = Geometry.angleDelta(lastAngle, angle);
        lastAngle = angle;
        total += delta;
        if (!rotating && Math.abs(total) >= START_DEG) {
            rotating = true;
        }
        return delta;
    }

    /** Grados girados desde que empezó el giro; positivo, en el sentido de las agujas del reloj. */
    public float total() {
        return total;
    }

    /** Si el giro ya pasa del umbral y cuenta como gesto. */
    public boolean isRotating() {
        return rotating;
    }

    public void reset() {
        idA = -1;
        idB = -1;
        total = 0f;
        rotating = false;
    }
}
