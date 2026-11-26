/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.xml.util;

import java.io.UnsupportedEncodingException;

public abstract class EncodingMap {
    private static final String[] aliases = new String[]{"UTF-8", "UTF8", "UTF-16", "Unicode", "UTF-16BE", "UnicodeBigUnmarked", "UTF-16LE", "UnicodeLittleUnmarked", "US-ASCII", "ASCII", "TIS-620", "TIS620"};

    public static String getJavaName(String enc) {
        try {
            "x".getBytes(enc);
        } catch (UnsupportedEncodingException e) {
            for (int i = 0; i < aliases.length; i += 2) {
                if (!enc.equalsIgnoreCase(aliases[i])) continue;
                try {
                    "x".getBytes(aliases[i + 1]);
                    return aliases[i + 1];
                } catch (UnsupportedEncodingException unsupportedEncodingException) {
                    // empty catch block
                }
            }
        }
        return enc;
    }

    public static void main(String[] args2) {
        System.err.println(EncodingMap.getJavaName(args2[0]));
    }
}

