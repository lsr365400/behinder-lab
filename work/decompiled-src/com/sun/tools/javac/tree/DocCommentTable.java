/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.tree;

import com.sun.tools.javac.parser.Tokens;
import com.sun.tools.javac.tree.DCTree;
import com.sun.tools.javac.tree.JCTree;

public interface DocCommentTable {
    public boolean hasComment(JCTree var1);

    public Tokens.Comment getComment(JCTree var1);

    public String getCommentText(JCTree var1);

    public DCTree.DCDocComment getCommentTree(JCTree var1);

    public void putComment(JCTree var1, Tokens.Comment var2);
}

