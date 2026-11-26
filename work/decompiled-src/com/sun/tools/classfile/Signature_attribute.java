/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import com.sun.tools.classfile.Signature;
import java.io.IOException;

public class Signature_attribute
extends Attribute {
    public final int signature_index;

    Signature_attribute(ClassReader classReader, int n, int n2) throws IOException {
        super(n, n2);
        this.signature_index = classReader.readUnsignedShort();
    }

    public Signature_attribute(ConstantPool constantPool, int n) throws ConstantPoolException {
        this(constantPool.getUTF8Index("Signature"), n);
    }

    public Signature_attribute(int n, int n2) {
        super(n, 2);
        this.signature_index = n2;
    }

    public String getSignature(ConstantPool constantPool) throws ConstantPoolException {
        return constantPool.getUTF8Value(this.signature_index);
    }

    public Signature getParsedSignature() {
        return new Signature(this.signature_index);
    }

    @Override
    public <R, D> R accept(Attribute.Visitor<R, D> visitor, D d) {
        return visitor.visitSignature(this, d);
    }
}

