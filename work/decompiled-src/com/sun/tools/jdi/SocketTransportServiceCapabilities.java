/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.connect.spi.TransportService;

class SocketTransportServiceCapabilities
extends TransportService.Capabilities {
    SocketTransportServiceCapabilities() {
    }

    @Override
    public boolean supportsMultipleConnections() {
        return true;
    }

    @Override
    public boolean supportsAttachTimeout() {
        return true;
    }

    @Override
    public boolean supportsAcceptTimeout() {
        return true;
    }

    @Override
    public boolean supportsHandshakeTimeout() {
        return true;
    }
}

