/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.AnnotationTree;
import com.sun.source.tree.Tree;
import java.util.List;
import java.util.Set;
import javax.lang.model.element.Modifier;
import jdk.Exported;

@Exported
public interface ModifiersTree
extends Tree {
    public Set<Modifier> getFlags();

    public List<? extends AnnotationTree> getAnnotations();
}

