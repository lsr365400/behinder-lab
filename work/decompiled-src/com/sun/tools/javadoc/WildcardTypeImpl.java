/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.Type;
import com.sun.javadoc.WildcardType;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.util.List;
import com.sun.tools.javadoc.AbstractTypeImpl;
import com.sun.tools.javadoc.DocEnv;
import com.sun.tools.javadoc.TypeMaker;

public class WildcardTypeImpl
extends AbstractTypeImpl
implements WildcardType {
    WildcardTypeImpl(DocEnv docEnv, Type.WildcardType wildcardType) {
        super(docEnv, wildcardType);
    }

    @Override
    public Type[] extendsBounds() {
        return TypeMaker.getTypes(this.env, WildcardTypeImpl.getExtendsBounds((Type.WildcardType)this.type));
    }

    @Override
    public Type[] superBounds() {
        return TypeMaker.getTypes(this.env, WildcardTypeImpl.getSuperBounds((Type.WildcardType)this.type));
    }

    @Override
    public ClassDoc asClassDoc() {
        return this.env.getClassDoc((Symbol.ClassSymbol)this.env.types.erasure((com.sun.tools.javac.code.Type)this.type).tsym);
    }

    @Override
    public WildcardType asWildcardType() {
        return this;
    }

    @Override
    public String typeName() {
        return "?";
    }

    @Override
    public String qualifiedTypeName() {
        return "?";
    }

    @Override
    public String simpleTypeName() {
        return "?";
    }

    @Override
    public String toString() {
        return WildcardTypeImpl.wildcardTypeToString(this.env, (Type.WildcardType)this.type, true);
    }

    static String wildcardTypeToString(DocEnv docEnv, Type.WildcardType wildcardType, boolean bl) {
        if (docEnv.legacyDoclet) {
            return TypeMaker.getTypeName(docEnv.types.erasure(wildcardType), bl);
        }
        StringBuilder stringBuilder = new StringBuilder("?");
        List<com.sun.tools.javac.code.Type> list = WildcardTypeImpl.getExtendsBounds(wildcardType);
        if (list.nonEmpty()) {
            stringBuilder.append(" extends ");
        } else {
            list = WildcardTypeImpl.getSuperBounds(wildcardType);
            if (list.nonEmpty()) {
                stringBuilder.append(" super ");
            }
        }
        boolean bl2 = true;
        for (com.sun.tools.javac.code.Type type : list) {
            if (!bl2) {
                stringBuilder.append(" & ");
            }
            stringBuilder.append(TypeMaker.getTypeString(docEnv, type, bl));
            bl2 = false;
        }
        return stringBuilder.toString();
    }

    private static List<com.sun.tools.javac.code.Type> getExtendsBounds(Type.WildcardType wildcardType) {
        return wildcardType.isSuperBound() ? List.nil() : List.of(wildcardType.type);
    }

    private static List<com.sun.tools.javac.code.Type> getSuperBounds(Type.WildcardType wildcardType) {
        return wildcardType.isExtendsBound() ? List.nil() : List.of(wildcardType.type);
    }
}

