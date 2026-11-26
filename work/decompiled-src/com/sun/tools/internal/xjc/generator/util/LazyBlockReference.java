/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.util;

import com.sun.codemodel.internal.JBlock;
import com.sun.tools.internal.xjc.generator.util.BlockReference;

public abstract class LazyBlockReference
implements BlockReference {
    private JBlock block = null;

    protected abstract JBlock create();

    @Override
    public JBlock get(boolean create) {
        if (!create) {
            return this.block;
        }
        if (this.block == null) {
            this.block = this.create();
        }
        return this.block;
    }
}

