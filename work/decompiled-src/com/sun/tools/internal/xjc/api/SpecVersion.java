/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.api;

public enum SpecVersion {
    V2_0,
    V2_1,
    V2_2;

    public static final SpecVersion LATEST;

    public boolean isLaterThan(SpecVersion t2) {
        return this.ordinal() >= t2.ordinal();
    }

    public static SpecVersion parse(String token) {
        if (token.equals("2.0")) {
            return V2_0;
        }
        if (token.equals("2.1")) {
            return V2_1;
        }
        if (token.equals("2.2")) {
            return V2_2;
        }
        return null;
    }

    static {
        LATEST = V2_2;
    }
}

