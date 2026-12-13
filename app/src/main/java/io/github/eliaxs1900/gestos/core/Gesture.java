// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos.core;

/**
 * Las pruebas de la app, en el orden de la lista. El nombre de cada una (TAP, PINCH_OUT…) es su
 * identificador estable: va en el informe, en logcat («HIT PINCH_OUT: …») y en lo guardado, así
 * que no se cambia. Los textos de cada prueba están en los recursos de Android (strings.xml).
 */
public enum Gesture {
    // Con un dedo: también llegan con el emulador original, que convierte el toque en un ratón.
    TAP(Category.ONE_FINGER, 1, Script.Target.PHOTO),
    DOUBLE_TAP(Category.ONE_FINGER, 1, Script.Target.PHOTO),
    LONG_PRESS(Category.ONE_FINGER, 1, Script.Target.PHOTO),
    DRAG(Category.ONE_FINGER, 1, Script.Target.PHOTO),
    FLING(Category.ONE_FINGER, 1, Script.Target.PHOTO),
    QUICK_SCALE(Category.ONE_FINGER, 1, Script.Target.PHOTO),
    DRAG_DROP(Category.ONE_FINGER, 1, Script.Target.CHIPS),
    BACK(Category.ONE_FINGER, 1, Script.Target.EDGE),
    // Con varios dedos: solo llegan si la pantalla (o el emulador) manda varios dedos a la vez.
    PINCH_OUT(Category.MULTI_FINGER, 2, Script.Target.PHOTO),
    PINCH_IN(Category.MULTI_FINGER, 2, Script.Target.PHOTO),
    ROTATE(Category.MULTI_FINGER, 2, Script.Target.PHOTO),
    PAN_2(Category.MULTI_FINGER, 2, Script.Target.PHOTO),
    TAP_2(Category.MULTI_FINGER, 2, Script.Target.PHOTO),
    TAP_3(Category.MULTI_FINGER, 3, Script.Target.PHOTO),
    SWIPE_3(Category.MULTI_FINGER, 3, Script.Target.PHOTO),
    DRAG_TWO(Category.MULTI_FINGER, 2, Script.Target.CHIPS),
    FIVE(Category.MULTI_FINGER, 5, Script.Target.PHOTO);

    /** Grupo de la lista. */
    public enum Category {
        ONE_FINGER, MULTI_FINGER
    }

    public final Category category;
    /** Dedos que hacen falta a la vez. */
    public final int fingers;
    /** Dónde se hace. */
    public final Script.Target target;

    Gesture(Category category, int fingers, Script.Target target) {
        this.category = category;
        this.fingers = fingers;
        this.target = target;
    }

    /** Si necesita varios dedos a la vez (lo que el emulador original no manda). */
    public boolean multi() {
        return category == Category.MULTI_FINGER;
    }
}
