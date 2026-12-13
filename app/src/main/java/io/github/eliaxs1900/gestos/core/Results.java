// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos.core;

import java.util.EnumMap;
import java.util.Map;

/**
 * Resultado de cada prueba. Una prueba se supera sola al reconocer su gesto; quien prueba también
 * puede marcarla como «no funciona» u «omitida», o volver a dejarla pendiente. Se guarda como
 * texto (una línea por prueba) para que sobreviva a cerrar la app.
 */
public final class Results {
    public enum Status {
        PENDING, PASSED, FAILED, SKIPPED
    }

    /** El resultado de una prueba. */
    public static final class Entry {
        Status status = Status.PENDING;
        int count;
        long time;
        String detail = "";

        public Status status() {
            return status;
        }

        /** Veces que se ha reconocido el gesto. */
        public int count() {
            return count;
        }

        /** Cuándo cambió por última vez (milisegundos desde 1970), o 0 si nunca. */
        public long time() {
            return time;
        }

        /** Lo que se midió la última vez que se reconoció (p. ej., «×1.52»), o vacío. */
        public String detail() {
            return detail;
        }
    }

    private final EnumMap<Gesture, Entry> entries = new EnumMap<>(Gesture.class);

    public Results() {
        for (Gesture g : Gesture.values()) {
            entries.put(g, new Entry());
        }
    }

    public Entry get(Gesture g) {
        return entries.get(g);
    }

    /** El gesto se ha reconocido: la prueba queda superada aunque antes se marcara de otro modo. */
    public void hit(Gesture g, String detail, long time) {
        Entry e = entries.get(g);
        e.count++;
        e.time = time;
        e.detail = detail == null ? "" : detail;
        e.status = Status.PASSED;
    }

    /** Marca a mano: «no funciona», «omitida» o «pendiente» (deshacer). Superada solo con el gesto. */
    public void mark(Gesture g, Status status, long time) {
        if (status == Status.PASSED) {
            throw new IllegalArgumentException("una prueba solo se supera haciendo el gesto");
        }
        Entry e = entries.get(g);
        e.status = status;
        e.time = time;
        if (status == Status.PENDING) {
            e.count = 0;
            e.detail = "";
        }
    }

    public void reset() {
        for (Entry e : entries.values()) {
            e.status = Status.PENDING;
            e.count = 0;
            e.time = 0;
            e.detail = "";
        }
    }

    /** Cuántas pruebas hay en ese estado; de una categoría, o de todas si category es null. */
    public int count(Status status, Gesture.Category category) {
        int n = 0;
        for (Map.Entry<Gesture, Entry> me : entries.entrySet()) {
            if ((category == null || me.getKey().category == category) && me.getValue().status == status) {
                n++;
            }
        }
        return n;
    }

    /** La siguiente prueba pendiente tras «after» (o desde el principio si es null), o null si no queda ninguna. */
    public Gesture nextPending(Gesture after) {
        Gesture[] all = Gesture.values();
        int start = after == null ? 0 : after.ordinal() + 1;
        for (int k = 0; k < all.length; k++) {
            Gesture g = all[(start + k) % all.length];
            if (entries.get(g).status == Status.PENDING) {
                return g;
            }
        }
        return null;
    }

    /** Una línea por prueba con algo guardado: «ID|ESTADO|veces|hora|detalle». */
    public String save() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Gesture, Entry> me : entries.entrySet()) {
            Entry e = me.getValue();
            if (e.status == Status.PENDING && e.count == 0) {
                continue;
            }
            sb.append(me.getKey().name()).append('|').append(e.status.name()).append('|').append(e.count)
                    .append('|').append(e.time).append('|').append(escape(e.detail)).append('\n');
        }
        return sb.toString();
    }

    /** Lee lo guardado con save(). Las líneas que no se entienden (p. ej., de otra versión) se saltan. */
    public static Results load(String text) {
        Results r = new Results();
        if (text == null) {
            return r;
        }
        for (String line : text.split("\n")) {
            String[] f = line.split("\\|", 5);
            if (f.length != 5) {
                continue;
            }
            // Primero se leen todos los campos y luego se guardan: una línea a medias no deja
            // una prueba a medias.
            Gesture g;
            Status status;
            int count;
            long time;
            try {
                g = Gesture.valueOf(f[0]);
                status = Status.valueOf(f[1]);
                count = Integer.parseInt(f[2]);
                time = Long.parseLong(f[3]);
            } catch (IllegalArgumentException ignored) {
                // Una prueba o un estado que ya no existen, o un número roto: se deja pendiente.
                continue;
            }
            Entry e = r.entries.get(g);
            e.status = status;
            e.count = count;
            e.time = time;
            e.detail = unescape(f[4]);
        }
        return r;
    }

    static String escape(String s) {
        return s.replace("\\", "\\\\").replace("|", "\\p").replace("\n", "\\n");
    }

    static String unescape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                sb.append(n == 'p' ? '|' : n == 'n' ? '\n' : n);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
