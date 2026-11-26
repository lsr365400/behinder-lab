/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.ParameterizedType;
import com.sun.javadoc.Type;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.code.TypeTag;
import com.sun.tools.javadoc.AbstractTypeImpl;
import com.sun.tools.javadoc.DocEnv;
import com.sun.tools.javadoc.TypeMaker;

public class ParameterizedTypeImpl
extends AbstractTypeImpl
implements ParameterizedType {
    ParameterizedTypeImpl(DocEnv docEnv, com.sun.tools.javac.code.Type type) {
        super(docEnv, type);
    }

    @Override
    public ClassDoc asClassDoc() {
        return this.env.getClassDoc((Symbol.ClassSymbol)this.type.tsym);
    }

    @Override
    public Type[] typeArguments() {
        return TypeMaker.getTypes(this.env, this.type.getTypeArguments());
    }

    @Override
    public Type superclassType() {
        if (this.asClassDoc().isInterface()) {
            return null;
        }
        com.sun.tools.javac.code.Type type = this.env.types.supertype(this.type);
        return TypeMaker.getType(this.env, type != this.type ? type : this.env.syms.objectType);
    }

    @Override
    public Type[] interfaceTypes() {
        return TypeMaker.getTypes(this.env, this.env.types.interfaces(this.type));
    }

    @Override
    public Type containingType() {
        if (this.type.getEnclosingType().hasTag(TypeTag.CLASS)) {
            return TypeMaker.getType(this.env, this.type.getEnclosingType());
        }
        Symbol.ClassSymbol classSymbol = this.type.tsym.owner.enclClass();
        if (classSymbol != null) {
            return this.env.getClassDoc(classSymbol);
        }
        return null;
    }

    @Override
    public String typeName() {
        return TypeMaker.getTypeName(this.type, false);
    }

    @Override
    public ParameterizedType asParameterizedType() {
        return this;
    }

    @Override
    public String toString() {
        return ParameterizedTypeImpl.parameterizedTypeToString(this.env, (Type.ClassType)this.type, true);
    }

    static String parameterizedTypeToString(DocEnv docEnv, Type.ClassType classType, boolean bl) {
        if (docEnv.legacyDoclet) {
            return TypeMaker.getTypeName(classType, bl);
        }
        StringBuilder stringBuilder = new StringBuilder();
        if (!classType.getEnclosingType().hasTag(TypeTag.CLASS)) {
            stringBuilder.append(TypeMaker.getTypeName(classType, bl));
        } else {
            Type.ClassType classType2 = (Type.ClassType)classType.getEnclosingType();
            stringBuilder.append(ParameterizedTypeImpl.parameterizedTypeToString(docEnv, classType2, bl)).append('.').append(classType.tsym.name.toString());
        }
        stringBuilder.append(TypeMaker.typeArgumentsString(docEnv, classType, bl));
        return stringBuilder.toString();
    }
}

