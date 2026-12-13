// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assume.assumeTrue;

import android.content.Intent;
import android.os.Build;
import android.view.View;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import io.github.eliaxs1900.gestos.core.Gesture;
import io.github.eliaxs1900.gestos.core.Results;
import io.github.eliaxs1900.gestos.core.Script;
import io.github.eliaxs1900.gestos.core.Scripts;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Cada prueba de la lista, hecha con dedos simulados inyectados en el sistema: abre su pantalla,
 * hace el gesto donde toca (la foto, las fichas o el borde) y comprueba que la prueba queda
 * superada. Los guiones son los mismos de la autoprueba y de la demostración (core.Scripts).
 *
 * En un emulador o un dispositivo con multitáctil deben pasar todas. Con un solo dedo (el emulador
 * original con el ratón no cuenta: aquí los dedos se inyectan en el sistema) también pasan, porque
 * no dependen de la pantalla táctil: esto comprueba la app, no la pantalla.
 */
@RunWith(Parameterized.class)
public class InjectedGesturesTest {
    @Parameterized.Parameters(name = "{0}")
    public static List<Object[]> gestures() {
        List<Object[]> all = new ArrayList<>();
        for (Gesture g : Gesture.values()) {
            all.add(new Object[] {g});
        }
        return all;
    }

    private final Gesture gesture;

    public InjectedGesturesTest(Gesture gesture) {
        this.gesture = gesture;
    }

    @Test
    public void passesWithInjectedFingers() {
        if (gesture == Gesture.BACK) {
            // El gesto de atrás solo le llega a la app en Android 13 o posterior.
            assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU);
        }
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), TestActivity.class)
                .putExtra(TestActivity.EXTRA_TEST, gesture.name())
                .putExtra(BaseActivity.EXTRA_RESET, true)
                .putExtra(BaseActivity.EXTRA_LANGUAGE, "es");
        try (ActivityScenario<TestActivity> scenario = ActivityScenario.launch(intent)) {
            AtomicReference<Script> script = new AtomicReference<>();
            AtomicReference<TestActivity> activity = new AtomicReference<>();
            scenario.onActivity(activity::set);
            Inject.awaitWindow(activity.get());
            float[] offset = new float[2];
            scenario.onActivity(a -> {
                View target;
                Scripts.ChipLayout chips = null;
                if (gesture.target == Script.Target.CHIPS) {
                    ChipsView v = a.findViewById(R.id.chips);
                    chips = v;
                    target = v;
                } else if (gesture.target == Script.Target.EDGE) {
                    // El borde es el de la pantalla, no el de la vista.
                    target = a.getWindow().getDecorView();
                } else {
                    target = a.findViewById(R.id.area);
                }
                int[] at = new int[2];
                target.getLocationOnScreen(at);
                offset[0] = at[0];
                offset[1] = at[1];
                script.set(Scripts.forGesture(gesture, target.getWidth(), target.getHeight(), chips));
            });
            Inject.play(script.get(), offset[0], offset[1]);
            assertEquals(gesture.name(), Results.Status.PASSED, Inject.awaitPassed(gesture));
        }
    }
}
