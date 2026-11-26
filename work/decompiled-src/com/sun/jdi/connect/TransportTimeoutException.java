/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.connect;

import java.io.IOException;
import jdk.Exported;

@Exported
public class TransportTimeoutException
extends IOException {
    private static final long serialVersionUID = 4107035242623365074L;

    public TransportTimeoutException() {
    }

    public TransportTimeoutException(String string) {
        super(string);
    }
}

