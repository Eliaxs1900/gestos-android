// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

/** Piezas de pantalla comunes: la cabecera, la franja de la comparación y lo que dice la pantalla táctil. */
final class Ui {
    private Ui() {
    }

    /**
     * La cabecera: título, «volver» si hace falta, idioma y reiniciar (con confirmación, como en
     * CTS Verifier). «onReset» deja la pantalla como al principio, además de las pruebas.
     */
    static void header(Activity a, CharSequence title, boolean back, Runnable onReset) {
        ((TextView) a.findViewById(R.id.title)).setText(title);
        Button backButton = a.findViewById(R.id.back);
        backButton.setVisibility(back ? View.VISIBLE : View.GONE);
        backButton.setOnClickListener(v -> a.finish());
        a.findViewById(R.id.lang).setOnClickListener(v -> Lang.toggle(a));
        a.findViewById(R.id.reset).setOnClickListener(v -> new AlertDialog.Builder(a)
                .setMessage(R.string.reset_confirm)
                .setPositiveButton(R.string.reset, (d, w) -> {
                    Session.get(a).reset();
                    if (onReset != null) {
                        onReset.run();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show());
    }

    /** La franja de arriba: qué emulador o dispositivo es, si lo dijo quien abrió la app. */
    static void variantBand(Activity a) {
        TextView band = a.findViewById(R.id.variant);
        String v = Session.get(a).variant();
        if (v == null) {
            band.setVisibility(View.GONE);
            return;
        }
        band.setVisibility(View.VISIBLE);
        if ("modificado".equals(v) || "modified".equals(v)) {
            band.setBackgroundColor(a.getColor(R.color.variant_modified));
            band.setText(R.string.variant_modified);
        } else if ("original".equals(v)) {
            band.setBackgroundColor(a.getColor(R.color.variant_original));
            band.setText(R.string.variant_original);
        } else {
            band.setBackgroundColor(a.getColor(R.color.variant_other));
            band.setText(v);
        }
    }

    /** Si la app se abrió como «emulador original»: ahí las pruebas de varios dedos deben fallar. */
    static boolean isOriginal(Activity a) {
        return "original".equals(Session.get(a).variant());
    }

    /** Lo que la pantalla dice admitir, según las funciones que declara el sistema. */
    static String touchSupport(Activity a) {
        PackageManager pm = a.getPackageManager();
        if (pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN_MULTITOUCH_JAZZHAND)) {
            return a.getString(R.string.touch_jazzhand);
        }
        if (pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN_MULTITOUCH_DISTINCT)) {
            return a.getString(R.string.touch_distinct);
        }
        if (pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN_MULTITOUCH)) {
            return a.getString(R.string.touch_multi);
        }
        if (pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN)) {
            return a.getString(R.string.touch_single);
        }
        if (pm.hasSystemFeature(PackageManager.FEATURE_FAKETOUCH)) {
            return a.getString(R.string.touch_fake);
        }
        return a.getString(R.string.touch_none);
    }
}
