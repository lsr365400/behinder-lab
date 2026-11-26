/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.util;

import com.sun.source.doctree.DocCommentTree;
import com.sun.source.doctree.DocTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.util.SourcePositions;
import jdk.Exported;

@Exported
public interface DocSourcePositions
extends SourcePositions {
    public long getStartPosition(CompilationUnitTree var1, DocCommentTree var2, DocTree var3);

    public long getEndPosition(CompilationUnitTree var1, DocCommentTree var2, DocTree var3);
}

