/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.tree;

import com.sun.tools.javac.tree.JCTree;

public interface EndPosTable {
    public int getEndPos(JCTree var1);

    public void storeEnd(JCTree var1, int var2);

    public int replaceTree(JCTree var1, JCTree var2);
}

