/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import com.sun.tools.classfile.StackMapTable_attribute;
import java.io.IOException;

public class StackMap_attribute
extends Attribute {
    public final int number_of_entries;
    public final stack_map_frame[] entries;

    StackMap_attribute(ClassReader classReader, int n, int n2) throws IOException, StackMapTable_attribute.InvalidStackMap {
        super(n, n2);
        this.number_of_entries = classReader.readUnsignedShort();
        this.entries = new stack_map_frame[this.number_of_entries];
        for (int i = 0; i < this.number_of_entries; ++i) {
            this.entries[i] = new stack_map_frame(classReader);
        }
    }

    public StackMap_attribute(ConstantPool constantPool, stack_map_frame[] stack_map_frameArray) throws ConstantPoolException {
        this(constantPool.getUTF8Index("StackMap"), stack_map_frameArray);
    }

    public StackMap_attribute(int n, stack_map_frame[] stack_map_frameArray) {
        super(n, StackMapTable_attribute.length(stack_map_frameArray));
        this.number_of_entries = stack_map_frameArray.length;
        this.entries = stack_map_frameArray;
    }

    @Override
    public <R, D> R accept(Attribute.Visitor<R, D> visitor, D d) {
        return visitor.visitStackMap(this, d);
    }

    public static class stack_map_frame
    extends StackMapTable_attribute.full_frame {
        stack_map_frame(ClassReader classReader) throws IOException, StackMapTable_attribute.InvalidStackMap {
            super(255, classReader);
        }
    }
}

