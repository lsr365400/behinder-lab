/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.BlockTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.VariableTree;
import jdk.Exported;

@Exported
public interface CatchTree
extends Tree {
    public VariableTree getParameter();

    public BlockTree getBlock();
}

