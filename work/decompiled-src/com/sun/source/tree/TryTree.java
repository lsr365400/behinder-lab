/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.BlockTree;
import com.sun.source.tree.CatchTree;
import com.sun.source.tree.StatementTree;
import com.sun.source.tree.Tree;
import java.util.List;
import jdk.Exported;

@Exported
public interface TryTree
extends StatementTree {
    public BlockTree getBlock();

    public List<? extends CatchTree> getCatches();

    public BlockTree getFinallyBlock();

    public List<? extends Tree> getResources();
}

