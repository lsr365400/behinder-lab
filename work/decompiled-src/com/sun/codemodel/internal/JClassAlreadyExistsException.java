/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JDefinedClass;

public class JClassAlreadyExistsException
extends Exception {
    private static final long serialVersionUID = 1L;
    private final JDefinedClass existing;

    public JClassAlreadyExistsException(JDefinedClass _existing) {
        this.existing = _existing;
    }

    public JDefinedClass getExistingClass() {
        return this.existing;
    }
}

