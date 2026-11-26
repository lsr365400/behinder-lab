/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.BlockTree;
import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.StatementTree;
import jdk.Exported;

@Exported
public interface SynchronizedTree
extends StatementTree {
    public ExpressionTree getExpression();

    public BlockTree getBlock();
}

