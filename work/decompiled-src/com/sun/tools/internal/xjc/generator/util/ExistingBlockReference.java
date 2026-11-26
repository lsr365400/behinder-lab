/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.util;

import com.sun.codemodel.internal.JBlock;
import com.sun.tools.internal.xjc.generator.util.BlockReference;

public class ExistingBlockReference
implements BlockReference {
    private final JBlock block;

    public ExistingBlockReference(JBlock _block) {
        this.block = _block;
    }

    @Override
    public JBlock get(boolean create) {
        return this.block;
    }
}

