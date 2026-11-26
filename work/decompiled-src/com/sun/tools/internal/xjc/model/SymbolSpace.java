/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.codemodel.internal.JCodeModel;
import com.sun.codemodel.internal.JType;

public class SymbolSpace {
    private JType type;
    private final JCodeModel codeModel;

    public SymbolSpace(JCodeModel _codeModel) {
        this.codeModel = _codeModel;
    }

    public JType getType() {
        if (this.type == null) {
            return this.codeModel.ref(Object.class);
        }
        return this.type;
    }

    public void setType(JType _type) {
        if (this.type == null) {
            this.type = _type;
        }
    }

    public String toString() {
        if (this.type == null) {
            return "undetermined";
        }
        return this.type.name();
    }
}

