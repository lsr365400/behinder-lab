/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.CaseTree;
import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.StatementTree;
import java.util.List;
import jdk.Exported;

@Exported
public interface SwitchTree
extends StatementTree {
    public ExpressionTree getExpression();

    public List<? extends CaseTree> getCases();
}

