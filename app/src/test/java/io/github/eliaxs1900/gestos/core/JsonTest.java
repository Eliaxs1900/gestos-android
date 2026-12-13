// SPDX-License-Identifier: EUPL-1.2
// SPDX-FileCopyrightText: 2026 Elías Martín
package io.github.eliaxs1900.gestos.core;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class JsonTest {
    @Test
    public void nestedObjectsAndArrays() {
        String s = new Json().beginObject()
                .field("a", 1)
                .name("b").beginArray().value("x").value(true).value((String) null).endArray()
                .name("c").beginObject().field("d", 1.5).endObject()
                .field("e", false)
                .endObject().toString();
        assertEquals("{\"a\":1,\"b\":[\"x\",true,null],\"c\":{\"d\":1.5},\"e\":false}", s);
    }

    @Test
    public void escapesWhatJsonNeeds() {
        String s = new Json().value("comillas \" barra \\ salto\n tab\t control\u0001 ñ ✓").toString();
        assertEquals("\"comillas \\\" barra \\\\ salto\\n tab\\t control\\u0001 ñ ✓\"", s);
    }

    @Test
    public void numbersAreValidJson() {
        assertEquals("[2,0.5,0,-1.25,null,123456789012]", new Json().beginArray()
                .value(2.0).value(0.5).value(0.0001).value(-1.25).value(Double.NaN).value(123456789012L)
                .endArray().toString());
    }

    @Test
    public void emptyContainers() {
        assertEquals("{\"a\":[],\"b\":{}}", new Json().beginObject()
                .name("a").beginArray().endArray()
                .name("b").beginObject().endObject()
                .endObject().toString());
    }
}
