// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class GestureClassifierTest {
    private static GestureClassifier.Stroke stroke(int pointers) {
        GestureClassifier.Stroke s = new GestureClassifier.Stroke();
        s.maxPointers = pointers;
        s.durationMs = 100;
        s.tapSlopPx = 40;
        s.density = 2f;
        return s;
    }

    @Test
    public void fastSwipesByFingerCount() {
        for (int n = 1; n <= 4; n++) {
            GestureClassifier.Stroke s = stroke(n);
            s.flung = true;
            s.flingVy = -2000;   // 1000 dp/s hacia arriba
            GestureClassifier.Outcome o = GestureClassifier.classify(s);
            Gesture expected = n == 1 ? Gesture.FLING : n == 2 ? Gesture.PAN_2 : Gesture.SWIPE_3;
            assertEquals(expected, o.gesture);
            assertEquals(Geometry.Direction.UP, o.direction);
            assertEquals(1000, o.speedDpS);
        }
    }

    @Test
    public void slowReleaseIsADragNotAFling() {
        GestureClassifier.Stroke s = stroke(1);
        s.flung = true;
        s.flingVx = 400;     // 200 dp/s: por debajo del umbral
        s.panning = true;
        s.panPointers = 1;
        s.panX = 300;
        GestureClassifier.Outcome o = GestureClassifier.classify(s);
        assertEquals(Gesture.DRAG, o.gesture);
        assertEquals(150, o.distanceDp);
        assertEquals(Geometry.Direction.RIGHT, o.direction);
    }

    @Test
    public void multiFingerTaps() {
        assertEquals(Gesture.TAP_2, GestureClassifier.classify(stroke(2)).gesture);
        assertEquals(Gesture.TAP_3, GestureClassifier.classify(stroke(3)).gesture);
        assertEquals(Gesture.TAP_3, GestureClassifier.classify(stroke(4)).gesture);
    }

    @Test
    public void tooLongOrTooFarIsNotATap() {
        GestureClassifier.Stroke slow = stroke(2);
        slow.durationMs = GestureClassifier.MULTI_TAP_MAX_MS + 1;
        assertNull(GestureClassifier.classify(slow));
        GestureClassifier.Stroke moved = stroke(2);
        moved.maxMovePx = 41;
        assertNull(GestureClassifier.classify(moved));
    }

    @Test
    public void oneFingerTapIsLeftToAndroid() {
        assertNull(GestureClassifier.classify(stroke(1)));
    }

    @Test
    public void pinchOrRotationIsNotAlsoADrag() {
        GestureClassifier.Stroke s = stroke(2);
        s.shaped = true;
        s.panning = true;
        s.panPointers = 2;
        s.panX = 500;
        assertNull(GestureClassifier.classify(s));
    }
}
