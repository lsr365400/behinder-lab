/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import jdk.Exported;

@Exported
public class AbsentInformationException
extends Exception {
    private static final long serialVersionUID = 4988939309582416373L;

    public AbsentInformationException() {
    }

    public AbsentInformationException(String string) {
        super(string);
    }
}

