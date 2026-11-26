/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

public class JavaField {
    private String name;
    private String signature;

    public JavaField(String string, String string2) {
        this.name = string;
        this.signature = string2;
    }

    public boolean hasId() {
        char c = this.signature.charAt(0);
        return c == '[' || c == 'L';
    }

    public String getName() {
        return this.name;
    }

    public String getSignature() {
        return this.signature;
    }
}

