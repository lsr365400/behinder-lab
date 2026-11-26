/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.StatementTree;
import javax.lang.model.element.Name;
import jdk.Exported;

@Exported
public interface LabeledStatementTree
extends StatementTree {
    public Name getLabel();

    public StatementTree getStatement();
}

