// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos.core;

/**
 * Qué gesto ha sido, decidido al subir el último dedo con lo que se ha medido mientras tanto.
 * Los detectores de Android (GestureDetector y ScaleGestureDetector) reconocen el toque, el doble
 * toque, la pulsación larga, el desplazamiento, el lanzamiento y el pellizco; lo que no traen
 * (toques y deslizamientos con varios dedos) se decide aquí. Sin Android, para probarlo en la JVM.
 */
public final class GestureClassifier {
    /** Tiempo máximo de un toque con varios dedos, de bajar el primero a subir el último. */
    public static final long MULTI_TAP_MAX_MS = 600;
    /**
     * Velocidad desde la que «deslizar» cuenta como rápido. Android lanza (fling) desde 50 dp/s,
     * así que un arrastre lento que se suelta en marcha también sería un lanzamiento; aquí cuenta
     * como arrastre.
     */
    public static final float FLING_MIN_DP_S = 600f;

    /** Lo medido de un gesto, del primer dedo que baja al último que sube. */
    public static final class Stroke {
        /** Dedos que hubo a la vez como mucho. */
        public int maxPointers;
        public long durationMs;
        /** Lo que más se alejó un dedo de donde bajó, en píxeles. */
        public float maxMovePx;
        /** Lo que un dedo se puede mover sin dejar de ser un toque, en píxeles. */
        public float tapSlopPx;
        /** Si ya contó como pellizco o como giro: entonces no es además un arrastre. */
        public boolean shaped;
        /** Si Android lo lanzó (onFling) y con qué velocidad, en píxeles por segundo. */
        public boolean flung;
        public float flingVx;
        public float flingVy;
        /** Si se desplazó lo bastante para ser un arrastre, con cuántos dedos y cuánto, en píxeles. */
        public boolean panning;
        public int panPointers;
        public float panX;
        public float panY;
        /** Píxeles por dp. */
        public float density = 1f;
    }

    /** El gesto reconocido y sus datos. */
    public static final class Outcome {
        public final Gesture gesture;
        public final int fingers;
        public final Geometry.Direction direction;
        /** Velocidad del lanzamiento en dp/s (0 si no lo hubo). */
        public final int speedDpS;
        /** Distancia recorrida en dp (0 si no aplica). */
        public final int distanceDp;

        Outcome(Gesture gesture, int fingers, Geometry.Direction direction, int speedDpS, int distanceDp) {
            this.gesture = gesture;
            this.fingers = fingers;
            this.direction = direction;
            this.speedDpS = speedDpS;
            this.distanceDp = distanceDp;
        }
    }

    private GestureClassifier() {
    }

    /** El gesto que ha sido, o null si no es ninguno de los de aquí (o ya contó como otro). */
    public static Outcome classify(Stroke s) {
        if (s.shaped) {
            return null;
        }
        int speed = s.flung ? Math.round((float) Math.hypot(s.flingVx, s.flingVy) / s.density) : 0;
        if (speed >= FLING_MIN_DP_S) {
            Geometry.Direction dir = Geometry.direction(s.flingVx, s.flingVy);
            Gesture g = s.maxPointers >= 3 ? Gesture.SWIPE_3 : s.maxPointers == 2 ? Gesture.PAN_2 : Gesture.FLING;
            return new Outcome(g, s.maxPointers, dir, speed, 0);
        }
        if (s.panning) {
            int dp = Math.round((float) Math.hypot(s.panX, s.panY) / s.density);
            Geometry.Direction dir = Geometry.direction(s.panX, s.panY);
            Gesture g = s.panPointers >= 3 ? Gesture.SWIPE_3 : s.panPointers == 2 ? Gesture.PAN_2 : Gesture.DRAG;
            return new Outcome(g, s.panPointers, dir, 0, dp);
        }
        if (s.maxPointers >= 2 && s.durationMs <= MULTI_TAP_MAX_MS && s.maxMovePx <= s.tapSlopPx) {
            Gesture g = s.maxPointers == 2 ? Gesture.TAP_2 : Gesture.TAP_3;
            return new Outcome(g, s.maxPointers, null, 0, 0);
        }
        return null;
    }
}
