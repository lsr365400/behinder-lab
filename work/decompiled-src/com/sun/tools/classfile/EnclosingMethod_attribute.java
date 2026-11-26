/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import java.io.IOException;

public class EnclosingMethod_attribute
extends Attribute {
    public final int class_index;
    public final int method_index;

    EnclosingMethod_attribute(ClassReader classReader, int n, int n2) throws IOException {
        super(n, n2);
        this.class_index = classReader.readUnsignedShort();
        this.method_index = classReader.readUnsignedShort();
    }

    public EnclosingMethod_attribute(ConstantPool constantPool, int n, int n2) throws ConstantPoolException {
        this(constantPool.getUTF8Index("EnclosingMethod"), n, n2);
    }

    public EnclosingMethod_attribute(int n, int n2, int n3) {
        super(n, 4);
        this.class_index = n2;
        this.method_index = n3;
    }

    public String getClassName(ConstantPool constantPool) throws ConstantPoolException {
        return constantPool.getClassInfo(this.class_index).getName();
    }

    public String getMethodName(ConstantPool constantPool) throws ConstantPoolException {
        if (this.method_index == 0) {
            return "";
        }
        return constantPool.getNameAndTypeInfo(this.method_index).getName();
    }

    @Override
    public <R, D> R accept(Attribute.Visitor<R, D> visitor, D d) {
        return visitor.visitEnclosingMethod(this, d);
    }
}

