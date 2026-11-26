/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.connect.spi.TransportService;

class SharedMemoryTransportServiceCapabilities
extends TransportService.Capabilities {
    SharedMemoryTransportServiceCapabilities() {
    }

    @Override
    public boolean supportsMultipleConnections() {
        return false;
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
        return false;
    }
}

