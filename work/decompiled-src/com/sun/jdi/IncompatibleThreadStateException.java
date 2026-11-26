/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import jdk.Exported;

@Exported
public class IncompatibleThreadStateException
extends Exception {
    private static final long serialVersionUID = 6199174323414551389L;

    public IncompatibleThreadStateException() {
    }

    public IncompatibleThreadStateException(String string) {
        super(string);
    }
}

