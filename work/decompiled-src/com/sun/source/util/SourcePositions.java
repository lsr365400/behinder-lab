/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.util;

import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.Tree;
import jdk.Exported;

@Exported
public interface SourcePositions {
    public long getStartPosition(CompilationUnitTree var1, Tree var2);

    public long getEndPosition(CompilationUnitTree var1, Tree var2);
}

