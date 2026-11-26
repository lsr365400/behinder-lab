/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import jdk.Exported;

@Exported
public class ObjectCollectedException
extends RuntimeException {
    private static final long serialVersionUID = -1928428056197269588L;

    public ObjectCollectedException() {
    }

    public ObjectCollectedException(String string) {
        super(string);
    }
}

