/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.util;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StringUtils {
    public static String toLowerCase(String string) {
        return string.toLowerCase(Locale.US);
    }

    public static String toUpperCase(String string) {
        return string.toUpperCase(Locale.US);
    }

    public static int indexOfIgnoreCase(String string, String string2) {
        return StringUtils.indexOfIgnoreCase(string, string2, 0);
    }

    public static int indexOfIgnoreCase(String string, String string2, int n) {
        Matcher matcher = Pattern.compile(Pattern.quote(string2), 2).matcher(string);
        return matcher.find(n) ? matcher.start() : -1;
    }
}

