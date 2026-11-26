/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.parser;

import com.sun.tools.javac.parser.DocCommentParser;
import com.sun.tools.javac.parser.ParserFactory;
import com.sun.tools.javac.parser.Tokens;
import com.sun.tools.javac.tree.DCTree;
import com.sun.tools.javac.tree.DocCommentTable;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.util.DiagnosticSource;
import java.util.HashMap;
import java.util.Map;

public class LazyDocCommentTable
implements DocCommentTable {
    ParserFactory fac;
    DiagnosticSource diagSource;
    Map<JCTree, Entry> table;

    LazyDocCommentTable(ParserFactory parserFactory) {
        this.fac = parserFactory;
        this.diagSource = parserFactory.log.currentSource();
        this.table = new HashMap<JCTree, Entry>();
    }

    @Override
    public boolean hasComment(JCTree jCTree) {
        return this.table.containsKey(jCTree);
    }

    @Override
    public Tokens.Comment getComment(JCTree jCTree) {
        Entry entry = this.table.get(jCTree);
        return entry == null ? null : entry.comment;
    }

    @Override
    public String getCommentText(JCTree jCTree) {
        Tokens.Comment comment = this.getComment(jCTree);
        return comment == null ? null : comment.getText();
    }

    @Override
    public DCTree.DCDocComment getCommentTree(JCTree jCTree) {
        Entry entry = this.table.get(jCTree);
        if (entry == null) {
            return null;
        }
        if (entry.tree == null) {
            entry.tree = new DocCommentParser(this.fac, this.diagSource, entry.comment).parse();
        }
        return entry.tree;
    }

    @Override
    public void putComment(JCTree jCTree, Tokens.Comment comment) {
        this.table.put(jCTree, new Entry(comment));
    }

    private static class Entry {
        final Tokens.Comment comment;
        DCTree.DCDocComment tree;

        Entry(Tokens.Comment comment) {
            this.comment = comment;
        }
    }
}

