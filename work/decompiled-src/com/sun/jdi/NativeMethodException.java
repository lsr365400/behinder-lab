/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import jdk.Exported;

@Exported
public class NativeMethodException
extends RuntimeException {
    private static final long serialVersionUID = 3924951669039469992L;

    public NativeMethodException() {
    }

    public NativeMethodException(String string) {
        super(string);
    }
}

