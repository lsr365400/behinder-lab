/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.AnnotatedType;
import com.sun.javadoc.AnnotationTypeDoc;
import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.ParameterizedType;
import com.sun.javadoc.Type;
import com.sun.javadoc.TypeVariable;
import com.sun.javadoc.WildcardType;
import com.sun.tools.javadoc.DocEnv;

abstract class AbstractTypeImpl
implements Type {
    protected final DocEnv env;
    protected final com.sun.tools.javac.code.Type type;

    protected AbstractTypeImpl(DocEnv docEnv, com.sun.tools.javac.code.Type type) {
        this.env = docEnv;
        this.type = type;
    }

    @Override
    public String typeName() {
        return this.type.tsym.name.toString();
    }

    @Override
    public String qualifiedTypeName() {
        return this.type.tsym.getQualifiedName().toString();
    }

    @Override
    public Type getElementType() {
        return null;
    }

    @Override
    public String simpleTypeName() {
        return this.type.tsym.name.toString();
    }

    public String name() {
        return this.typeName();
    }

    public String qualifiedName() {
        return this.qualifiedTypeName();
    }

    @Override
    public String toString() {
        return this.qualifiedTypeName();
    }

    @Override
    public String dimension() {
        return "";
    }

    @Override
    public boolean isPrimitive() {
        return false;
    }

    @Override
    public ClassDoc asClassDoc() {
        return null;
    }

    @Override
    public TypeVariable asTypeVariable() {
        return null;
    }

    @Override
    public WildcardType asWildcardType() {
        return null;
    }

    @Override
    public ParameterizedType asParameterizedType() {
        return null;
    }

    @Override
    public AnnotationTypeDoc asAnnotationTypeDoc() {
        return null;
    }

    @Override
    public AnnotatedType asAnnotatedType() {
        return null;
    }
}

