/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import java.io.IOException;

public class LocalVariableTypeTable_attribute
extends Attribute {
    public final int local_variable_table_length;
    public final Entry[] local_variable_table;

    LocalVariableTypeTable_attribute(ClassReader classReader, int n, int n2) throws IOException {
        super(n, n2);
        this.local_variable_table_length = classReader.readUnsignedShort();
        this.local_variable_table = new Entry[this.local_variable_table_length];
        for (int i = 0; i < this.local_variable_table_length; ++i) {
            this.local_variable_table[i] = new Entry(classReader);
        }
    }

    public LocalVariableTypeTable_attribute(ConstantPool constantPool, Entry[] entryArray) throws ConstantPoolException {
        this(constantPool.getUTF8Index("LocalVariableTypeTable"), entryArray);
    }

    public LocalVariableTypeTable_attribute(int n, Entry[] entryArray) {
        super(n, 2 + entryArray.length * Entry.length());
        this.local_variable_table_length = entryArray.length;
        this.local_variable_table = entryArray;
    }

    @Override
    public <R, D> R accept(Attribute.Visitor<R, D> visitor, D d) {
        return visitor.visitLocalVariableTypeTable(this, d);
    }

    public static class Entry {
        public final int start_pc;
        public final int length;
        public final int name_index;
        public final int signature_index;
        public final int index;

        Entry(ClassReader classReader) throws IOException {
            this.start_pc = classReader.readUnsignedShort();
            this.length = classReader.readUnsignedShort();
            this.name_index = classReader.readUnsignedShort();
            this.signature_index = classReader.readUnsignedShort();
            this.index = classReader.readUnsignedShort();
        }

        public static int length() {
            return 10;
        }
    }
}

