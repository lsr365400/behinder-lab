/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.api.impl.s2j;

import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

final class DowngradingErrorHandler
implements ErrorHandler {
    private final ErrorHandler core;

    public DowngradingErrorHandler(ErrorHandler core) {
        this.core = core;
    }

    @Override
    public void warning(SAXParseException exception) throws SAXException {
        this.core.warning(exception);
    }

    @Override
    public void error(SAXParseException exception) throws SAXException {
        this.core.warning(exception);
    }

    @Override
    public void fatalError(SAXParseException exception) throws SAXException {
        this.core.warning(exception);
    }
}

