// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos.core;

import java.util.Locale;

/**
 * Escritor de JSON mínimo para el informe. org.json es de Android y en las pruebas de la JVM no
 * funciona, y la app no usa librerías; así que el informe se escribe a mano, con las comillas y
 * los caracteres de control bien escapados.
 */
public final class Json {
    private final StringBuilder out = new StringBuilder();
    /** Si el próximo valor necesita una coma delante (por cada nivel abierto). */
    private final boolean[] comma = new boolean[32];
    private int depth;

    public Json beginObject() {
        separator();
        out.append('{');
        push();
        return this;
    }

    public Json endObject() {
        depth--;
        out.append('}');
        return this;
    }

    public Json beginArray() {
        separator();
        out.append('[');
        push();
        return this;
    }

    public Json endArray() {
        depth--;
        out.append(']');
        return this;
    }

    /** El nombre de un campo; después va su valor. */
    public Json name(String name) {
        separator();
        quote(name);
        out.append(':');
        comma[depth] = false;
        return this;
    }

    public Json value(String s) {
        separator();
        if (s == null) {
            out.append("null");
        } else {
            quote(s);
        }
        return this;
    }

    public Json value(long n) {
        separator();
        out.append(n);
        return this;
    }

    public Json value(double d) {
        separator();
        if (Double.isNaN(d) || Double.isInfinite(d)) {
            out.append("null");
        } else if (d == Math.rint(d) && Math.abs(d) < 1e15) {
            out.append((long) d);
        } else {
            // Tres decimales sin ceros al final: 1.5, no 1.500 (y 0.0001 queda en 0, no en «0.»).
            String s = String.format(Locale.ROOT, "%.3f", d).replaceAll("0+$", "");
            out.append(s.endsWith(".") ? s.substring(0, s.length() - 1) : s);
        }
        return this;
    }

    public Json value(boolean b) {
        separator();
        out.append(b);
        return this;
    }

    public Json field(String name, String value) {
        return name(name).value(value);
    }

    public Json field(String name, long value) {
        return name(name).value(value);
    }

    public Json field(String name, double value) {
        return name(name).value(value);
    }

    public Json field(String name, boolean value) {
        return name(name).value(value);
    }

    @Override
    public String toString() {
        return out.toString();
    }

    private void push() {
        depth++;
        if (depth >= comma.length) {
            throw new IllegalStateException("JSON demasiado anidado");
        }
        comma[depth] = false;
    }

    private void separator() {
        if (depth > 0 && comma[depth]) {
            out.append(',');
        }
        if (depth > 0) {
            comma[depth] = true;
        }
    }

    private void quote(String s) {
        out.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':
                    out.append("\\\"");
                    break;
                case '\\':
                    out.append("\\\\");
                    break;
                case '\n':
                    out.append("\\n");
                    break;
                case '\r':
                    out.append("\\r");
                    break;
                case '\t':
                    out.append("\\t");
                    break;
                default:
                    if (c < 0x20 || c == ' ' || c == ' ') {
                        out.append(String.format(Locale.ROOT, "\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
            }
        }
        out.append('"');
    }
}
