// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.content.Context;

import io.github.eliaxs1900.gestos.core.Geometry;
import io.github.eliaxs1900.gestos.core.Gesture;
import io.github.eliaxs1900.gestos.core.Results;

/** Los textos de cada prueba, estado y dirección, que están en strings.xml. */
final class Texts {
    private Texts() {
    }

    static int name(Gesture g) {
        switch (g) {
            case TAP: return R.string.g_tap;
            case DOUBLE_TAP: return R.string.g_double_tap;
            case LONG_PRESS: return R.string.g_long_press;
            case DRAG: return R.string.g_drag;
            case FLING: return R.string.g_fling;
            case QUICK_SCALE: return R.string.g_quick_scale;
            case DRAG_DROP: return R.string.g_drag_drop;
            case BACK: return R.string.g_back;
            case PINCH_OUT: return R.string.g_pinch_out;
            case PINCH_IN: return R.string.g_pinch_in;
            case ROTATE: return R.string.g_rotate;
            case PAN_2: return R.string.g_pan_2;
            case TAP_2: return R.string.g_tap_2;
            case TAP_3: return R.string.g_tap_3;
            case SWIPE_3: return R.string.g_swipe_3;
            case DRAG_TWO: return R.string.g_drag_two;
            case FIVE: return R.string.g_five;
            default: throw new IllegalArgumentException(g.name());
        }
    }

    static int hint(Gesture g) {
        switch (g) {
            case TAP: return R.string.g_tap_hint;
            case DOUBLE_TAP: return R.string.g_double_tap_hint;
            case LONG_PRESS: return R.string.g_long_press_hint;
            case DRAG: return R.string.g_drag_hint;
            case FLING: return R.string.g_fling_hint;
            case QUICK_SCALE: return R.string.g_quick_scale_hint;
            case DRAG_DROP: return R.string.g_drag_drop_hint;
            case BACK: return R.string.g_back_hint;
            case PINCH_OUT: return R.string.g_pinch_out_hint;
            case PINCH_IN: return R.string.g_pinch_in_hint;
            case ROTATE: return R.string.g_rotate_hint;
            case PAN_2: return R.string.g_pan_2_hint;
            case TAP_2: return R.string.g_tap_2_hint;
            case TAP_3: return R.string.g_tap_3_hint;
            case SWIPE_3: return R.string.g_swipe_3_hint;
            case DRAG_TWO: return R.string.g_drag_two_hint;
            case FIVE: return R.string.g_five_hint;
            default: throw new IllegalArgumentException(g.name());
        }
    }

    static int howTo(Gesture g) {
        switch (g) {
            case TAP: return R.string.g_tap_how;
            case DOUBLE_TAP: return R.string.g_double_tap_how;
            case LONG_PRESS: return R.string.g_long_press_how;
            case DRAG: return R.string.g_drag_how;
            case FLING: return R.string.g_fling_how;
            case QUICK_SCALE: return R.string.g_quick_scale_how;
            case DRAG_DROP: return R.string.g_drag_drop_how;
            case BACK: return R.string.g_back_how;
            case PINCH_OUT: return R.string.g_pinch_out_how;
            case PINCH_IN: return R.string.g_pinch_in_how;
            case ROTATE: return R.string.g_rotate_how;
            case PAN_2: return R.string.g_pan_2_how;
            case TAP_2: return R.string.g_tap_2_how;
            case TAP_3: return R.string.g_tap_3_how;
            case SWIPE_3: return R.string.g_swipe_3_how;
            case DRAG_TWO: return R.string.g_drag_two_how;
            case FIVE: return R.string.g_five_how;
            default: throw new IllegalArgumentException(g.name());
        }
    }

    /** Cuándo se supera la prueba: el criterio, con sus umbrales. */
    static int rule(Gesture g) {
        switch (g) {
            case TAP: return R.string.g_tap_rule;
            case DOUBLE_TAP: return R.string.g_double_tap_rule;
            case LONG_PRESS: return R.string.g_long_press_rule;
            case DRAG: return R.string.g_drag_rule;
            case FLING: return R.string.g_fling_rule;
            case QUICK_SCALE: return R.string.g_quick_scale_rule;
            case DRAG_DROP: return R.string.g_drag_drop_rule;
            case BACK: return R.string.g_back_rule;
            case PINCH_OUT: return R.string.g_pinch_out_rule;
            case PINCH_IN: return R.string.g_pinch_in_rule;
            case ROTATE: return R.string.g_rotate_rule;
            case PAN_2: return R.string.g_pan_2_rule;
            case TAP_2: return R.string.g_tap_2_rule;
            case TAP_3: return R.string.g_tap_3_rule;
            case SWIPE_3: return R.string.g_swipe_3_rule;
            case DRAG_TWO: return R.string.g_drag_two_rule;
            case FIVE: return R.string.g_five_rule;
            default: throw new IllegalArgumentException(g.name());
        }
    }

    static int status(Results.Status s) {
        switch (s) {
            case PASSED: return R.string.status_passed;
            case FAILED: return R.string.status_failed;
            case SKIPPED: return R.string.status_skipped;
            default: return R.string.status_pending;
        }
    }

    /** El símbolo de cada estado en la lista y en el informe. */
    static String mark(Results.Status s) {
        switch (s) {
            case PASSED: return "✓";
            case FAILED: return "✗";
            case SKIPPED: return "–";
            default: return "○";
        }
    }

    /** El color de cada estado: verde, rojo, gris y, pendiente, gris claro. */
    static int color(Results.Status s) {
        switch (s) {
            case PASSED: return 0xFF2E7D32;
            case FAILED: return 0xFFC62828;
            case SKIPPED: return 0xFF757575;
            default: return 0xFFBDBDBD;
        }
    }

    static String direction(Context c, Geometry.Direction d) {
        switch (d) {
            case RIGHT: return c.getString(R.string.dir_right);
            case LEFT: return c.getString(R.string.dir_left);
            case UP: return c.getString(R.string.dir_up);
            default: return c.getString(R.string.dir_down);
        }
    }

    static String fingers(Context c, int n) {
        return n == 1 ? c.getString(R.string.fingers_needed_one) : c.getString(R.string.fingers_needed_many, n);
    }
}
