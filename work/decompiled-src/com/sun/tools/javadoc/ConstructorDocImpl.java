/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.ConstructorDoc;
import com.sun.source.util.TreePath;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javadoc.DocEnv;
import com.sun.tools.javadoc.ExecutableMemberDocImpl;

public class ConstructorDocImpl
extends ExecutableMemberDocImpl
implements ConstructorDoc {
    public ConstructorDocImpl(DocEnv docEnv, Symbol.MethodSymbol methodSymbol) {
        super(docEnv, methodSymbol);
    }

    public ConstructorDocImpl(DocEnv docEnv, Symbol.MethodSymbol methodSymbol, TreePath treePath) {
        super(docEnv, methodSymbol, treePath);
    }

    @Override
    public boolean isConstructor() {
        return true;
    }

    @Override
    public String name() {
        Symbol.ClassSymbol classSymbol = this.sym.enclClass();
        return classSymbol.name.toString();
    }

    @Override
    public String qualifiedName() {
        return this.sym.enclClass().getQualifiedName().toString();
    }

    @Override
    public String toString() {
        return this.typeParametersString() + this.qualifiedName() + this.signature();
    }
}

