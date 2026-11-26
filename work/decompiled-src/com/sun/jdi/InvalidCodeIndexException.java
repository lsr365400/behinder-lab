/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import jdk.Exported;

@Exported
@Deprecated
public class InvalidCodeIndexException
extends RuntimeException {
    private static final long serialVersionUID = 7416010225133747805L;

    public InvalidCodeIndexException() {
    }

    public InvalidCodeIndexException(String string) {
        super(string);
    }
}

