// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class RotationTrackerTest {
    /** Dos dedos opuestos en un círculo de radio 100 alrededor de (500, 500), a «deg» grados. */
    private static float feed(RotationTracker t, float deg, boolean moved) {
        double a = Math.toRadians(deg);
        float x = (float) (100 * Math.cos(a));
        float y = (float) (100 * Math.sin(a));
        return t.update(0, 1, 500 - x, 500 - y, 500 + x, 500 + y, moved);
    }

    @Test
    public void accumulatesAcrossTheSeam() {
        RotationTracker t = new RotationTracker();
        feed(t, 170f, false);                    // bajan los dedos: solo referencia
        for (int deg = 175; deg <= 200; deg += 5) {
            feed(t, deg, true);
        }
        assertEquals(30f, t.total(), 0.01f);
        assertTrue(t.isRotating());
    }

    @Test
    public void smallWobbleIsNotARotation() {
        RotationTracker t = new RotationTracker();
        feed(t, 0f, false);
        feed(t, 5f, true);
        feed(t, -3f, true);
        assertFalse(t.isRotating());
        assertEquals(-3f, t.total(), 0.01f);
    }

    @Test
    public void changingFingersDoesNotJump() {
        RotationTracker t = new RotationTracker();
        feed(t, 0f, false);
        feed(t, 10f, true);
        // Sube un dedo y baja otro en un sitio muy distinto: nuevo punto de partida, sin salto.
        assertEquals(0f, t.update(0, 2, 0, 0, 0, 100, true), 0.001f);
        assertEquals(10f, t.total(), 0.01f);
    }

    @Test
    public void resetClearsEverything() {
        RotationTracker t = new RotationTracker();
        feed(t, 0f, false);
        feed(t, 40f, true);
        t.reset();
        assertEquals(0f, t.total(), 0f);
        assertFalse(t.isRotating());
    }
}
