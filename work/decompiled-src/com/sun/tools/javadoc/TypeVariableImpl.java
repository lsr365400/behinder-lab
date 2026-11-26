/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.AnnotationDesc;
import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.ProgramElementDoc;
import com.sun.javadoc.Type;
import com.sun.javadoc.TypeVariable;
import com.sun.tools.javac.code.Attribute;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.Name;
import com.sun.tools.javac.util.Names;
import com.sun.tools.javadoc.AbstractTypeImpl;
import com.sun.tools.javadoc.AnnotationDescImpl;
import com.sun.tools.javadoc.DocEnv;
import com.sun.tools.javadoc.TypeMaker;

public class TypeVariableImpl
extends AbstractTypeImpl
implements TypeVariable {
    TypeVariableImpl(DocEnv docEnv, Type.TypeVar typeVar) {
        super(docEnv, typeVar);
    }

    @Override
    public Type[] bounds() {
        return TypeMaker.getTypes(this.env, TypeVariableImpl.getBounds((Type.TypeVar)this.type, this.env));
    }

    @Override
    public ProgramElementDoc owner() {
        Symbol symbol = this.type.tsym.owner;
        if ((symbol.kind & 2) != 0) {
            return this.env.getClassDoc((Symbol.ClassSymbol)symbol);
        }
        Names names = symbol.name.table.names;
        if (symbol.name == names.init) {
            return this.env.getConstructorDoc((Symbol.MethodSymbol)symbol);
        }
        return this.env.getMethodDoc((Symbol.MethodSymbol)symbol);
    }

    @Override
    public ClassDoc asClassDoc() {
        return this.env.getClassDoc((Symbol.ClassSymbol)this.env.types.erasure((com.sun.tools.javac.code.Type)this.type).tsym);
    }

    @Override
    public TypeVariable asTypeVariable() {
        return this;
    }

    @Override
    public String toString() {
        return TypeVariableImpl.typeVarToString(this.env, (Type.TypeVar)this.type, true);
    }

    static String typeVarToString(DocEnv docEnv, Type.TypeVar typeVar, boolean bl) {
        StringBuilder stringBuilder = new StringBuilder(typeVar.toString());
        List<com.sun.tools.javac.code.Type> list = TypeVariableImpl.getBounds(typeVar, docEnv);
        if (list.nonEmpty()) {
            boolean bl2 = true;
            for (com.sun.tools.javac.code.Type type : list) {
                stringBuilder.append(bl2 ? " extends " : " & ");
                stringBuilder.append(TypeMaker.getTypeString(docEnv, type, bl));
                bl2 = false;
            }
        }
        return stringBuilder.toString();
    }

    private static List<com.sun.tools.javac.code.Type> getBounds(Type.TypeVar typeVar, DocEnv docEnv) {
        com.sun.tools.javac.code.Type type = typeVar.getUpperBound();
        Name name = type.tsym.getQualifiedName();
        if (name == name.table.names.java_lang_Object && !type.isAnnotated()) {
            return List.nil();
        }
        return docEnv.types.getBounds(typeVar);
    }

    @Override
    public AnnotationDesc[] annotations() {
        if (!this.type.isAnnotated()) {
            return new AnnotationDesc[0];
        }
        java.util.List list = this.type.getAnnotationMirrors();
        AnnotationDesc[] annotationDescArray = new AnnotationDesc[((List)list).length()];
        int n = 0;
        for (Attribute.Compound compound : list) {
            annotationDescArray[n++] = new AnnotationDescImpl(this.env, compound);
        }
        return annotationDescArray;
    }
}

