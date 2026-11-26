/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.ExpressionTree;
import jdk.Exported;

@Exported
public interface ArrayAccessTree
extends ExpressionTree {
    public ExpressionTree getExpression();

    public ExpressionTree getIndex();
}

