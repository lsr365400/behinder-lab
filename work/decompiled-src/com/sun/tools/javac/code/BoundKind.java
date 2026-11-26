/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.code;

public enum BoundKind {
    EXTENDS("? extends "),
    SUPER("? super "),
    UNBOUND("?");

    private final String name;

    private BoundKind(String string2) {
        this.name = string2;
    }

    public String toString() {
        return this.name;
    }
}

