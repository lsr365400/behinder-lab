/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.jvm;

import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.code.TypeTag;

class UninitializedType
extends Type.DelegatedType {
    public final int offset;

    public static UninitializedType uninitializedThis(Type type) {
        return new UninitializedType(TypeTag.UNINITIALIZED_THIS, type, -1);
    }

    public static UninitializedType uninitializedObject(Type type, int n) {
        return new UninitializedType(TypeTag.UNINITIALIZED_OBJECT, type, n);
    }

    private UninitializedType(TypeTag typeTag, Type type, int n) {
        super(typeTag, type);
        this.offset = n;
    }

    Type initializedType() {
        return this.qtype;
    }
}

