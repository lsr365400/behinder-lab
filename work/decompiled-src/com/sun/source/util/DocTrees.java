/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.util;

import com.sun.source.doctree.DocCommentTree;
import com.sun.source.doctree.DocTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.util.DocSourcePositions;
import com.sun.source.util.DocTreePath;
import com.sun.source.util.TreePath;
import com.sun.source.util.Trees;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.Element;
import javax.tools.Diagnostic;
import javax.tools.JavaCompiler;
import jdk.Exported;

@Exported
public abstract class DocTrees
extends Trees {
    public static DocTrees instance(JavaCompiler.CompilationTask compilationTask) {
        return (DocTrees)Trees.instance(compilationTask);
    }

    public static DocTrees instance(ProcessingEnvironment processingEnvironment) {
        if (!processingEnvironment.getClass().getName().equals("com.sun.tools.javac.processing.JavacProcessingEnvironment")) {
            throw new IllegalArgumentException();
        }
        return (DocTrees)DocTrees.getJavacTrees(ProcessingEnvironment.class, processingEnvironment);
    }

    public abstract DocCommentTree getDocCommentTree(TreePath var1);

    public abstract Element getElement(DocTreePath var1);

    @Override
    public abstract DocSourcePositions getSourcePositions();

    public abstract void printMessage(Diagnostic.Kind var1, CharSequence var2, DocTree var3, DocCommentTree var4, CompilationUnitTree var5);
}

