/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.api;

import org.xml.sax.SAXParseException;

public interface ErrorListener
extends com.sun.xml.internal.bind.api.ErrorListener {
    @Override
    public void error(SAXParseException var1);

    @Override
    public void fatalError(SAXParseException var1);

    @Override
    public void warning(SAXParseException var1);

    @Override
    public void info(SAXParseException var1);
}

