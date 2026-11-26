/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.connect.spi;

import com.sun.jdi.connect.spi.Connection;
import java.io.IOException;
import jdk.Exported;

@Exported
public abstract class TransportService {
    public abstract String name();

    public abstract String description();

    public abstract Capabilities capabilities();

    public abstract Connection attach(String var1, long var2, long var4) throws IOException;

    public abstract ListenKey startListening(String var1) throws IOException;

    public abstract ListenKey startListening() throws IOException;

    public abstract void stopListening(ListenKey var1) throws IOException;

    public abstract Connection accept(ListenKey var1, long var2, long var4) throws IOException;

    @Exported
    public static abstract class Capabilities {
        public abstract boolean supportsMultipleConnections();

        public abstract boolean supportsAttachTimeout();

        public abstract boolean supportsAcceptTimeout();

        public abstract boolean supportsHandshakeTimeout();
    }

    @Exported
    public static abstract class ListenKey {
        public abstract String address();
    }
}

