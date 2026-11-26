/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import jdk.Exported;

@Exported
public class InvalidTypeException
extends Exception {
    private static final long serialVersionUID = 2256667231949650806L;

    public InvalidTypeException() {
    }

    public InvalidTypeException(String string) {
        super(string);
    }
}

