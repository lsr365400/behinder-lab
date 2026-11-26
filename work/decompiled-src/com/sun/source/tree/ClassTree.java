/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.ModifiersTree;
import com.sun.source.tree.StatementTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.TypeParameterTree;
import java.util.List;
import javax.lang.model.element.Name;
import jdk.Exported;

@Exported
public interface ClassTree
extends StatementTree {
    public ModifiersTree getModifiers();

    public Name getSimpleName();

    public List<? extends TypeParameterTree> getTypeParameters();

    public Tree getExtendsClause();

    public List<? extends Tree> getImplementsClause();

    public List<? extends Tree> getMembers();
}

