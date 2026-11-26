/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import jdk.Exported;

@Exported
public class VMCannotBeModifiedException
extends UnsupportedOperationException {
    private static final long serialVersionUID = -4063879815130164009L;

    public VMCannotBeModifiedException() {
    }

    public VMCannotBeModifiedException(String string) {
        super(string);
    }
}

