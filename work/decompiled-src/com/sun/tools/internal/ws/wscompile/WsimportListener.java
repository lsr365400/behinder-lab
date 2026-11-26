/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wscompile;

import com.sun.tools.internal.xjc.api.ErrorListener;
import org.xml.sax.SAXParseException;

public class WsimportListener
implements ErrorListener {
    public void generatedFile(String fileName) {
    }

    public void message(String msg) {
    }

    @Override
    public void error(SAXParseException exception) {
    }

    @Override
    public void fatalError(SAXParseException exception) {
    }

    @Override
    public void warning(SAXParseException exception) {
    }

    @Override
    public void info(SAXParseException exception) {
    }

    public void debug(SAXParseException exception) {
    }

    public boolean isCanceled() {
        return false;
    }
}

