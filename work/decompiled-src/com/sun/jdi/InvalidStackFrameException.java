/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import jdk.Exported;

@Exported
public class InvalidStackFrameException
extends RuntimeException {
    private static final long serialVersionUID = -1919378296505827922L;

    public InvalidStackFrameException() {
    }

    public InvalidStackFrameException(String string) {
        super(string);
    }
}

