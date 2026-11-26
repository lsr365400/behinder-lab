/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.ast.builder;

public class BuildException
extends RuntimeException {
    private final Throwable cause;

    public BuildException(Throwable cause) {
        if (cause == null) {
            throw new NullPointerException("null cause");
        }
        this.cause = cause;
    }

    @Override
    public Throwable getCause() {
        return this.cause;
    }
}

