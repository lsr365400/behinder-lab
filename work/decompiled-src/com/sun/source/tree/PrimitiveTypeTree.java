/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.Tree;
import javax.lang.model.type.TypeKind;
import jdk.Exported;

@Exported
public interface PrimitiveTypeTree
extends Tree {
    public TypeKind getPrimitiveTypeKind();
}

