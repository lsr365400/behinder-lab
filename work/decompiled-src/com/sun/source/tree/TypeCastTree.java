/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.Tree;
import jdk.Exported;

@Exported
public interface TypeCastTree
extends ExpressionTree {
    public Tree getType();

    public ExpressionTree getExpression();
}

