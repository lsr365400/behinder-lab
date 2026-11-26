/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.util;

import org.xml.sax.Locator;

public final class Util {
    private Util() {
    }

    public static String getSystemProperty(String name) {
        try {
            return System.getProperty(name);
        } catch (SecurityException e) {
            return null;
        }
    }

    public static boolean equals(Locator lhs, Locator rhs) {
        return lhs.getLineNumber() == rhs.getLineNumber() && lhs.getColumnNumber() == rhs.getColumnNumber() && Util.equals(lhs.getSystemId(), rhs.getSystemId()) && Util.equals(lhs.getPublicId(), rhs.getPublicId());
    }

    private static boolean equals(String lhs, String rhs) {
        if (lhs == null && rhs == null) {
            return true;
        }
        if (lhs == null || rhs == null) {
            return false;
        }
        return lhs.equals(rhs);
    }

    public static String getSystemProperty(Class clazz, String name) {
        return Util.getSystemProperty(clazz.getName() + '.' + name);
    }
}

