// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import io.github.eliaxs1900.gestos.core.Gesture;
import io.github.eliaxs1900.gestos.core.Results;
import io.github.eliaxs1900.gestos.core.Script;

/**
 * Una prueba. Arriba, su ficha: cómo se hace, cuándo se supera y una demostración con dedos
 * simulados. En medio, la zona donde se hace (la foto, las fichas o los bordes); la prueba se
 * supera sola al reconocer el gesto. Abajo, la barra fija: «No funciona» y «Omitir» la marcan a
 * mano y «Siguiente» pasa a la siguiente de la lista. Con teclado: Intro, F y S.
 *
 * Los demás gestos que se hagan aquí también cuentan para sus pruebas.
 */
public final class TestActivity extends BaseActivity {
    static final String EXTRA_TEST = "prueba";

    private Gesture gesture;
    private GestureAreaView area;
    private ChipsView chips;
    private TextView live;
    private TextView result;
    private Button skip;
    private BackWatcher back;
    private Results.Status shown;

    static void open(Activity from, Gesture g) {
        from.startActivity(new Intent(from, TestActivity.class).putExtra(EXTRA_TEST, g.name()));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        gesture = parse(getIntent());
        setContentView(R.layout.activity_test);
        Ui.header(this, getString(Texts.name(gesture)), true, this::onReset);
        area = findViewById(R.id.area);
        chips = findViewById(R.id.chips);
        live = findViewById(R.id.live);
        result = findViewById(R.id.result);
        skip = findViewById(R.id.skip);

        int index = gesture.ordinal() + 1;
        int total = Gesture.values().length;
        ((TextView) findViewById(R.id.position)).setText(getString(R.string.test_position, index, total)
                + " · " + Texts.fingers(this, gesture.fingers));
        ((TextView) findViewById(R.id.how)).setText(Texts.howTo(gesture));
        ((TextView) findViewById(R.id.rule)).setText(getString(R.string.rule_label) + ": " + getString(Texts.rule(gesture)));
        if (gesture.multi() && Ui.isOriginal(this)) {
            TextView expected = findViewById(R.id.expected);
            expected.setText(R.string.expected_original);
            expected.setVisibility(View.VISIBLE);
        }
        ((DemoView) findViewById(R.id.demo)).setGesture(gesture);

        boolean onChips = gesture.target == Script.Target.CHIPS;
        chips.setVisibility(onChips ? View.VISIBLE : View.GONE);
        area.setVisibility(onChips ? View.GONE : View.VISIBLE);
        area.setEdgeHint(gesture == Gesture.BACK);
        area.setPointerLocation(true, false, false);

        findViewById(R.id.fail).setOnClickListener(v -> session().mark(gesture, Results.Status.FAILED));
        skip.setOnClickListener(v -> {
            Results.Status s = session().results().get(gesture).status();
            boolean undo = s == Results.Status.FAILED || s == Results.Status.SKIPPED;
            session().mark(gesture, undo ? Results.Status.PENDING : Results.Status.SKIPPED);
        });
        Button next = findViewById(R.id.next);
        boolean last = index == total;
        next.setText(last ? R.string.finish : R.string.next);
        next.setOnClickListener(v -> next());
        shown = session().results().get(gesture).status();
    }

    private static Gesture parse(Intent intent) {
        String id = intent == null ? null : intent.getStringExtra(EXTRA_TEST);
        try {
            return id == null ? Gesture.TAP : Gesture.valueOf(id);
        } catch (IllegalArgumentException e) {
            return Gesture.TAP;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // «Atrás desde el borde» solo se queda en la app en su prueba; en las demás, «atrás» vuelve a la lista.
        if (gesture == Gesture.BACK && back == null) {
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

    private void next() {
        int i = gesture.ordinal() + 1;
        if (i < Gesture.values().length) {
            open(this, Gesture.values()[i]);
        }
        finish();
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
            case KeyEvent.KEYCODE_N:
                next();
                return true;
            case KeyEvent.KEYCODE_F:
                session().mark(gesture, Results.Status.FAILED);
                return true;
            case KeyEvent.KEYCODE_S:
                session().mark(gesture, Results.Status.SKIPPED);
                return true;
            default:
                return super.onKeyUp(keyCode, event);
        }
    }

    @Override
    public void onSessionChanged() {
        Ui.variantBand(this);
        Session s = session();
        live.setText(s.liveOrLast(this));
        Results.Entry e = s.results().get(gesture);
        Results.Status status = e.status();
        String time = e.time() > 0 ? Session.clock(e.time()) : "";
        switch (status) {
            case PASSED:
                result.setText(e.detail().isEmpty() ? getString(R.string.result_passed_plain, time)
                        : getString(R.string.result_passed, time, e.detail()));
                break;
            case FAILED:
                result.setText(getString(R.string.result_failed, time));
                break;
            case SKIPPED:
                result.setText(getString(R.string.result_skipped, time));
                break;
            default:
                result.setText(R.string.result_pending);
                break;
        }
        result.setTextColor(status == Results.Status.PENDING ? getColor(R.color.text_secondary) : Texts.color(status));
        skip.setText(status == Results.Status.FAILED || status == Results.Status.SKIPPED
                ? R.string.mark_pending : R.string.mark_skipped);
        if (status == Results.Status.PASSED && shown != Results.Status.PASSED) {
            // Recién superada: una vibración corta de confirmación.
            result.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
        }
        shown = status;
        area.invalidate();
        chips.invalidate();
    }
}
