/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import java.io.IOException;

public class ConstantValue_attribute
extends Attribute {
    public final int constantvalue_index;

    ConstantValue_attribute(ClassReader classReader, int n, int n2) throws IOException {
        super(n, n2);
        this.constantvalue_index = classReader.readUnsignedShort();
    }

    public ConstantValue_attribute(ConstantPool constantPool, int n) throws ConstantPoolException {
        this(constantPool.getUTF8Index("ConstantValue"), n);
    }

    public ConstantValue_attribute(int n, int n2) {
        super(n, 2);
        this.constantvalue_index = n2;
    }

    @Override
    public <R, D> R accept(Attribute.Visitor<R, D> visitor, D d) {
        return visitor.visitConstantValue(this, d);
    }
}

