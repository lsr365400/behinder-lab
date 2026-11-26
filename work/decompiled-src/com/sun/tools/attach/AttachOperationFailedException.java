/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.attach;

import java.io.IOException;
import jdk.Exported;

@Exported
public class AttachOperationFailedException
extends IOException {
    private static final long serialVersionUID = 2140308168167478043L;

    public AttachOperationFailedException(String string) {
        super(string);
    }
}

