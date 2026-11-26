/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.util;

import com.sun.tools.internal.ws.spi.WSToolsObjectFactory;
import com.sun.tools.internal.ws.wscompile.WsgenTool;
import com.sun.tools.internal.ws.wscompile.WsimportTool;
import com.sun.xml.internal.ws.api.server.Container;
import java.io.OutputStream;

public class WSToolsObjectFactoryImpl
extends WSToolsObjectFactory {
    @Override
    public boolean wsimport(OutputStream logStream, Container container, String[] args2) {
        WsimportTool tool = new WsimportTool(logStream, container);
        return tool.run(args2);
    }

    @Override
    public boolean wsgen(OutputStream logStream, Container container, String[] args2) {
        WsgenTool tool = new WsgenTool(logStream, container);
        return tool.run(args2);
    }
}

