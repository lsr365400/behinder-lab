/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.processor;

import com.sun.xml.internal.ws.util.exception.JAXWSExceptionBase;

public class ProcessorException
extends JAXWSExceptionBase {
    public ProcessorException(String key, Object ... args2) {
        super(key, args2);
    }

    public ProcessorException(String msg) {
        super(msg);
    }

    public ProcessorException(Throwable throwable) {
        super(throwable);
    }

    @Override
    public String getDefaultResourceBundleName() {
        return "com.sun.tools.internal.ws.resources.processor";
    }
}

