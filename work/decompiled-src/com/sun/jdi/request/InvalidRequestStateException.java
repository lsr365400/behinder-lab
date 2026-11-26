/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.request;

import jdk.Exported;

@Exported
public class InvalidRequestStateException
extends RuntimeException {
    private static final long serialVersionUID = -3774632428543322148L;

    public InvalidRequestStateException() {
    }

    public InvalidRequestStateException(String string) {
        super(string);
    }
}

