/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.ExpressionStatementTree;
import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.StatementTree;
import java.util.List;
import jdk.Exported;

@Exported
public interface ForLoopTree
extends StatementTree {
    public List<? extends StatementTree> getInitializer();

    public ExpressionTree getCondition();

    public List<? extends ExpressionStatementTree> getUpdate();

    public StatementTree getStatement();
}

