/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.StatementTree;
import com.sun.source.tree.Tree;
import java.util.List;
import jdk.Exported;

@Exported
public interface CaseTree
extends Tree {
    public ExpressionTree getExpression();

    public List<? extends StatementTree> getStatements();
}

