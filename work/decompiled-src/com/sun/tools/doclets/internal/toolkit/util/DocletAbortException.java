/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.util;

public class DocletAbortException
extends RuntimeException {
    private static final long serialVersionUID = -9131058909576418984L;

    public DocletAbortException(String string) {
        super(string);
    }

    public DocletAbortException(Throwable throwable) {
        super(throwable);
    }
}

