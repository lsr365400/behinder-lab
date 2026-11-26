/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.StatementTree;
import com.sun.source.tree.VariableTree;
import jdk.Exported;

@Exported
public interface EnhancedForLoopTree
extends StatementTree {
    public VariableTree getVariable();

    public ExpressionTree getExpression();

    public StatementTree getStatement();
}

