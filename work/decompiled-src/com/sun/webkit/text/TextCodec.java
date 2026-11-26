/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.webkit.text;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Map;
import java.util.SortedMap;

final class TextCodec {
    private final Charset charset;
    private static final Map<String, String> RE_MAP = Map.of((Object)"ISO-10646-UCS-2", (Object)"UTF-16");

    private TextCodec(String string) {
        this.charset = Charset.forName(string);
    }

    private byte[] encode(char[] cArray) {
        ByteBuffer byteBuffer = this.charset.encode(CharBuffer.wrap(cArray));
        byte[] byArray = new byte[byteBuffer.remaining()];
        byteBuffer.get(byArray);
        return byArray;
    }

    private String decode(byte[] byArray) {
        CharBuffer charBuffer = this.charset.decode(ByteBuffer.wrap(byArray));
        char[] cArray = new char[charBuffer.remaining()];
        charBuffer.get(cArray);
        return new String(cArray);
    }

    private static String[] getEncodings() {
        ArrayList<String> arrayList = new ArrayList<String>();
        SortedMap<String, Charset> sortedMap = Charset.availableCharsets();
        for (Map.Entry entry : sortedMap.entrySet()) {
            String string = (String)entry.getKey();
            arrayList.add(string);
            arrayList.add(string);
            Charset charset = (Charset)entry.getValue();
            for (String string2 : charset.aliases()) {
                if (string2.equals("8859_1")) continue;
                arrayList.add(string2);
                String string3 = RE_MAP.get(string2);
                arrayList.add(string3 == null ? string : string3);
            }
        }
        return arrayList.toArray(new String[0]);
    }
}

