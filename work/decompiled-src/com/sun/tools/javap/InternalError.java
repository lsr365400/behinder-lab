/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javap;

public class InternalError
extends Error {
    private static final long serialVersionUID = 8114054446416187030L;
    public final Object[] args;

    InternalError(Throwable throwable, Object ... objectArray) {
        super("Internal error", throwable);
        this.args = objectArray;
    }

    InternalError(Object ... objectArray) {
        super("Internal error");
        this.args = objectArray;
    }
}

