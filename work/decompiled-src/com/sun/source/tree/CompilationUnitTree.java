/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import com.sun.source.tree.AnnotationTree;
import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.ImportTree;
import com.sun.source.tree.LineMap;
import com.sun.source.tree.Tree;
import java.util.List;
import javax.tools.JavaFileObject;
import jdk.Exported;

@Exported
public interface CompilationUnitTree
extends Tree {
    public List<? extends AnnotationTree> getPackageAnnotations();

    public ExpressionTree getPackageName();

    public List<? extends ImportTree> getImports();

    public List<? extends Tree> getTypeDecls();

    public JavaFileObject getSourceFile();

    public LineMap getLineMap();
}

