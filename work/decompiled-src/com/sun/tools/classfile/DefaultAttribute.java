/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;

public class DefaultAttribute
extends Attribute {
    public final byte[] info;
    public final String reason;

    DefaultAttribute(ClassReader classReader, int n, byte[] byArray) {
        this(classReader, n, byArray, null);
    }

    DefaultAttribute(ClassReader classReader, int n, byte[] byArray, String string) {
        super(n, byArray.length);
        this.info = byArray;
        this.reason = string;
    }

    public DefaultAttribute(ConstantPool constantPool, int n, byte[] byArray) {
        this(constantPool, n, byArray, null);
    }

    public DefaultAttribute(ConstantPool constantPool, int n, byte[] byArray, String string) {
        super(n, byArray.length);
        this.info = byArray;
        this.reason = string;
    }

    public <R, P> R accept(Attribute.Visitor<R, P> visitor, P p) {
        return visitor.visitDefault(this, p);
    }
}

