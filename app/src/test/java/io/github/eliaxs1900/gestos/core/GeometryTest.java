// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos.core;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class GeometryTest {
    private static final float EPS = 1e-4f;

    @Test
    public void angleFollowsScreenAxes() {
        assertEquals(0f, Geometry.angle(0, 0, 10, 0), EPS);
        assertEquals(90f, Geometry.angle(0, 0, 0, 10), EPS);   // hacia abajo en pantalla
        assertEquals(180f, Math.abs(Geometry.angle(0, 0, -10, 0)), EPS);
        assertEquals(-90f, Geometry.angle(0, 0, 0, -10), EPS);
    }

    @Test
    public void angleDeltaTakesTheShortWay() {
        assertEquals(2f, Geometry.angleDelta(179f, -179f), EPS);
        assertEquals(-2f, Geometry.angleDelta(-179f, 179f), EPS);
        assertEquals(30f, Geometry.angleDelta(10f, 40f), EPS);
        assertEquals(180f, Geometry.angleDelta(0f, 180f), EPS);
        assertEquals(180f, Geometry.angleDelta(0f, -180f), EPS);
    }

    @Test
    public void directionUsesTheLongerAxis() {
        assertEquals(Geometry.Direction.RIGHT, Geometry.direction(10, 3));
        assertEquals(Geometry.Direction.LEFT, Geometry.direction(-10, -3));
        assertEquals(Geometry.Direction.DOWN, Geometry.direction(1, 9));
        assertEquals(Geometry.Direction.UP, Geometry.direction(-1, -9));
        assertEquals(Geometry.Direction.RIGHT, Geometry.direction(5, 5));  // empate: horizontal
    }

    @Test
    public void clampAndDistance() {
        assertEquals(5f, Geometry.distance(0, 0, 3, 4), EPS);
        assertEquals(1f, Geometry.clamp(0.5f, 1f, 2f), EPS);
        assertEquals(2f, Geometry.clamp(3f, 1f, 2f), EPS);
    }
}
