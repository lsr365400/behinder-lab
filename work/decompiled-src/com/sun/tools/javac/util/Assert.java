/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.util;

public class Assert {
    public static void check(boolean bl) {
        if (!bl) {
            Assert.error();
        }
    }

    public static void checkNull(Object object) {
        if (object != null) {
            Assert.error();
        }
    }

    public static <T> T checkNonNull(T t2) {
        if (t2 == null) {
            Assert.error();
        }
        return t2;
    }

    public static void check(boolean bl, int n) {
        if (!bl) {
            Assert.error(String.valueOf(n));
        }
    }

    public static void check(boolean bl, long l) {
        if (!bl) {
            Assert.error(String.valueOf(l));
        }
    }

    public static void check(boolean bl, Object object) {
        if (!bl) {
            Assert.error(String.valueOf(object));
        }
    }

    public static void check(boolean bl, String string) {
        if (!bl) {
            Assert.error(string);
        }
    }

    public static void checkNull(Object object, Object object2) {
        if (object != null) {
            Assert.error(String.valueOf(object2));
        }
    }

    public static void checkNull(Object object, String string) {
        if (object != null) {
            Assert.error(string);
        }
    }

    public static <T> T checkNonNull(T t2, String string) {
        if (t2 == null) {
            Assert.error(string);
        }
        return t2;
    }

    public static void error() {
        throw new AssertionError();
    }

    public static void error(String string) {
        throw new AssertionError((Object)string);
    }

    private Assert() {
    }
}

