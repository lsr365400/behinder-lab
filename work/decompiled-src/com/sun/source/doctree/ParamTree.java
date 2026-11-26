/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.doctree;

import com.sun.source.doctree.BlockTagTree;
import com.sun.source.doctree.DocTree;
import com.sun.source.doctree.IdentifierTree;
import java.util.List;
import jdk.Exported;

@Exported
public interface ParamTree
extends BlockTagTree {
    public boolean isTypeParameter();

    public IdentifierTree getName();

    public List<? extends DocTree> getDescription();
}

