/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import java.io.IOException;

public class Synthetic_attribute
extends Attribute {
    Synthetic_attribute(ClassReader classReader, int n, int n2) throws IOException {
        super(n, n2);
    }

    public Synthetic_attribute(ConstantPool constantPool) throws ConstantPoolException {
        this(constantPool.getUTF8Index("Synthetic"));
    }

    public Synthetic_attribute(int n) {
        super(n, 0);
    }

    @Override
    public <R, D> R accept(Attribute.Visitor<R, D> visitor, D d) {
        return visitor.visitSynthetic(this, d);
    }
}

