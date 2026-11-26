/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import jdk.Exported;

@Exported
@Deprecated
public class InvalidLineNumberException
extends RuntimeException {
    private static final long serialVersionUID = 4048709912372692875L;

    public InvalidLineNumberException() {
    }

    public InvalidLineNumberException(String string) {
        super(string);
    }
}

