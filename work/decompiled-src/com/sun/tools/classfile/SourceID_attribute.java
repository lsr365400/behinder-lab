/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import java.io.IOException;

public class SourceID_attribute
extends Attribute {
    public final int sourceID_index;

    SourceID_attribute(ClassReader classReader, int n, int n2) throws IOException {
        super(n, n2);
        this.sourceID_index = classReader.readUnsignedShort();
    }

    public SourceID_attribute(ConstantPool constantPool, int n) throws ConstantPoolException {
        this(constantPool.getUTF8Index("SourceID"), n);
    }

    public SourceID_attribute(int n, int n2) {
        super(n, 2);
        this.sourceID_index = n2;
    }

    String getSourceID(ConstantPool constantPool) throws ConstantPoolException {
        return constantPool.getUTF8Value(this.sourceID_index);
    }

    @Override
    public <R, D> R accept(Attribute.Visitor<R, D> visitor, D d) {
        return visitor.visitSourceID(this, d);
    }
}

