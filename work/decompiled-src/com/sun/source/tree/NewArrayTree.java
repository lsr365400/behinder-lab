/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.AnnotationTree;
import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.Tree;
import java.util.List;
import jdk.Exported;

@Exported
public interface NewArrayTree
extends ExpressionTree {
    public Tree getType();

    public List<? extends ExpressionTree> getDimensions();

    public List<? extends ExpressionTree> getInitializers();

    public List<? extends AnnotationTree> getAnnotations();

    public List<? extends List<? extends AnnotationTree>> getDimAnnotations();
}

