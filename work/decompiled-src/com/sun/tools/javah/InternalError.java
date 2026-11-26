/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javah;

public class InternalError
extends Error {
    private static final long serialVersionUID = 8411861562497165022L;

    InternalError(String string, Throwable throwable) {
        super("Internal error: " + string);
        this.initCause(throwable);
    }
}

