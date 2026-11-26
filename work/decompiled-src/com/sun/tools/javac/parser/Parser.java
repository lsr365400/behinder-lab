/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.parser;

import com.sun.tools.javac.tree.JCTree;

public interface Parser {
    public JCTree.JCCompilationUnit parseCompilationUnit();

    public JCTree.JCExpression parseExpression();

    public JCTree.JCStatement parseStatement();

    public JCTree.JCExpression parseType();
}

