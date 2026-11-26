/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.BlockTree;
import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.ModifiersTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.TypeParameterTree;
import com.sun.source.tree.VariableTree;
import java.util.List;
import javax.lang.model.element.Name;
import jdk.Exported;

@Exported
public interface MethodTree
extends Tree {
    public ModifiersTree getModifiers();

    public Name getName();

    public Tree getReturnType();

    public List<? extends TypeParameterTree> getTypeParameters();

    public List<? extends VariableTree> getParameters();

    public VariableTree getReceiverParameter();

    public List<? extends ExpressionTree> getThrows();

    public BlockTree getBody();

    public Tree getDefaultValue();
}

