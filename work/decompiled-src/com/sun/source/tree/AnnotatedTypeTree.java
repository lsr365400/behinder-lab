/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.AnnotationTree;
import com.sun.source.tree.ExpressionTree;
import java.util.List;
import jdk.Exported;

@Exported
public interface AnnotatedTypeTree
extends ExpressionTree {
    public List<? extends AnnotationTree> getAnnotations();

    public ExpressionTree getUnderlyingType();
}

