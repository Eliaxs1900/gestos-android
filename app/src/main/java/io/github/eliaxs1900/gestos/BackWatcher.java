// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.app.Activity;
import android.os.Build;
import android.window.BackEvent;
import android.window.OnBackAnimationCallback;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

/**
 * «Atrás desde el borde» lo reconoce el sistema, no la app. Con este aviso (Android 13 o
 * posterior) la app lo recibe en vez de cerrarse y supera la prueba; en Android 14 o posterior,
 * además, ve cómo avanza el dedo y desde qué borde viene. Un «atrás» con un botón o una tecla
 * llega sin que empiece el gesto, y entonces no cuenta.
 */
final class BackWatcher {
    private final Activity activity;
    private final Session session;
    private OnBackInvokedCallback callback;

    BackWatcher(Activity activity) {
        this.activity = activity;
        this.session = Session.get(activity);
    }

    /** Empieza a recibir «atrás». En Android 12 o anterior no hace nada: ver onBackPressed de cada pantalla. */
    void register() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            callback = new Animated();
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            callback = () -> session.hit(io.github.eliaxs1900.gestos.core.Gesture.BACK,
                    activity.getString(R.string.msg_back, ""));
        } else {
            return;
        }
        activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
    }

    void unregister() {
        if (callback != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(callback);
            callback = null;
        }
    }

    /** Android 14 o posterior: el gesto con su avance y su borde. */
    private final class Animated implements OnBackAnimationCallback {
        private String side;

        @Override
        public void onBackStarted(BackEvent e) {
            if (e.getSwipeEdge() == BackEvent.EDGE_LEFT) {
                side = activity.getString(R.string.edge_left);
            } else if (e.getSwipeEdge() == BackEvent.EDGE_RIGHT) {
                side = activity.getString(R.string.edge_right);
            } else {
                side = null;
            }
            if (side != null) {
                session.live(activity.getString(R.string.msg_back_progress, side, 0));
            }
        }

        @Override
        public void onBackProgressed(BackEvent e) {
            if (side != null) {
                session.live(activity.getString(R.string.msg_back_progress, side, Math.round(e.getProgress() * 100f)));
            }
        }

        @Override
        public void onBackCancelled() {
            if (side != null) {
                session.note(activity.getString(R.string.msg_back_cancelled));
            }
            side = null;
        }

        @Override
        public void onBackInvoked() {
            if (side == null) {
                session.note(activity.getString(R.string.back_key));
            } else {
                session.hit(io.github.eliaxs1900.gestos.core.Gesture.BACK, activity.getString(R.string.msg_back, side));
            }
            side = null;
        }
    }
}
