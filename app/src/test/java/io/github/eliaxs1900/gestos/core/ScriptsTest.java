// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;

/**
 * Los guiones tienen que ser secuencias que Android aceptaría: empiezan con DOWN, terminan con
 * UP o CANCEL, los dedos bajan y suben de uno en uno, el tiempo no va hacia atrás y todo cae
 * dentro de la zona.
 */
public class ScriptsTest {
    private static final float W = 1080;
    private static final float H = 1400;

    /** Fichas en fila arriba y cestas abajo, como en la app. */
    private static final Scripts.ChipLayout CHIPS = new Scripts.ChipLayout() {
        @Override
        public void chip(int chip, float[] out) {
            out[0] = 100 + chip * 120;
            out[1] = 1200;
        }

        @Override
        public void zone(int zone, float[] out) {
            out[0] = 180 + zone * 360;
            out[1] = 1250;
        }
    };

    @Test
    public void everyGestureHasAWellFormedScript() {
        for (Gesture g : Gesture.values()) {
            Script s = Scripts.forGesture(g, W, H, CHIPS);
            assertEquals(g, s.gesture);
            assertEquals(g.target, s.target);
            checkWellFormed(g.name(), s.frames());
            int max = 0;
            for (Script.Frame f : s.frames()) {
                max = Math.max(max, f.pointers());
            }
            assertEquals(g.name() + ": dedos a la vez", g.fingers, max);
        }
    }

    @Test
    public void timingsMatchWhatAndroidNeeds() {
        // Pulsación larga: el dedo quieto más de 500 ms (Android avisa a los 400 ms).
        assertTrue(Scripts.forGesture(Gesture.LONG_PRESS, W, H, null).duration() > 500);
        // Doble toque: los dos toques en menos de 300 ms (el límite de Android).
        List<Script.Frame> dt = Scripts.forGesture(Gesture.DOUBLE_TAP, W, H, null).frames();
        long secondDown = -1;
        for (Script.Frame f : dt) {
            if (f.action == Script.DOWN && f.time > 0) {
                secondDown = f.time;
            }
        }
        assertTrue(secondDown > 0 && secondDown < 300);
        // Deslizar rápido: el dedo sube a menos de 40 ms del último movimiento.
        List<Script.Frame> fl = Scripts.forGesture(Gesture.FLING, W, H, null).frames();
        Script.Frame up = fl.get(fl.size() - 1);
        Script.Frame lastMove = fl.get(fl.size() - 2);
        assertEquals(Script.UP, up.action);
        assertTrue(up.time - lastMove.time < 40);
    }

    @Test
    public void backStartsAtTheEdgeAndOnlyItSkipsViews() {
        Script back = Scripts.forGesture(Gesture.BACK, W, H, null);
        assertEquals(1f, back.frames().get(0).x[0], 0f);
        assertFalse(back.deliverableToView());
        assertTrue(Scripts.forGesture(Gesture.TAP, W, H, null).deliverableToView());
    }

    @Test
    public void cancelledScriptEndsWithCancel() {
        List<Script.Frame> f = Scripts.cancelled(W, H).frames();
        checkWellFormed("cancelado", f);
        assertEquals(Script.CANCEL, f.get(f.size() - 1).action);
    }

    @Test(expected = IllegalArgumentException.class)
    public void dragAndDropNeedsTheChips() {
        Scripts.forGesture(Gesture.DRAG_DROP, W, H, null);
    }

    private static void checkWellFormed(String name, List<Script.Frame> frames) {
        assertFalse(name + ": vacío", frames.isEmpty());
        assertEquals(name + ": empieza con DOWN", Script.DOWN, frames.get(0).action);
        int down = 0;
        long time = -1;
        for (Script.Frame f : frames) {
            assertTrue(name + ": el tiempo no retrocede", f.time >= time);
            time = f.time;
            for (int p = 0; p < f.pointers(); p++) {
                assertTrue(name + ": x dentro", f.x[p] >= 0 && f.x[p] <= W);
                assertTrue(name + ": y dentro", f.y[p] >= 0 && f.y[p] <= H);
            }
            switch (f.action) {
                case Script.DOWN:
                    assertEquals(name + ": DOWN sin dedos abajo", 0, down);
                    down = 1;
                    assertEquals(1, f.pointers());
                    break;
                case Script.POINTER_DOWN:
                    down++;
                    assertEquals(name + ": POINTER_DOWN trae el dedo nuevo", down, f.pointers());
                    assertEquals(down - 1, f.index);
                    break;
                case Script.MOVE:
                    assertEquals(name + ": MOVE con todos los dedos", down, f.pointers());
                    break;
                case Script.POINTER_UP:
                    assertEquals(name + ": POINTER_UP aún trae el dedo que sube", down, f.pointers());
                    assertEquals(down - 1, f.index);
                    down--;
                    break;
                case Script.UP:
                case Script.CANCEL:
                    assertEquals(name + ": UP/CANCEL con lo que queda", down, f.pointers());
                    if (f.action == Script.UP) {
                        assertEquals(1, down);
                    }
                    down = 0;
                    break;
                default:
                    throw new AssertionError(name + ": acción desconocida " + f.action);
            }
        }
        assertEquals(name + ": todos los dedos arriba al final", 0, down);
    }
}
