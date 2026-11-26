/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.Tree;
import java.util.List;
import jdk.Exported;

@Exported
public interface MethodInvocationTree
extends ExpressionTree {
    public List<? extends Tree> getTypeArguments();

    public ExpressionTree getMethodSelect();

    public List<? extends ExpressionTree> getArguments();
}

