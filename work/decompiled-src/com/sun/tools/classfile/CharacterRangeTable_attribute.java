/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import java.io.IOException;

public class CharacterRangeTable_attribute
extends Attribute {
    public static final int CRT_STATEMENT = 1;
    public static final int CRT_BLOCK = 2;
    public static final int CRT_ASSIGNMENT = 4;
    public static final int CRT_FLOW_CONTROLLER = 8;
    public static final int CRT_FLOW_TARGET = 16;
    public static final int CRT_INVOKE = 32;
    public static final int CRT_CREATE = 64;
    public static final int CRT_BRANCH_TRUE = 128;
    public static final int CRT_BRANCH_FALSE = 256;
    public final Entry[] character_range_table;

    CharacterRangeTable_attribute(ClassReader classReader, int n, int n2) throws IOException {
        super(n, n2);
        int n3 = classReader.readUnsignedShort();
        this.character_range_table = new Entry[n3];
        for (int i = 0; i < n3; ++i) {
            this.character_range_table[i] = new Entry(classReader);
        }
    }

    public CharacterRangeTable_attribute(ConstantPool constantPool, Entry[] entryArray) throws ConstantPoolException {
        this(constantPool.getUTF8Index("CharacterRangeTable"), entryArray);
    }

    public CharacterRangeTable_attribute(int n, Entry[] entryArray) {
        super(n, 2 + entryArray.length * Entry.length());
        this.character_range_table = entryArray;
    }

    @Override
    public <R, D> R accept(Attribute.Visitor<R, D> visitor, D d) {
        return visitor.visitCharacterRangeTable(this, d);
    }

    public static class Entry {
        public final int start_pc;
        public final int end_pc;
        public final int character_range_start;
        public final int character_range_end;
        public final int flags;

        Entry(ClassReader classReader) throws IOException {
            this.start_pc = classReader.readUnsignedShort();
            this.end_pc = classReader.readUnsignedShort();
            this.character_range_start = classReader.readInt();
            this.character_range_end = classReader.readInt();
            this.flags = classReader.readUnsignedShort();
        }

        public static int length() {
            return 14;
        }
    }
}

