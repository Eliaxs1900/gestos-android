// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import io.github.eliaxs1900.gestos.core.Gesture;
import io.github.eliaxs1900.gestos.core.Results;

import java.util.ArrayList;
import java.util.List;

/**
 * La lista de pruebas, a la manera de CTS Verifier: por categorías, con el estado de cada prueba
 * en su fila (✓ superada, ✗ no funciona, – omitida, ○ pendiente), el resumen arriba y los accesos
 * a la zona libre, a «ver los dedos» y al informe. Tocar una prueba abre su pantalla.
 *
 * Extras, además de los de BaseActivity:
 *   --es prueba PINCH_OUT     abre esa prueba
 *   --ez autoprueba true      abre la zona libre y la recorre con dedos simulados
 */
public final class MainActivity extends BaseActivity {
    static final String EXTRA_TEST = "prueba";
    static final String EXTRA_SELF_TEST = "autoprueba";

    private final Adapter adapter = new Adapter();
    private TextView summary;
    private TextView device;
    private Button start;
    private ProgressStripView strip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Ui.header(this, getString(R.string.app_name), false, null);
        summary = findViewById(R.id.summary);
        device = findViewById(R.id.device);
        strip = findViewById(R.id.strip);
        start = findViewById(R.id.start);
        start.setOnClickListener(v -> {
            Gesture next = session().results().nextPending(null);
            if (next != null) {
                TestActivity.open(this, next);
            }
        });
        findViewById(R.id.free).setOnClickListener(v -> startActivity(new Intent(this, PlaygroundActivity.class)));
        findViewById(R.id.fingers).setOnClickListener(v -> startActivity(new Intent(this, FingersActivity.class)));
        findViewById(R.id.report).setOnClickListener(v -> startActivity(new Intent(this, ReportActivity.class)));
        ListView list = findViewById(R.id.list);
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> {
            Object item = adapter.getItem(position);
            if (item instanceof Gesture) {
                TestActivity.open(this, (Gesture) item);
            }
        });
        if (isFreshStart()) {
            route(getIntent());
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        route(intent);
    }

    /** Los extras que llevan a otra pantalla. */
    private void route(Intent intent) {
        if (intent == null) {
            return;
        }
        if (intent.getBooleanExtra(EXTRA_SELF_TEST, false)) {
            startActivity(new Intent(this, PlaygroundActivity.class).putExtra(EXTRA_SELF_TEST, true));
            return;
        }
        String id = intent.getStringExtra(EXTRA_TEST);
        if (id != null) {
            try {
                TestActivity.open(this, Gesture.valueOf(id));
            } catch (IllegalArgumentException ignored) {
                // Una prueba que no existe: se queda en la lista.
            }
        }
    }

    @Override
    public void onSessionChanged() {
        Ui.variantBand(this);
        Results r = session().results();
        int total = Gesture.values().length;
        summary.setText(getString(R.string.summary, r.count(Results.Status.PASSED, null), total,
                r.count(Results.Status.FAILED, null), r.count(Results.Status.SKIPPED, null)));
        device.setText(getString(R.string.device_line, Ui.touchSupport(this), session().maxFingers()));
        Gesture next = r.nextPending(null);
        start.setEnabled(next != null);
        start.setText(next == null ? getString(R.string.all_done)
                : r.count(Results.Status.PENDING, null) == total ? getString(R.string.start_tests)
                : getString(R.string.continue_tests));
        strip.invalidate();
        adapter.notifyDataSetChanged();
    }

    /** La lista: una cabecera por categoría y una fila por prueba. */
    private final class Adapter extends BaseAdapter {
        private final List<Object> items = new ArrayList<>();

        Adapter() {
            for (Gesture.Category c : Gesture.Category.values()) {
                items.add(c);
                for (Gesture g : Gesture.values()) {
                    if (g.category == c) {
                        items.add(g);
                    }
                }
            }
        }

        @Override
        public int getCount() {
            return items.size();
        }

        @Override
        public Object getItem(int position) {
            return items.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public int getViewTypeCount() {
            return 2;
        }

        @Override
        public int getItemViewType(int position) {
            return items.get(position) instanceof Gesture ? 1 : 0;
        }

        @Override
        public boolean isEnabled(int position) {
            return items.get(position) instanceof Gesture;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            Object item = items.get(position);
            LayoutInflater inflater = getLayoutInflater();
            if (item instanceof Gesture.Category) {
                View v = convertView != null ? convertView : inflater.inflate(R.layout.row_header, parent, false);
                Gesture.Category c = (Gesture.Category) item;
                Results r = session().results();
                int n = 0;
                for (Gesture g : Gesture.values()) {
                    if (g.category == c) {
                        n++;
                    }
                }
                boolean multi = c == Gesture.Category.MULTI_FINGER;
                String title = getString(multi ? R.string.category_multi_finger : R.string.category_one_finger)
                        + "  ·  " + r.count(Results.Status.PASSED, c) + "/" + n;
                ((TextView) v.findViewById(R.id.title)).setText(title);
                String note = getString(multi ? R.string.category_multi_finger_note : R.string.category_one_finger_note);
                if (multi && Ui.isOriginal(MainActivity.this)) {
                    note = getString(R.string.expected_original);
                } else if (multi && session().maxFingers() == 1) {
                    note = note + " " + getString(R.string.multi_not_seen);
                }
                ((TextView) v.findViewById(R.id.note)).setText(note);
                return v;
            }
            View v = convertView != null ? convertView : inflater.inflate(R.layout.row_test, parent, false);
            Gesture g = (Gesture) item;
            Results.Status status = session().results().get(g).status();
            TextView mark = v.findViewById(R.id.mark);
            mark.setText(Texts.mark(status));
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(Texts.color(status));
            mark.setBackground(bg);
            ((TextView) v.findViewById(R.id.name)).setText(Texts.name(g));
            String hint = getString(Texts.hint(g));
            if (status != Results.Status.PENDING) {
                hint = getString(Texts.status(status)) + " · " + hint;
            }
            ((TextView) v.findViewById(R.id.hint)).setText(hint);
            ((TextView) v.findViewById(R.id.fingers)).setText(Texts.fingers(MainActivity.this, g.fingers));
            return v;
        }
    }
}
