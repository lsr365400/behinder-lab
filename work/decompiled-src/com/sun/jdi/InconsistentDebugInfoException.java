/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import jdk.Exported;

@Exported
public class InconsistentDebugInfoException
extends RuntimeException {
    private static final long serialVersionUID = 7964236415376861808L;

    public InconsistentDebugInfoException() {
    }

    public InconsistentDebugInfoException(String string) {
        super(string);
    }
}

