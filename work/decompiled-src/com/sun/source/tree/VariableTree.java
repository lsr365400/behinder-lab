/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.ModifiersTree;
import com.sun.source.tree.StatementTree;
import com.sun.source.tree.Tree;
import javax.lang.model.element.Name;
import jdk.Exported;

@Exported
public interface VariableTree
extends StatementTree {
    public ModifiersTree getModifiers();

    public Name getName();

    public ExpressionTree getNameExpression();

    public Tree getType();

    public ExpressionTree getInitializer();
}

