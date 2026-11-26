/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import jdk.Exported;

@Exported
public class InternalException
extends RuntimeException {
    private static final long serialVersionUID = -9171606393104480607L;
    private int errorCode;

    public InternalException() {
        this.errorCode = 0;
    }

    public InternalException(String string) {
        super(string);
        this.errorCode = 0;
    }

    public InternalException(int n) {
        this.errorCode = n;
    }

    public InternalException(String string, int n) {
        super(string);
        this.errorCode = n;
    }

    public int errorCode() {
        return this.errorCode;
    }
}

