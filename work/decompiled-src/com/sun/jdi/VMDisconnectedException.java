/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import jdk.Exported;

@Exported
public class VMDisconnectedException
extends RuntimeException {
    private static final long serialVersionUID = 2892975269768351637L;

    public VMDisconnectedException() {
    }

    public VMDisconnectedException(String string) {
        super(string);
    }
}

