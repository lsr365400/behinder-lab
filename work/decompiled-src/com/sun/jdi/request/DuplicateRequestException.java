/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.request;

import jdk.Exported;

@Exported
public class DuplicateRequestException
extends RuntimeException {
    private static final long serialVersionUID = -3719784920313411060L;

    public DuplicateRequestException() {
    }

    public DuplicateRequestException(String string) {
        super(string);
    }
}

