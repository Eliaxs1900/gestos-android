// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * El informe en JSON, para guardarlo, compartirlo o comparar dos dispositivos (por ejemplo, el
 * emulador original y el modificado). Las claves y los identificadores van en inglés y no
 * cambian; «format» sube si cambia el formato. Sin Android, para probarlo en la JVM.
 */
public final class Report {
    /** Versión del formato del informe. */
    public static final int FORMAT = 1;

    private static final Pattern TRAILING_NUMBER = Pattern.compile("(.*?)(\\d{1,9})");

    /**
     * Junta los nombres que solo cambian en el número del final, para que el texto no tenga una
     * línea por cada uno: «touch_1, touch_2, touch_3, touch_5, pen» da «touch_1–3, touch_5, pen».
     * El emulador, por ejemplo, tiene once pantallas táctiles virtuales con el mismo nombre.
     */
    public static String compactNames(List<String> names) {
        Map<String, TreeSet<Long>> numbered = new LinkedHashMap<>();
        for (String n : names) {
            Matcher m = TRAILING_NUMBER.matcher(n);
            if (m.matches()) {
                numbered.computeIfAbsent(m.group(1), k -> new TreeSet<>()).add(Long.parseLong(m.group(2)));
            } else {
                numbered.computeIfAbsent(n, k -> new TreeSet<>());
            }
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, TreeSet<Long>> e : numbered.entrySet()) {
            String prefix = e.getKey();
            if (e.getValue().isEmpty()) {
                append(sb, prefix);
                continue;
            }
            long first = -1;
            long last = -1;
            for (long n : e.getValue()) {
                if (first >= 0 && n == last + 1) {
                    last = n;
                    continue;
                }
                if (first >= 0) {
                    append(sb, range(prefix, first, last));
                }
                first = n;
                last = n;
            }
            append(sb, range(prefix, first, last));
        }
        return sb.toString();
    }

    private static String range(String prefix, long first, long last) {
        return first == last ? prefix + first : prefix + first + "–" + last;
    }

    private static void append(StringBuilder sb, String s) {
        if (sb.length() > 0) {
            sb.append(", ");
        }
        sb.append(s);
    }

    /** Lo que se sabe del dispositivo; lo rellena la app. */
    public static final class Device {
        public String appVersion = "";
        public String manufacturer = "";
        public String model = "";
        public String androidRelease = "";
        public int sdk;
        public String variant;
        public String locale = "";
        public int widthPx;
        public int heightPx;
        public int densityDpi;
        public int refreshHz;
        public boolean touchscreen;
        public boolean multitouch;
        public boolean multitouchDistinct;
        public boolean multitouchJazzhand;
        public boolean fakeTouch;
        /** Nombre de cada dispositivo de entrada táctil que ve Android. */
        public final List<String> touchDevices = new ArrayList<>();
        public int maxFingers;
        public int samplesPerSecond;
    }

    private Report() {
    }

    /** El informe completo. «date» es la fecha y hora en ISO 8601, tal cual. */
    public static String json(Device d, Results r, String date) {
        Json j = new Json().beginObject()
                .field("format", FORMAT)
                .field("app", "Gestos")
                .field("version", d.appVersion)
                .field("date", date);
        j.name("device").beginObject()
                .field("manufacturer", d.manufacturer)
                .field("model", d.model)
                .field("android", d.androidRelease)
                .field("sdk", d.sdk)
                .name("variant").value(d.variant)
                .field("locale", d.locale)
                .endObject();
        j.name("screen").beginObject()
                .field("widthPx", d.widthPx)
                .field("heightPx", d.heightPx)
                .field("densityDpi", d.densityDpi)
                .field("refreshHz", d.refreshHz)
                .endObject();
        j.name("touch").beginObject()
                .field("touchscreen", d.touchscreen)
                .field("multitouch", d.multitouch)
                .field("multitouchDistinct", d.multitouchDistinct)
                .field("multitouchJazzhand", d.multitouchJazzhand)
                .field("fakeTouch", d.fakeTouch)
                .field("maxFingersSeen", d.maxFingers)
                .field("samplesPerSecond", d.samplesPerSecond);
        j.name("devices").beginArray();
        for (String name : d.touchDevices) {
            j.value(name);
        }
        j.endArray().endObject();
        j.name("summary").beginObject()
                .field("total", Gesture.values().length)
                .field("passed", r.count(Results.Status.PASSED, null))
                .field("failed", r.count(Results.Status.FAILED, null))
                .field("skipped", r.count(Results.Status.SKIPPED, null))
                .field("pending", r.count(Results.Status.PENDING, null))
                .field("multiFingerPassed", r.count(Results.Status.PASSED, Gesture.Category.MULTI_FINGER))
                .endObject();
        j.name("tests").beginArray();
        for (Gesture g : Gesture.values()) {
            Results.Entry e = r.get(g);
            j.beginObject()
                    .field("id", g.name())
                    .field("category", g.category.name())
                    .field("fingers", g.fingers)
                    .field("status", e.status().name())
                    .field("count", e.count())
                    .field("time", e.time())
                    .field("detail", e.detail())
                    .endObject();
        }
        return j.endArray().endObject().toString();
    }
}
