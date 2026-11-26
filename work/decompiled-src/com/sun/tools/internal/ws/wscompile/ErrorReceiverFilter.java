/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wscompile;

import com.sun.tools.internal.ws.wscompile.ErrorReceiver;
import com.sun.tools.internal.xjc.api.ErrorListener;
import org.xml.sax.SAXParseException;

public class ErrorReceiverFilter
extends ErrorReceiver {
    private ErrorListener core;
    private boolean hadError = false;

    public ErrorReceiverFilter() {
    }

    public ErrorReceiverFilter(ErrorListener h) {
        this.setErrorReceiver(h);
    }

    public void setErrorReceiver(ErrorListener handler) {
        this.core = handler;
    }

    public final boolean hadError() {
        return this.hadError;
    }

    public void reset() {
        this.hadError = false;
    }

    @Override
    public void info(SAXParseException exception) {
        if (this.core != null) {
            this.core.info(exception);
        }
    }

    @Override
    public void debug(SAXParseException exception) {
    }

    @Override
    public void warning(SAXParseException exception) {
        if (this.core != null) {
            this.core.warning(exception);
        }
    }

    @Override
    public void error(SAXParseException exception) {
        this.hadError = true;
        if (this.core != null) {
            this.core.error(exception);
        }
    }

    @Override
    public void fatalError(SAXParseException exception) {
        this.hadError = true;
        if (this.core != null) {
            this.core.fatalError(exception);
        }
    }
}

