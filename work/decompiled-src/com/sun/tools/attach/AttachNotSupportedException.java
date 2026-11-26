/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.attach;

import jdk.Exported;

@Exported
public class AttachNotSupportedException
extends Exception {
    static final long serialVersionUID = 3391824968260177264L;

    public AttachNotSupportedException() {
    }

    public AttachNotSupportedException(String string) {
        super(string);
    }
}

