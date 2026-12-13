// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ReportTest {
    private static Report.Device device() {
        Report.Device d = new Report.Device();
        d.appVersion = "2.0.0";
        d.manufacturer = "Google";
        d.model = "sdk_gphone64_arm64";
        d.androidRelease = "17";
        d.sdk = 37;
        d.variant = "modificado";
        d.multitouchJazzhand = true;
        d.touchDevices.add("virtio_input_multi_touch_1");
        d.maxFingers = 5;
        return d;
    }

    @Test
    public void numberedNamesAreGrouped() {
        List<String> emulator = new ArrayList<>();
        for (int i = 1; i <= 11; i++) {
            emulator.add("virtio_input_multi_touch_" + i);
        }
        assertEquals("virtio_input_multi_touch_1–11", Report.compactNames(emulator));
        assertEquals("touch_1–3, touch_5, pen, ts2",
                Report.compactNames(Arrays.asList("touch_2", "touch_1", "pen", "touch_3", "touch_5", "ts2")));
        assertEquals("", Report.compactNames(new ArrayList<>()));
    }

    @Test
    public void containsEveryTestAndTheSummary() {
        Results r = new Results();
        r.hit(Gesture.PINCH_OUT, "Pinch out ×1.52", 1000);
        r.mark(Gesture.BACK, Results.Status.FAILED, 2000);
        String json = Report.json(device(), r, "2026-12-11T20:00:00+01:00");
        for (Gesture g : Gesture.values()) {
            assertTrue(g.name(), json.contains("\"id\":\"" + g.name() + "\""));
        }
        assertTrue(json.contains("\"summary\":{\"total\":" + Gesture.values().length + ",\"passed\":1,\"failed\":1,\"skipped\":0"));
        assertTrue(json.contains("\"multiFingerPassed\":1"));
        assertTrue(json.contains("\"detail\":\"Pinch out ×1.52\""));
        assertTrue(json.contains("\"variant\":\"modificado\""));
        assertTrue(json.contains("\"devices\":[\"virtio_input_multi_touch_1\"]"));
        assertTrue(json.startsWith("{\"format\":1,"));
    }

    @Test
    public void bracketsAreBalanced() {
        Report.Device d = device();
        d.variant = null;
        d.model = "con \"comillas\" y {llaves}";
        String json = Report.json(d, new Results(), "x");
        assertTrue(json.contains("\"variant\":null"));
        int depth = 0;
        boolean inString = false;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (inString) {
                if (c == '\\') {
                    i++;
                } else if (c == '"') {
                    inString = false;
                }
            } else if (c == '"') {
                inString = true;
            } else if (c == '{' || c == '[') {
                depth++;
            } else if (c == '}' || c == ']') {
                depth--;
                assertTrue(depth >= 0);
            }
        }
        assertEquals(0, depth);
    }
}
