/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.Tree;
import jdk.Exported;

@Exported
public interface ImportTree
extends Tree {
    public boolean isStatic();

    public Tree getQualifiedIdentifier();
}

