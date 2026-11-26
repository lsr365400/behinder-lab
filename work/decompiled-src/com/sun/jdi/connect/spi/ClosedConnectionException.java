/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.connect.spi;

import java.io.IOException;
import jdk.Exported;

@Exported
public class ClosedConnectionException
extends IOException {
    private static final long serialVersionUID = 3877032124297204774L;

    public ClosedConnectionException() {
    }

    public ClosedConnectionException(String string) {
        super(string);
    }
}

