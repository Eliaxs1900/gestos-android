// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.InputDevice;
import android.widget.TextView;
import android.widget.Toast;

import io.github.eliaxs1900.gestos.core.Gesture;
import io.github.eliaxs1900.gestos.core.Report;
import io.github.eliaxs1900.gestos.core.Results;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * El informe: el dispositivo, la pantalla, lo que dice admitir la pantalla táctil, el máximo de
 * dedos visto, las muestras por segundo y cada prueba con su estado, su hora y lo medido. Se puede
 * compartir como texto o copiar en JSON (core.Report). También se guarda en la carpeta de la app,
 * para leerlo desde el Mac sin tocar la pantalla:
 *
 *   adb shell cat /sdcard/Android/data/io.github.eliaxs1900.gestos/files/informe.json
 */
public final class ReportActivity extends BaseActivity {
    static final String JSON_FILE = "informe.json";
    static final String TEXT_FILE = "informe.txt";

    private TextView text;
    private TextView saved;
    private String json = "";
    private String plain = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);
        Ui.header(this, getString(R.string.report_title), true, null);
        text = findViewById(R.id.text);
        saved = findViewById(R.id.saved);
        findViewById(R.id.share).setOnClickListener(v -> startActivity(Intent.createChooser(
                new Intent(Intent.ACTION_SEND).setType("text/plain")
                        .putExtra(Intent.EXTRA_SUBJECT, getString(R.string.report_header, version(), ""))
                        .putExtra(Intent.EXTRA_TEXT, plain + "\n\n" + json), getString(R.string.report_share))));
        findViewById(R.id.copy).setOnClickListener(v -> {
            ClipboardManager cm = getSystemService(ClipboardManager.class);
            cm.setPrimaryClip(ClipData.newPlainText("Gestos", json));
            Toast.makeText(this, R.string.report_copied, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onSessionChanged() {
        Ui.variantBand(this);
        String date = OffsetDateTime.now().truncatedTo(ChronoUnit.SECONDS).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        Report.Device d = device();
        Results r = session().results();
        json = Report.json(d, r, date);
        plain = text(d, r, date);
        text.setText(plain);
        File dir = getExternalFilesDir(null);
        if (dir != null && write(new File(dir, JSON_FILE), json) && write(new File(dir, TEXT_FILE), plain)) {
            saved.setText(getString(R.string.report_saved, new File(dir, JSON_FILE).getAbsolutePath()));
            Log.i(Session.TAG, "REPORT " + new File(dir, JSON_FILE).getAbsolutePath());
        }
    }

    private String version() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            return info.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "?";
        }
    }

    private Report.Device device() {
        Report.Device d = new Report.Device();
        d.appVersion = version();
        d.manufacturer = Build.MANUFACTURER;
        d.model = Build.MODEL;
        d.androidRelease = Build.VERSION.RELEASE;
        d.sdk = Build.VERSION.SDK_INT;
        d.variant = session().variant();
        d.locale = getResources().getConfiguration().getLocales().get(0).toLanguageTag();
        DisplayMetrics m = getResources().getDisplayMetrics();
        Display display = getDisplay();
        if (display != null) {
            d.widthPx = display.getMode().getPhysicalWidth();
            d.heightPx = display.getMode().getPhysicalHeight();
            d.refreshHz = Math.round(display.getRefreshRate());
        }
        d.densityDpi = m.densityDpi;
        PackageManager pm = getPackageManager();
        d.touchscreen = pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN);
        d.multitouch = pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN_MULTITOUCH);
        d.multitouchDistinct = pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN_MULTITOUCH_DISTINCT);
        d.multitouchJazzhand = pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN_MULTITOUCH_JAZZHAND);
        d.fakeTouch = pm.hasSystemFeature(PackageManager.FEATURE_FAKETOUCH);
        for (int id : InputDevice.getDeviceIds()) {
            InputDevice dev = InputDevice.getDevice(id);
            if (dev != null && dev.supportsSource(InputDevice.SOURCE_TOUCHSCREEN)) {
                d.touchDevices.add(dev.getName());
            }
        }
        d.maxFingers = session().maxFingers();
        d.samplesPerSecond = session().sampleRate();
        return d;
    }

    private String text(Report.Device d, Results r, String date) {
        StringBuilder sb = new StringBuilder();
        sb.append(getString(R.string.report_header, d.appVersion, date)).append("\n\n");
        sb.append(getString(R.string.report_device, d.manufacturer, d.model, d.androidRelease, d.sdk)).append('\n');
        if (d.variant != null) {
            String v = "modificado".equals(d.variant) ? getString(R.string.variant_modified)
                    : "original".equals(d.variant) ? getString(R.string.variant_original) : d.variant;
            sb.append(getString(R.string.report_variant, v)).append('\n');
        }
        sb.append(getString(R.string.report_screen, d.widthPx, d.heightPx, d.densityDpi, d.refreshHz)).append('\n');
        sb.append(getString(R.string.report_touch, Ui.touchSupport(this))).append('\n');
        if (!d.touchDevices.isEmpty()) {
            sb.append(getString(R.string.report_input, Report.compactNames(d.touchDevices))).append('\n');
        }
        String rate = d.samplesPerSecond > 0 ? getString(R.string.fingers_rate_short, d.samplesPerSecond)
                : getString(R.string.report_rate_unknown);
        sb.append(getString(R.string.report_fingers, d.maxFingers, rate)).append("\n\n");
        int total = Gesture.values().length;
        sb.append(getString(R.string.summary, r.count(Results.Status.PASSED, null), total,
                r.count(Results.Status.FAILED, null), r.count(Results.Status.SKIPPED, null))).append('\n');
        for (Gesture.Category c : Gesture.Category.values()) {
            sb.append('\n').append(getString(c == Gesture.Category.MULTI_FINGER
                    ? R.string.category_multi_finger : R.string.category_one_finger)).append('\n');
            for (Gesture g : Gesture.values()) {
                if (g.category != c) {
                    continue;
                }
                Results.Entry e = r.get(g);
                String when = e.time() > 0 ? Session.clock(e.time()) : "—";
                if (e.status() == Results.Status.PASSED) {
                    sb.append(getString(R.string.report_line_passed, getString(Texts.name(g)), when,
                            e.detail().isEmpty() ? "×" + e.count() : e.detail()));
                } else {
                    sb.append(getString(R.string.report_line_other, Texts.mark(e.status()), getString(Texts.name(g)),
                            getString(Texts.status(e.status()))));
                }
                sb.append('\n');
            }
        }
        return sb.toString();
    }

    private static boolean write(File f, String content) {
        try (FileOutputStream out = new FileOutputStream(f)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
            return true;
        } catch (IOException e) {
            Log.w(Session.TAG, "no se pudo guardar " + f, e);
            return false;
        }
    }
}
