/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import jdk.Exported;

@Exported
public class ClassNotLoadedException
extends Exception {
    private static final long serialVersionUID = -6242978768444298722L;
    private String className;

    public ClassNotLoadedException(String string) {
        this.className = string;
    }

    public ClassNotLoadedException(String string, String string2) {
        super(string2);
        this.className = string;
    }

    public String className() {
        return this.className;
    }
}

