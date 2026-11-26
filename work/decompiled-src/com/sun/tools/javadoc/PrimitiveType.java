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

class PrimitiveType
implements Type {
    private final String name;
    static final PrimitiveType voidType = new PrimitiveType("void");
    static final PrimitiveType booleanType = new PrimitiveType("boolean");
    static final PrimitiveType byteType = new PrimitiveType("byte");
    static final PrimitiveType charType = new PrimitiveType("char");
    static final PrimitiveType shortType = new PrimitiveType("short");
    static final PrimitiveType intType = new PrimitiveType("int");
    static final PrimitiveType longType = new PrimitiveType("long");
    static final PrimitiveType floatType = new PrimitiveType("float");
    static final PrimitiveType doubleType = new PrimitiveType("double");
    static final PrimitiveType errorType = new PrimitiveType("");

    PrimitiveType(String string) {
        this.name = string;
    }

    @Override
    public String typeName() {
        return this.name;
    }

    @Override
    public Type getElementType() {
        return null;
    }

    @Override
    public String qualifiedTypeName() {
        return this.name;
    }

    @Override
    public String simpleTypeName() {
        return this.name;
    }

    @Override
    public String dimension() {
        return "";
    }

    @Override
    public ClassDoc asClassDoc() {
        return null;
    }

    @Override
    public AnnotationTypeDoc asAnnotationTypeDoc() {
        return null;
    }

    @Override
    public ParameterizedType asParameterizedType() {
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
    public AnnotatedType asAnnotatedType() {
        return null;
    }

    @Override
    public String toString() {
        return this.qualifiedTypeName();
    }

    @Override
    public boolean isPrimitive() {
        return true;
    }
}

