/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.AnnotationDesc;
import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.Parameter;
import com.sun.javadoc.Type;
import com.sun.javadoc.TypeVariable;
import com.sun.tools.javac.code.Attribute;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javadoc.AnnotationDescImpl;
import com.sun.tools.javadoc.DocEnv;
import com.sun.tools.javadoc.TypeMaker;

class ParameterImpl
implements Parameter {
    private final DocEnv env;
    private final Symbol.VarSymbol sym;
    private final Type type;

    ParameterImpl(DocEnv docEnv, Symbol.VarSymbol varSymbol) {
        this.env = docEnv;
        this.sym = varSymbol;
        this.type = TypeMaker.getType(docEnv, varSymbol.type, false);
    }

    @Override
    public Type type() {
        return this.type;
    }

    @Override
    public String name() {
        return this.sym.toString();
    }

    @Override
    public String typeName() {
        return this.type instanceof ClassDoc || this.type instanceof TypeVariable ? this.type.typeName() : this.type.toString();
    }

    @Override
    public String toString() {
        return this.typeName() + " " + this.sym;
    }

    @Override
    public AnnotationDesc[] annotations() {
        AnnotationDesc[] annotationDescArray = new AnnotationDesc[this.sym.getRawAttributes().length()];
        int n = 0;
        for (Attribute.Compound compound : this.sym.getRawAttributes()) {
            annotationDescArray[n++] = new AnnotationDescImpl(this.env, compound);
        }
        return annotationDescArray;
    }
}

