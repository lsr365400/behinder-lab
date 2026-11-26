/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.ExpressionTree;
import jdk.Exported;

@Exported
public interface BinaryTree
extends ExpressionTree {
    public ExpressionTree getLeftOperand();

    public ExpressionTree getRightOperand();
}

