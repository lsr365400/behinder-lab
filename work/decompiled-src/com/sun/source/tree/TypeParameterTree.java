/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.AnnotationTree;
import com.sun.source.tree.Tree;
import java.util.List;
import javax.lang.model.element.Name;
import jdk.Exported;

@Exported
public interface TypeParameterTree
extends Tree {
    public Name getName();

    public List<? extends Tree> getBounds();

    public List<? extends AnnotationTree> getAnnotations();
}

