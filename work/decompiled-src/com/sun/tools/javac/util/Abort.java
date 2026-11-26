/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.util;

public class Abort
extends Error {
    private static final long serialVersionUID = 0L;

    public Abort(Throwable throwable) {
        super(throwable);
    }

    public Abort() {
    }
}

