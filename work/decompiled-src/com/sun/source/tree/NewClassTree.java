/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.Tree;
import java.util.List;
import jdk.Exported;

@Exported
public interface NewClassTree
extends ExpressionTree {
    public ExpressionTree getEnclosingExpression();

    public List<? extends Tree> getTypeArguments();

    public ExpressionTree getIdentifier();

    public List<? extends ExpressionTree> getArguments();

    public ClassTree getClassBody();
}

