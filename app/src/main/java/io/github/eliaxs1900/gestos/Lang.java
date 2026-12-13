// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.os.LocaleList;

import java.util.Locale;

/**
 * El idioma de la app. Por defecto, el del sistema (o el que se elija para la app en los ajustes
 * de Android 13 o posterior); el botón «English/Español» lo cambia dentro de la app, sin tocar el
 * sistema, para poder grabar las dos versiones. Se guarda la elección y cada pantalla se crea con
 * ella (BaseActivity); los mensajes que se escriben fuera de una pantalla usan localized().
 */
final class Lang {
    private static final String PREFS = "gestos";
    private static final String KEY = "idioma";
    private static Context cached;
    private static String cachedTag;

    private Lang() {
    }

    /** El idioma elegido en la app («es», «en») o vacío si se sigue al sistema. */
    static String chosen(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "");
    }

    /** El contexto con el idioma elegido; tal cual si se sigue al sistema. */
    static Context wrap(Context base) {
        String tag = chosen(base);
        if (tag.isEmpty()) {
            return base;
        }
        Configuration cfg = new Configuration(base.getResources().getConfiguration());
        cfg.setLocales(new LocaleList(Locale.forLanguageTag(tag)));
        return base.createConfigurationContext(cfg);
    }

    /** Un contexto para textos con el idioma elegido, válido fuera de las pantallas. */
    static synchronized Context localized(Context any) {
        Context app = any.getApplicationContext();
        String tag = chosen(app);
        if (cached == null || !tag.equals(cachedTag)) {
            cached = wrap(app);
            cachedTag = tag;
        }
        return cached;
    }

    /** El idioma en que se ve ahora la pantalla. */
    static String current(Context c) {
        return c.getResources().getConfiguration().getLocales().get(0).getLanguage();
    }

    /** Cambia entre español e inglés y vuelve a crear la pantalla con el idioma nuevo. */
    static void toggle(Activity a) {
        String next = "es".equals(current(a)) ? "en" : "es";
        set(a, next);
        a.recreate();
    }

    /** Fija el idioma («es», «en» o vacío para seguir al sistema), p. ej. desde adb. */
    static void set(Context c, String tag) {
        c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY, tag == null ? "" : tag).apply();
    }
}
