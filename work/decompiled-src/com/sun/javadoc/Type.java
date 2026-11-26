/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.AnnotatedType;
import com.sun.javadoc.AnnotationTypeDoc;
import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.ParameterizedType;
import com.sun.javadoc.TypeVariable;
import com.sun.javadoc.WildcardType;

public interface Type {
    public String typeName();

    public String qualifiedTypeName();

    public String simpleTypeName();

    public String dimension();

    public String toString();

    public boolean isPrimitive();

    public ClassDoc asClassDoc();

    public ParameterizedType asParameterizedType();

    public TypeVariable asTypeVariable();

    public WildcardType asWildcardType();

    public AnnotatedType asAnnotatedType();

    public AnnotationTypeDoc asAnnotationTypeDoc();

    public Type getElementType();
}

