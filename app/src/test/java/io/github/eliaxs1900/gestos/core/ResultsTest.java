// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class ResultsTest {
    @Test
    public void everythingStartsPending() {
        Results r = new Results();
        int total = Gesture.values().length;
        assertEquals(total, r.count(Results.Status.PENDING, null));
        assertEquals(Gesture.values()[0], r.nextPending(null));
    }

    @Test
    public void aHitPassesEvenAfterAManualMark() {
        Results r = new Results();
        r.mark(Gesture.ROTATE, Results.Status.FAILED, 10);
        r.hit(Gesture.ROTATE, "45°", 20);
        r.hit(Gesture.ROTATE, "90°", 30);
        Results.Entry e = r.get(Gesture.ROTATE);
        assertEquals(Results.Status.PASSED, e.status());
        assertEquals(2, e.count());
        assertEquals(30, e.time());
        assertEquals("90°", e.detail());
    }

    @Test(expected = IllegalArgumentException.class)
    public void passingByHandIsNotAllowed() {
        new Results().mark(Gesture.TAP, Results.Status.PASSED, 1);
    }

    @Test
    public void countsByCategory() {
        Results r = new Results();
        r.hit(Gesture.TAP, "", 1);
        r.hit(Gesture.PINCH_OUT, "", 1);
        r.hit(Gesture.ROTATE, "", 1);
        r.mark(Gesture.FIVE, Results.Status.SKIPPED, 1);
        assertEquals(1, r.count(Results.Status.PASSED, Gesture.Category.ONE_FINGER));
        assertEquals(2, r.count(Results.Status.PASSED, Gesture.Category.MULTI_FINGER));
        assertEquals(1, r.count(Results.Status.SKIPPED, null));
    }

    @Test
    public void nextPendingWrapsAndEnds() {
        Results r = new Results();
        Gesture[] all = Gesture.values();
        Gesture last = all[all.length - 1];
        assertEquals(all[0], r.nextPending(last));
        for (Gesture g : all) {
            r.hit(g, "", 1);
        }
        assertNull(r.nextPending(null));
        r.mark(Gesture.DRAG, Results.Status.PENDING, 2);
        assertEquals(Gesture.DRAG, r.nextPending(last));
    }

    @Test
    public void saveAndLoadRoundTrip() {
        Results r = new Results();
        r.hit(Gesture.PINCH_IN, "×0.61 | raro\ncon \\ barra", 1234567890123L);
        r.mark(Gesture.BACK, Results.Status.FAILED, 42);
        Results back = Results.load(r.save());
        Results.Entry e = back.get(Gesture.PINCH_IN);
        assertEquals(Results.Status.PASSED, e.status());
        assertEquals(1, e.count());
        assertEquals(1234567890123L, e.time());
        assertEquals("×0.61 | raro\ncon \\ barra", e.detail());
        assertEquals(Results.Status.FAILED, back.get(Gesture.BACK).status());
        assertEquals(Results.Status.PENDING, back.get(Gesture.TAP).status());
    }

    @Test
    public void loadSkipsWhatItDoesNotUnderstand() {
        Results r = Results.load("NO_EXISTE|PASSED|1|1|x\nTAP|RARO|1|1|x\nDRAG|PASSED|dos|1|x\nFLING|PASSED|3|9|ok\nbasura");
        assertEquals(Results.Status.PASSED, r.get(Gesture.FLING).status());
        assertEquals(3, r.get(Gesture.FLING).count());
        assertEquals(Results.Status.PENDING, r.get(Gesture.TAP).status());
        assertEquals(Gesture.values().length - 1, r.count(Results.Status.PENDING, null));
        assertEquals(Results.Status.PENDING, Results.load(null).get(Gesture.TAP).status());
    }

    @Test
    public void resetClearsAll() {
        Results r = new Results();
        r.hit(Gesture.TAP, "x", 1);
        r.reset();
        assertEquals("", r.save());
    }
}
