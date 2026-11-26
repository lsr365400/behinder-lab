/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.VariableTree;
import java.util.List;
import jdk.Exported;

@Exported
public interface LambdaExpressionTree
extends ExpressionTree {
    public List<? extends VariableTree> getParameters();

    public Tree getBody();

    public BodyKind getBodyKind();

    @Exported
    public static enum BodyKind {
        EXPRESSION,
        STATEMENT;

    }
}

