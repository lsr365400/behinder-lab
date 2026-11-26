/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import java.io.IOException;

public class SourceFile_attribute
extends Attribute {
    public final int sourcefile_index;

    SourceFile_attribute(ClassReader classReader, int n, int n2) throws IOException {
        super(n, n2);
        this.sourcefile_index = classReader.readUnsignedShort();
    }

    public SourceFile_attribute(ConstantPool constantPool, int n) throws ConstantPoolException {
        this(constantPool.getUTF8Index("SourceFile"), n);
    }

    public SourceFile_attribute(int n, int n2) {
        super(n, 2);
        this.sourcefile_index = n2;
    }

    public String getSourceFile(ConstantPool constantPool) throws ConstantPoolException {
        return constantPool.getUTF8Value(this.sourcefile_index);
    }

    public <R, P> R accept(Attribute.Visitor<R, P> visitor, P p) {
        return visitor.visitSourceFile(this, p);
    }
}

