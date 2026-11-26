/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.AnnotatedType;
import com.sun.javadoc.AnnotationDesc;
import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.ParameterizedType;
import com.sun.javadoc.Type;
import com.sun.javadoc.TypeVariable;
import com.sun.javadoc.WildcardType;
import com.sun.tools.javac.code.Attribute;
import com.sun.tools.javac.util.List;
import com.sun.tools.javadoc.AbstractTypeImpl;
import com.sun.tools.javadoc.AnnotationDescImpl;
import com.sun.tools.javadoc.DocEnv;
import com.sun.tools.javadoc.TypeMaker;

public class AnnotatedTypeImpl
extends AbstractTypeImpl
implements AnnotatedType {
    AnnotatedTypeImpl(DocEnv docEnv, com.sun.tools.javac.code.Type type) {
        super(docEnv, type);
    }

    @Override
    public AnnotationDesc[] annotations() {
        java.util.List list = this.type.getAnnotationMirrors();
        if (list == null || ((List)list).isEmpty()) {
            return new AnnotationDesc[0];
        }
        AnnotationDesc[] annotationDescArray = new AnnotationDesc[((List)list).length()];
        int n = 0;
        for (Attribute.Compound compound : list) {
            annotationDescArray[n++] = new AnnotationDescImpl(this.env, compound);
        }
        return annotationDescArray;
    }

    @Override
    public Type underlyingType() {
        return TypeMaker.getType(this.env, this.type.unannotatedType(), true, false);
    }

    @Override
    public AnnotatedType asAnnotatedType() {
        return this;
    }

    @Override
    public String toString() {
        return this.typeName();
    }

    @Override
    public String typeName() {
        return this.underlyingType().typeName();
    }

    @Override
    public String qualifiedTypeName() {
        return this.underlyingType().qualifiedTypeName();
    }

    @Override
    public String simpleTypeName() {
        return this.underlyingType().simpleTypeName();
    }

    @Override
    public String dimension() {
        return this.underlyingType().dimension();
    }

    @Override
    public boolean isPrimitive() {
        return this.underlyingType().isPrimitive();
    }

    @Override
    public ClassDoc asClassDoc() {
        return this.underlyingType().asClassDoc();
    }

    @Override
    public TypeVariable asTypeVariable() {
        return this.underlyingType().asTypeVariable();
    }

    @Override
    public WildcardType asWildcardType() {
        return this.underlyingType().asWildcardType();
    }

    @Override
    public ParameterizedType asParameterizedType() {
        return this.underlyingType().asParameterizedType();
    }
}

