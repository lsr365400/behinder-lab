/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import jdk.Exported;

@Exported
public class ClassNotPreparedException
extends RuntimeException {
    private static final long serialVersionUID = -6120698967144079642L;

    public ClassNotPreparedException() {
    }

    public ClassNotPreparedException(String string) {
        super(string);
    }
}

