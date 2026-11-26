/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import java.io.IOException;

public class Exceptions_attribute
extends Attribute {
    public final int number_of_exceptions;
    public final int[] exception_index_table;

    Exceptions_attribute(ClassReader classReader, int n, int n2) throws IOException {
        super(n, n2);
        this.number_of_exceptions = classReader.readUnsignedShort();
        this.exception_index_table = new int[this.number_of_exceptions];
        for (int i = 0; i < this.number_of_exceptions; ++i) {
            this.exception_index_table[i] = classReader.readUnsignedShort();
        }
    }

    public Exceptions_attribute(ConstantPool constantPool, int[] nArray) throws ConstantPoolException {
        this(constantPool.getUTF8Index("Exceptions"), nArray);
    }

    public Exceptions_attribute(int n, int[] nArray) {
        super(n, 2 + 2 * nArray.length);
        this.number_of_exceptions = nArray.length;
        this.exception_index_table = nArray;
    }

    public String getException(int n, ConstantPool constantPool) throws ConstantPoolException {
        int n2 = this.exception_index_table[n];
        return constantPool.getClassInfo(n2).getName();
    }

    @Override
    public <R, D> R accept(Attribute.Visitor<R, D> visitor, D d) {
        return visitor.visitExceptions(this, d);
    }
}

