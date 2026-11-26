/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import jdk.Exported;

@Exported
public class VMOutOfMemoryException
extends RuntimeException {
    private static final long serialVersionUID = 71504228548910686L;

    public VMOutOfMemoryException() {
    }

    public VMOutOfMemoryException(String string) {
        super(string);
    }
}

