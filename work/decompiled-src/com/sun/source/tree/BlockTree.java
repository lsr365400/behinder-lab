/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.StatementTree;
import java.util.List;
import jdk.Exported;

@Exported
public interface BlockTree
extends StatementTree {
    public boolean isStatic();

    public List<? extends StatementTree> getStatements();
}

