/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.processor.model;

import com.sun.istack.internal.localization.Localizable;
import com.sun.tools.internal.ws.processor.ProcessorException;

public class ModelException
extends ProcessorException {
    public ModelException(String key, Object ... args2) {
        super(key, args2);
    }

    public ModelException(Throwable throwable) {
        super(throwable);
    }

    public ModelException(Localizable arg) {
        super("model.nestedModelError", arg);
    }

    @Override
    public String getDefaultResourceBundleName() {
        return "com.sun.tools.internal.ws.resources.model";
    }
}

