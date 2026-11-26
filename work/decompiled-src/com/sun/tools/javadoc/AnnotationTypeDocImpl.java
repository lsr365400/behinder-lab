/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.AnnotationTypeDoc;
import com.sun.javadoc.AnnotationTypeElementDoc;
import com.sun.javadoc.MethodDoc;
import com.sun.source.util.TreePath;
import com.sun.tools.javac.code.Scope;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.util.List;
import com.sun.tools.javadoc.AnnotationTypeElementDocImpl;
import com.sun.tools.javadoc.ClassDocImpl;
import com.sun.tools.javadoc.DocEnv;

public class AnnotationTypeDocImpl
extends ClassDocImpl
implements AnnotationTypeDoc {
    public AnnotationTypeDocImpl(DocEnv docEnv, Symbol.ClassSymbol classSymbol) {
        this(docEnv, classSymbol, null);
    }

    public AnnotationTypeDocImpl(DocEnv docEnv, Symbol.ClassSymbol classSymbol, TreePath treePath) {
        super(docEnv, classSymbol, treePath);
    }

    @Override
    public boolean isAnnotationType() {
        return !this.isInterface();
    }

    @Override
    public boolean isInterface() {
        return this.env.legacyDoclet;
    }

    @Override
    public MethodDoc[] methods(boolean bl) {
        return this.env.legacyDoclet ? (MethodDoc[])this.elements() : new MethodDoc[]{};
    }

    @Override
    public AnnotationTypeElementDoc[] elements() {
        List<AnnotationTypeElementDocImpl> list = List.nil();
        Scope.Entry entry = this.tsym.members().elems;
        while (entry != null) {
            if (entry.sym != null && entry.sym.kind == 16) {
                Symbol.MethodSymbol methodSymbol = (Symbol.MethodSymbol)entry.sym;
                list = list.prepend(this.env.getAnnotationTypeElementDoc(methodSymbol));
            }
            entry = entry.sibling;
        }
        return list.toArray(new AnnotationTypeElementDoc[list.length()]);
    }
}

