// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos.core;

/**
 * El guion de cada prueba: cómo se hace el gesto con dedos simulados, en una zona de «width» por
 * «height» píxeles (coordenadas de la zona, no de la pantalla). Los tiempos imitan los de un dedo
 * de verdad: Android, por ejemplo, no lanza (fling) si pasan más de 40 ms entre el último
 * movimiento y levantar el dedo, y la pulsación larga necesita unos 400 ms quieto.
 */
public final class Scripts {
    /** Dónde están las fichas y las cestas de arrastrar y soltar (se pregunta al empezar el gesto). */
    public interface ChipLayout {
        /** Centro de la ficha «chip» en out[0] y out[1]. */
        void chip(int chip, float[] out);

        /** Centro de la cesta «zone» (0 es la bandeja; 1 y 2, las cestas) en out[0] y out[1]. */
        void zone(int zone, float[] out);
    }

    private Scripts() {
    }

    /**
     * El guion de una prueba. «chips» hace falta en las de arrastrar y soltar; en las demás puede
     * ser null. Atrás desde el borde va de x = 1 hacia dentro (lo inyectan las pruebas del
     * dispositivo en el sistema; a una vista no le llega).
     */
    public static Script forGesture(Gesture g, float width, float height, ChipLayout chips) {
        final float cx = width / 2f;
        final float cy = height / 2f;
        final float d = Math.min(width, height);
        ScriptBuilder b = new ScriptBuilder();
        switch (g) {
            case TAP:
                b.gesture(1, Route.fixed(cx - d * 0.3f, cy - d * 0.3f), 0, 60, 0, false);
                break;
            case DOUBLE_TAP:
                b.gesture(1, Route.fixed(cx + d * 0.3f, cy - d * 0.3f), 0, 60, 0, false)
                        .pause(90)
                        .gesture(1, Route.fixed(cx + d * 0.3f, cy - d * 0.3f), 0, 60, 0, false);
                break;
            case LONG_PRESS:
                b.gesture(1, Route.fixed(cx - d * 0.3f, cy + d * 0.3f), 10, 90, 0, false);
                break;
            case DRAG:
                b.gesture(1, Route.line(cx - d * 0.2f, cy, cx + d * 0.2f, cy), 20, 30, 150, false);
                break;
            case FLING:
                b.gesture(1, Route.line(cx, cy + d * 0.25f, cx, cy - d * 0.25f), 6, 12, 0, false);
                break;
            case QUICK_SCALE:
                b.gesture(1, Route.fixed(cx, cy), 0, 60, 0, false)
                        .pause(90)
                        .gesture(1, Route.line(cx, cy, cx, cy + d * 0.25f), 15, 30, 150, false);
                break;
            case DRAG_DROP:
                b.gesture(1, chipRoute(chips, new int[] {0}, new int[] {1}), 15, 25, 100, false);
                break;
            case BACK:
                b.gesture(1, Route.line(1f, cy, width * 0.45f, cy), 15, 16, 90, false);
                break;
            case PINCH_OUT:
                b.gesture(2, (f, p, o) -> {
                    o[0] = cx + (f == 0 ? -1 : 1) * d * (0.125f + 0.275f * p);
                    o[1] = cy;
                }, 15, 30, 150, false);
                break;
            case PINCH_IN:
                b.gesture(2, (f, p, o) -> {
                    o[0] = cx + (f == 0 ? -1 : 1) * d * (0.4f - 0.275f * p);
                    o[1] = cy;
                }, 15, 30, 150, false);
                break;
            case ROTATE:
                b.gesture(2, (f, p, o) -> {
                    double a = Math.toRadians(90.0 * p) + (f == 0 ? Math.PI : 0.0);
                    o[0] = cx + d * 0.25f * (float) Math.cos(a);
                    o[1] = cy + d * 0.25f * (float) Math.sin(a);
                }, 20, 30, 150, false);
                break;
            case PAN_2:
                b.gesture(2, (f, p, o) -> {
                    o[0] = cx + (f == 0 ? -1 : 1) * d * 0.1f;
                    o[1] = cy - d * 0.2f + d * 0.4f * p;
                }, 20, 30, 150, false);
                break;
            case TAP_2:
                b.gesture(2, (f, p, o) -> {
                    o[0] = cx + (f == 0 ? -1 : 1) * d * 0.1f;
                    o[1] = cy;
                }, 0, 60, 0, false);
                break;
            case TAP_3:
                b.gesture(3, (f, p, o) -> {
                    o[0] = cx + (f - 1) * d * 0.12f;
                    o[1] = cy;
                }, 0, 60, 0, false);
                break;
            case SWIPE_3:
                b.gesture(3, (f, p, o) -> {
                    o[0] = cx + (f - 1) * d * 0.12f;
                    o[1] = cy + d * 0.25f - d * 0.5f * p;
                }, 6, 12, 0, false);
                break;
            case DRAG_TWO:
                b.gesture(2, chipRoute(chips, new int[] {1, 2}, new int[] {2, 1}), 15, 25, 100, false);
                break;
            case FIVE:
                b.gesture(5, (f, p, o) -> {
                    o[0] = cx + (f - 2) * d * 0.15f;
                    o[1] = cy + (f % 2) * d * 0.06f;
                }, 0, 100, 0, false);
                break;
            default:
                throw new IllegalArgumentException("sin guion: " + g);
        }
        return b.build(g, g.target);
    }

    /**
     * Dos dedos que bajan, se mueven un poco y el sistema cancela (ACTION_CANCEL): no debe contar
     * como ningún gesto.
     */
    public static Script cancelled(float width, float height) {
        final float cx = width / 2f;
        final float cy = height / 2f;
        final float d = Math.min(width, height);
        return new ScriptBuilder().gesture(2, (f, p, o) -> {
            o[0] = cx + (f == 0 ? -1 : 1) * d * 0.1f;
            o[1] = cy + d * 0.05f * p;
        }, 3, 30, 0, true).build(null, Script.Target.PHOTO);
    }

    /** Cada dedo coge una ficha y la lleva al centro de una cesta (se miden al bajar el primer dedo). */
    private static Route chipRoute(ChipLayout chips, int[] chip, int[] zone) {
        if (chips == null) {
            throw new IllegalArgumentException("arrastrar y soltar necesita saber dónde están las fichas");
        }
        return new Route() {
            private final float[][] from = new float[chip.length][2];
            private final float[][] to = new float[chip.length][2];

            @Override
            public void begin() {
                for (int i = 0; i < chip.length; i++) {
                    chips.chip(chip[i], from[i]);
                    chips.zone(zone[i], to[i]);
                }
            }

            @Override
            public void at(int finger, float progress, float[] out) {
                out[0] = from[finger][0] + (to[finger][0] - from[finger][0]) * progress;
                out[1] = from[finger][1] + (to[finger][1] - from[finger][1]) * progress;
            }
        };
    }
}
