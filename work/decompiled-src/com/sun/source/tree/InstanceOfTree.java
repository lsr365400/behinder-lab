/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.Tree;
import jdk.Exported;

@Exported
public interface InstanceOfTree
extends ExpressionTree {
    public ExpressionTree getExpression();

    public Tree getType();
}

