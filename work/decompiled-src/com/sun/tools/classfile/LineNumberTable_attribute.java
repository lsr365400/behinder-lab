/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import java.io.IOException;

public class LineNumberTable_attribute
extends Attribute {
    public final int line_number_table_length;
    public final Entry[] line_number_table;

    LineNumberTable_attribute(ClassReader classReader, int n, int n2) throws IOException {
        super(n, n2);
        this.line_number_table_length = classReader.readUnsignedShort();
        this.line_number_table = new Entry[this.line_number_table_length];
        for (int i = 0; i < this.line_number_table_length; ++i) {
            this.line_number_table[i] = new Entry(classReader);
        }
    }

    public LineNumberTable_attribute(ConstantPool constantPool, Entry[] entryArray) throws ConstantPoolException {
        this(constantPool.getUTF8Index("LineNumberTable"), entryArray);
    }

    public LineNumberTable_attribute(int n, Entry[] entryArray) {
        super(n, 2 + entryArray.length * Entry.length());
        this.line_number_table_length = entryArray.length;
        this.line_number_table = entryArray;
    }

    @Override
    public <R, D> R accept(Attribute.Visitor<R, D> visitor, D d) {
        return visitor.visitLineNumberTable(this, d);
    }

    public static class Entry {
        public final int start_pc;
        public final int line_number;

        Entry(ClassReader classReader) throws IOException {
            this.start_pc = classReader.readUnsignedShort();
            this.line_number = classReader.readUnsignedShort();
        }

        public static int length() {
            return 4;
        }
    }
}

