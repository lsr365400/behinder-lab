/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.AnnotationTypeElementDoc;
import com.sun.javadoc.AnnotationValue;
import com.sun.source.util.TreePath;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javadoc.AnnotationValueImpl;
import com.sun.tools.javadoc.DocEnv;
import com.sun.tools.javadoc.MethodDocImpl;

public class AnnotationTypeElementDocImpl
extends MethodDocImpl
implements AnnotationTypeElementDoc {
    public AnnotationTypeElementDocImpl(DocEnv docEnv, Symbol.MethodSymbol methodSymbol) {
        super(docEnv, methodSymbol);
    }

    public AnnotationTypeElementDocImpl(DocEnv docEnv, Symbol.MethodSymbol methodSymbol, TreePath treePath) {
        super(docEnv, methodSymbol, treePath);
    }

    @Override
    public boolean isAnnotationTypeElement() {
        return !this.isMethod();
    }

    @Override
    public boolean isMethod() {
        return this.env.legacyDoclet;
    }

    @Override
    public boolean isAbstract() {
        return false;
    }

    @Override
    public AnnotationValue defaultValue() {
        return this.sym.defaultValue == null ? null : new AnnotationValueImpl(this.env, this.sym.defaultValue);
    }
}

