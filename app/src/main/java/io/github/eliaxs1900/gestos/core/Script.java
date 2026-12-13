// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Un gesto simulado: los toques de cada dedo con su hora, como los mandaría la pantalla. Lo usan
 * la autoprueba de la app (que los entrega a las vistas), la animación «cómo se hace» de cada
 * prueba y las pruebas automáticas en el dispositivo (que los inyectan en el sistema).
 *
 * Los dedos llevan como identificador su posición (0, 1, 2…): bajan en ese orden y suben al
 * revés, así que el índice y el identificador de cada dedo coinciden siempre.
 */
public final class Script {
    // Las mismas acciones que android.view.MotionEvent (valores fijos de la API de Android).
    public static final int DOWN = 0;
    public static final int UP = 1;
    public static final int MOVE = 2;
    public static final int CANCEL = 3;
    public static final int POINTER_DOWN = 5;
    public static final int POINTER_UP = 6;

    /** Dónde se hace el gesto. */
    public enum Target {
        /** La zona de gestos (la foto). */
        PHOTO,
        /** La zona de arrastrar y soltar (las fichas). */
        CHIPS,
        /** Desde el borde de la pantalla: lo reconoce el sistema, no la app. */
        EDGE
    }

    /** Un evento: la acción, el dedo al que se refiere (si baja o sube) y dónde están todos. */
    public static final class Frame {
        /** Milisegundos desde que empieza el guion. */
        public final long time;
        public final int action;
        /** El dedo que baja o sube en POINTER_DOWN y POINTER_UP; 0 en los demás. */
        public final int index;
        public final float[] x;
        public final float[] y;

        Frame(long time, int action, int index, float[] x, float[] y) {
            this.time = time;
            this.action = action;
            this.index = index;
            this.x = x;
            this.y = y;
        }

        public int pointers() {
            return x.length;
        }
    }

    public final Gesture gesture;
    public final Target target;
    private final List<Frame> frames;

    Script(Gesture gesture, Target target, List<Frame> frames) {
        this.gesture = gesture;
        this.target = target;
        this.frames = Collections.unmodifiableList(new ArrayList<>(frames));
    }

    public List<Frame> frames() {
        return frames;
    }

    /** Lo que dura, del primer evento al último. */
    public long duration() {
        return frames.isEmpty() ? 0 : frames.get(frames.size() - 1).time;
    }

    /** Si el guion se puede entregar a una vista (los gestos del sistema, no). */
    public boolean deliverableToView() {
        return target != Target.EDGE;
    }
}
