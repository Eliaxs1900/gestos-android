// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

/**
 * Lo común a todas las pantallas: el idioma elegido en la app, los extras que se pueden pasar
 * desde adb y repintarse cuando cambia la sesión mientras están a la vista.
 *
 * Extras (todas las pantallas):
 *   --es variante modificado|original|«texto»   qué emulador o dispositivo es (franja de arriba)
 *   --ez reiniciar true                          deja todas las pruebas pendientes
 *   --es idioma es|en|sistema                    idioma de la app
 */
abstract class BaseActivity extends Activity implements Session.Listener {
    static final String EXTRA_VARIANT = "variante";
    static final String EXTRA_RESET = "reiniciar";
    static final String EXTRA_LANGUAGE = "idioma";
    /** Se guarda al volver a crear la pantalla por el extra del idioma: lo de abrirla aún está por hacer. */
    private static final String STATE_START_PENDING = "gestos.inicio_pendiente";

    private String createdWith;
    private boolean relaunching;
    private boolean freshStart;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(Lang.wrap(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Los extras cuentan solo la primera vez: si la pantalla se vuelve a crear (al cambiar el
        // idioma, por ejemplo), Android le vuelve a dar el mismo Intent y no hay que reiniciar
        // otra vez. Entonces savedInstanceState no es null.
        boolean first = savedInstanceState == null;
        // El idioma se aplica al crear la pantalla (attachBaseContext ya ha pasado): si el extra
        // lo cambia, la pantalla se vuelve a crear.
        boolean relaunch = first && applyLanguageExtra(getIntent());
        createdWith = Lang.chosen(this);
        if (first) {
            // Recién creada, todo está ya a cero: no hace falta onReset().
            applyExtras(getIntent(), false);
        }
        // Lo que se hace una sola vez al abrir la pantalla (la autoprueba, ir a una prueba) espera,
        // si el idioma obliga a volver a crearla, a la pantalla nueva.
        relaunching = relaunch;
        freshStart = (first && !relaunch)
                || (savedInstanceState != null && savedInstanceState.getBoolean(STATE_START_PENDING));
        if (relaunch) {
            recreate();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (relaunching) {
            outState.putBoolean(STATE_START_PENDING, true);
        }
    }

    /**
     * Si la pantalla acaba de abrirse (y no se ha vuelto a crear al girar o al cambiar el idioma
     * en la app): entonces toca lo que piden los extras del Intent, como la autoprueba.
     */
    boolean isFreshStart() {
        return freshStart;
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        boolean relaunch = applyLanguageExtra(intent);
        applyExtras(intent, !relaunch);
        if (relaunch) {
            recreate();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Si el idioma se cambió en otra pantalla, esta se vuelve a crear al volver a ella.
        if (createdWith != null && !createdWith.equals(Lang.chosen(this))) {
            recreate();
            return;
        }
        session().addListener(this);
        onSessionChanged();
    }

    @Override
    protected void onPause() {
        session().removeListener(this);
        super.onPause();
    }

    Session session() {
        return Session.get(this);
    }

    private boolean applyLanguageExtra(Intent intent) {
        String lang = intent == null ? null : intent.getStringExtra(EXTRA_LANGUAGE);
        if (lang == null) {
            return false;
        }
        String tag = "sistema".equals(lang) || "system".equals(lang) ? "" : lang;
        if (tag.equals(Lang.chosen(this))) {
            return false;
        }
        Lang.set(this, tag);
        return true;
    }

    private void applyExtras(Intent intent, boolean resetViews) {
        if (intent == null) {
            return;
        }
        String variant = intent.getStringExtra(EXTRA_VARIANT);
        if (variant != null) {
            session().setVariant(variant);
        }
        if (intent.getBooleanExtra(EXTRA_RESET, false)) {
            session().reset();
            if (resetViews) {
                onReset();
            }
        }
    }

    /** Además de dejar las pruebas pendientes, cada pantalla vuelve a poner lo suyo como al principio. */
    void onReset() {
    }
}
