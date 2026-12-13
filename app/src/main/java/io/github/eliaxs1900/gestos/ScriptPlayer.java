// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.os.Handler;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;

import io.github.eliaxs1900.gestos.core.Script;

/**
 * Convierte los guiones de gestos simulados (core.Script) en MotionEvent de Android y los entrega
 * a una vista a su hora. Las pruebas automáticas del dispositivo usan toEvent() para inyectarlos
 * en el sistema, que es otro camino: allí pasan por el despachador de entrada de Android.
 */
final class ScriptPlayer {
    private ScriptPlayer() {
    }

    /**
     * La pantalla táctil del dispositivo. Android solo calcula el lanzamiento (fling) de un toque
     * que viene de un dispositivo que conoce: con el 0, deslizar rápido no se reconocería nunca.
     */
    static int touchscreenId() {
        for (int id : InputDevice.getDeviceIds()) {
            InputDevice device = InputDevice.getDevice(id);
            if (device != null && device.supportsSource(InputDevice.SOURCE_TOUCHSCREEN)) {
                return id;
            }
        }
        return 0;
    }

    /**
     * Entrega el guion a la vista empezando en «start» (reloj de uptime). Cada evento lleva su hora
     * prevista: así la velocidad del gesto no depende de lo que tarde la app en dibujar. Devuelve
     * la hora a la que termina.
     */
    static long play(Handler handler, View view, Script script, long start, int deviceId) {
        final long[] downTime = {start};
        for (Script.Frame f : script.frames()) {
            final long when = start + f.time;
            handler.postAtTime(() -> {
                if (f.action == Script.DOWN) {
                    downTime[0] = when;
                }
                MotionEvent ev = toEvent(f, downTime[0], when, 0f, 0f, deviceId);
                view.dispatchTouchEvent(ev);
                ev.recycle();
            }, when);
        }
        return start + script.duration();
    }

    /** Un evento del guion como MotionEvent, desplazado (offsetX, offsetY) (p. ej., a coordenadas de pantalla). */
    static MotionEvent toEvent(Script.Frame f, long downTime, long eventTime, float offsetX, float offsetY, int deviceId) {
        int count = f.pointers();
        MotionEvent.PointerProperties[] props = new MotionEvent.PointerProperties[count];
        MotionEvent.PointerCoords[] coords = new MotionEvent.PointerCoords[count];
        for (int i = 0; i < count; i++) {
            props[i] = new MotionEvent.PointerProperties();
            props[i].id = i;
            props[i].toolType = MotionEvent.TOOL_TYPE_FINGER;
            coords[i] = new MotionEvent.PointerCoords();
            coords[i].x = f.x[i] + offsetX;
            coords[i].y = f.y[i] + offsetY;
            coords[i].pressure = 1f;
            coords[i].size = 0.1f;
        }
        int action = f.action;
        if (action == Script.POINTER_DOWN || action == Script.POINTER_UP) {
            action |= f.index << MotionEvent.ACTION_POINTER_INDEX_SHIFT;
        }
        return MotionEvent.obtain(downTime, eventTime, action, count, props, coords, 0, 0, 1f, 1f, deviceId, 0,
                InputDevice.SOURCE_TOUCHSCREEN, 0);
    }
}
