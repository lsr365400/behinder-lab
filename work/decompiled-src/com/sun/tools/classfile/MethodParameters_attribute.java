/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import java.io.IOException;

public class MethodParameters_attribute
extends Attribute {
    public final int method_parameter_table_length;
    public final Entry[] method_parameter_table;

    MethodParameters_attribute(ClassReader classReader, int n, int n2) throws IOException {
        super(n, n2);
        this.method_parameter_table_length = classReader.readUnsignedByte();
        this.method_parameter_table = new Entry[this.method_parameter_table_length];
        for (int i = 0; i < this.method_parameter_table_length; ++i) {
            this.method_parameter_table[i] = new Entry(classReader);
        }
    }

    public MethodParameters_attribute(ConstantPool constantPool, Entry[] entryArray) throws ConstantPoolException {
        this(constantPool.getUTF8Index("MethodParameters"), entryArray);
    }

    public MethodParameters_attribute(int n, Entry[] entryArray) {
        super(n, 1 + entryArray.length * Entry.length());
        this.method_parameter_table_length = entryArray.length;
        this.method_parameter_table = entryArray;
    }

    @Override
    public <R, D> R accept(Attribute.Visitor<R, D> visitor, D d) {
        return visitor.visitMethodParameters(this, d);
    }

    public static class Entry {
        public final int name_index;
        public final int flags;

        Entry(ClassReader classReader) throws IOException {
            this.name_index = classReader.readUnsignedShort();
            this.flags = classReader.readUnsignedShort();
        }

        public static int length() {
            return 6;
        }
    }
}

