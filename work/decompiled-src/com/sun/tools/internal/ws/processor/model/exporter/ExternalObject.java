/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.processor.model.exporter;

import org.xml.sax.ContentHandler;

public interface ExternalObject {
    public String getType();

    public void saveTo(ContentHandler var1);
}

