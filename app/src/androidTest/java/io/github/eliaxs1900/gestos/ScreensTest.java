// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import io.github.eliaxs1900.gestos.core.Gesture;
import io.github.eliaxs1900.gestos.core.Results;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicReference;

/** Que cada pantalla se abre, que los extras de adb funcionan y que el informe se guarda. */
@RunWith(AndroidJUnit4.class)
public class ScreensTest {
    private static Context app() {
        return ApplicationProvider.getApplicationContext();
    }

    @Test
    public void listShowsEverythingPendingAfterReset() {
        Intent i = new Intent(app(), MainActivity.class)
                .putExtra(BaseActivity.EXTRA_RESET, true)
                .putExtra(BaseActivity.EXTRA_LANGUAGE, "en")
                .putExtra(BaseActivity.EXTRA_VARIANT, "modificado");
        try (ActivityScenario<MainActivity> s = ActivityScenario.launch(i)) {
            s.onActivity(a -> {
                assertEquals(Gesture.values().length, a.session().results().count(Results.Status.PENDING, null));
                assertEquals("modificado", a.session().variant());
                assertEquals(a.getString(R.string.start_tests), ((TextView) a.findViewById(R.id.start)).getText().toString());
            });
        }
    }

    @Test
    public void markingByHandShowsInTheList() {
        Intent i = new Intent(app(), MainActivity.class).putExtra(BaseActivity.EXTRA_RESET, true);
        try (ActivityScenario<MainActivity> s = ActivityScenario.launch(i)) {
            s.onActivity(a -> {
                a.session().mark(Gesture.FIVE, Results.Status.FAILED);
                a.session().mark(Gesture.BACK, Results.Status.SKIPPED);
                assertEquals(1, a.session().results().count(Results.Status.FAILED, null));
                assertEquals(a.getString(R.string.continue_tests), ((TextView) a.findViewById(R.id.start)).getText().toString());
            });
        }
    }

    @Test
    public void otherScreensOpen() {
        for (Class<?> c : new Class<?>[] {PlaygroundActivity.class, FingersActivity.class, TestActivity.class}) {
            try (ActivityScenario<?> s = ActivityScenario.launch(new Intent(app(), c))) {
                s.onActivity(a -> assertTrue(c.getSimpleName(), a.getWindow().getDecorView().isShown()));
            }
        }
    }

    @Test
    public void reportIsSavedAsJson() throws Exception {
        Intent i = new Intent(app(), ReportActivity.class).putExtra(BaseActivity.EXTRA_RESET, true);
        AtomicReference<File> dir = new AtomicReference<>();
        try (ActivityScenario<ReportActivity> s = ActivityScenario.launch(i)) {
            s.onActivity(a -> {
                a.session().hit(Gesture.PINCH_OUT, "x");
                dir.set(a.getExternalFilesDir(null));
            });
            File json = new File(dir.get(), ReportActivity.JSON_FILE);
            long end = SystemClock.uptimeMillis() + 3000;
            String text = "";
            while (SystemClock.uptimeMillis() < end) {
                text = json.exists() ? new String(Files.readAllBytes(json.toPath()), StandardCharsets.UTF_8) : "";
                if (text.contains("\"passed\":1")) {
                    break;
                }
                SystemClock.sleep(100);
            }
            assertTrue(text, text.startsWith("{\"format\":1,"));
            assertTrue(text, text.contains("\"id\":\"PINCH_OUT\",\"category\":\"MULTI_FINGER\",\"fingers\":2,\"status\":\"PASSED\""));
        }
    }

    /** La autoprueba de la zona libre: todas menos «atrás», que es del sistema. */
    @Test
    public void selfTestPassesEverythingButBack() {
        selfTest(new Intent(app(), PlaygroundActivity.class).putExtra(MainActivity.EXTRA_SELF_TEST, true));
    }

    /** Si el extra del idioma obliga a volver a crear la pantalla, la autoprueba arranca igual. */
    @Test
    public void selfTestRunsAfterLanguageChange() {
        String other = "en".equals(Lang.chosen(app())) ? "es" : "en";
        selfTest(new Intent(app(), PlaygroundActivity.class)
                .putExtra(MainActivity.EXTRA_SELF_TEST, true)
                .putExtra(BaseActivity.EXTRA_LANGUAGE, other));
        assertEquals(other, Lang.chosen(app()));
    }

    private static void selfTest(Intent i) {
        try (ActivityScenario<PlaygroundActivity> s = ActivityScenario.launch(i)) {
            long end = SystemClock.uptimeMillis() + 30000;
            int passed = 0;
            while (SystemClock.uptimeMillis() < end) {
                AtomicReference<Integer> n = new AtomicReference<>();
                s.onActivity(a -> n.set(a.session().results().count(Results.Status.PASSED, null)));
                passed = n.get();
                if (passed == Gesture.values().length - 1) {
                    break;
                }
                SystemClock.sleep(250);
            }
            assertEquals(Gesture.values().length - 1, passed);
            assertEquals(Results.Status.PENDING, Inject.status(Gesture.BACK));
        }
    }
}
