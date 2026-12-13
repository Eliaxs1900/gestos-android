// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.os.Bundle;
import android.widget.TextView;

/**
 * Zona libre: todas las pruebas en una sola pantalla, para grabar lado a lado el emulador con
 * multitáctil y el original. Arriba, la lista en dos columnas; en medio, el último gesto y los
 * dedos; abajo, la foto y las fichas. «Atrás desde el borde» se queda aquí (cuenta como gesto):
 * para volver a la lista, el botón de la cabecera.
 *
 * Con «--ez autoprueba true» se recorre sola con dedos simulados (SelfTest).
 */
public final class PlaygroundActivity extends BaseActivity {
    private ChecklistView checklist;
    private GestureAreaView area;
    private ChipsView chips;
    private TextView last;
    private TextView older;
    private TextView status;
    private BackWatcher back;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_playground);
        Ui.header(this, getString(R.string.free_play), true, this::onReset);
        checklist = findViewById(R.id.checklist);
        area = findViewById(R.id.area);
        chips = findViewById(R.id.chips);
        last = findViewById(R.id.last);
        older = findViewById(R.id.older);
        status = findViewById(R.id.status);
        if (isFreshStart() && getIntent().getBooleanExtra(MainActivity.EXTRA_SELF_TEST, false)) {
            // Cuando las vistas ya tienen tamaño.
            area.postDelayed(() -> {
                session().reset();
                onReset();
                new SelfTest(this, area, chips).run();
            }, 1000);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (back == null) {
            back = new BackWatcher(this);
            back.register();
        }
    }

    @Override
    protected void onPause() {
        if (back != null) {
            back.unregister();
            back = null;
        }
        super.onPause();
    }

    @Override
    void onReset() {
        area.reset();
        chips.reset();
    }

    @Override
    public void onSessionChanged() {
        Ui.variantBand(this);
        Session s = session();
        last.setText(s.liveOrLast(this));
        older.setText(s.olderLines());
        status.setText(s.statusLine(this));
        checklist.invalidate();
    }
}
