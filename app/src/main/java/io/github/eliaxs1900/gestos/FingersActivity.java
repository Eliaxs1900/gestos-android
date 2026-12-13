// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.os.Bundle;

/**
 * Ver los dedos: toda la pantalla para tocar, con los datos de cada dedo (número, posición,
 * velocidad, presión, tamaño y tipo), el máximo de dedos a la vez y las muestras por segundo, a
 * la manera de «Ubicación del puntero» de Android. Es la prueba más directa de si llegan varios
 * dedos: en el emulador original el máximo no pasa de 1. Cinco dedos aquí superan su prueba.
 */
public final class FingersActivity extends BaseActivity {
    private FingerView fingers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fingers);
        Ui.header(this, getString(R.string.fingers_view), true, () -> fingers.clearFingers());
        fingers = findViewById(R.id.fingers);
        fingers.setPointerLocation(true, true, true);
    }

    @Override
    public void onSessionChanged() {
        Ui.variantBand(this);
        fingers.invalidate();
    }
}
