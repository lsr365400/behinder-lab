/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.AttributeException;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import java.io.IOException;

public class StackMapTable_attribute
extends Attribute {
    public final int number_of_entries;
    public final stack_map_frame[] entries;

    StackMapTable_attribute(ClassReader classReader, int n, int n2) throws IOException, InvalidStackMap {
        super(n, n2);
        this.number_of_entries = classReader.readUnsignedShort();
        this.entries = new stack_map_frame[this.number_of_entries];
        for (int i = 0; i < this.number_of_entries; ++i) {
            this.entries[i] = stack_map_frame.read(classReader);
        }
    }

    public StackMapTable_attribute(ConstantPool constantPool, stack_map_frame[] stack_map_frameArray) throws ConstantPoolException {
        this(constantPool.getUTF8Index("StackMapTable"), stack_map_frameArray);
    }

    public StackMapTable_attribute(int n, stack_map_frame[] stack_map_frameArray) {
        super(n, StackMapTable_attribute.length(stack_map_frameArray));
        this.number_of_entries = stack_map_frameArray.length;
        this.entries = stack_map_frameArray;
    }

    @Override
    public <R, D> R accept(Attribute.Visitor<R, D> visitor, D d) {
        return visitor.visitStackMapTable(this, d);
    }

    static int length(stack_map_frame[] stack_map_frameArray) {
        int n = 2;
        for (stack_map_frame stack_map_frame2 : stack_map_frameArray) {
            n += stack_map_frame2.length();
        }
        return n;
    }

    static class InvalidStackMap
    extends AttributeException {
        private static final long serialVersionUID = -5659038410855089780L;

        InvalidStackMap(String string) {
            super(string);
        }
    }

    public static class Object_variable_info
    extends verification_type_info {
        public final int cpool_index;

        Object_variable_info(ClassReader classReader) throws IOException {
            super(7);
            this.cpool_index = classReader.readUnsignedShort();
        }

        @Override
        public int length() {
            return super.length() + 2;
        }
    }

    public static class Uninitialized_variable_info
    extends verification_type_info {
        public final int offset;

        Uninitialized_variable_info(ClassReader classReader) throws IOException {
            super(8);
            this.offset = classReader.readUnsignedShort();
        }

        @Override
        public int length() {
            return super.length() + 2;
        }
    }

    public static class append_frame
    extends stack_map_frame {
        public final int offset_delta;
        public final verification_type_info[] locals;

        append_frame(int n, ClassReader classReader) throws IOException, InvalidStackMap {
            super(n);
            this.offset_delta = classReader.readUnsignedShort();
            this.locals = new verification_type_info[n - 251];
            for (int i = 0; i < this.locals.length; ++i) {
                this.locals[i] = verification_type_info.read(classReader);
            }
        }

        @Override
        public int length() {
            int n = super.length() + 2;
            for (verification_type_info verification_type_info2 : this.locals) {
                n += verification_type_info2.length();
            }
            return n;
        }

        @Override
        public <R, D> R accept(stack_map_frame.Visitor<R, D> visitor, D d) {
            return visitor.visit_append_frame(this, d);
        }

        @Override
        public int getOffsetDelta() {
            return this.offset_delta;
        }
    }

    public static class chop_frame
    extends stack_map_frame {
        public final int offset_delta;

        chop_frame(int n, ClassReader classReader) throws IOException {
            super(n);
            this.offset_delta = classReader.readUnsignedShort();
        }

        @Override
        public int length() {
            return super.length() + 2;
        }

        @Override
        public <R, D> R accept(stack_map_frame.Visitor<R, D> visitor, D d) {
            return visitor.visit_chop_frame(this, d);
        }

        @Override
        public int getOffsetDelta() {
            return this.offset_delta;
        }
    }

    public static class full_frame
    extends stack_map_frame {
        public final int offset_delta;
        public final int number_of_locals;
        public final verification_type_info[] locals;
        public final int number_of_stack_items;
        public final verification_type_info[] stack;

        full_frame(int n, ClassReader classReader) throws IOException, InvalidStackMap {
            super(n);
            int n2;
            this.offset_delta = classReader.readUnsignedShort();
            this.number_of_locals = classReader.readUnsignedShort();
            this.locals = new verification_type_info[this.number_of_locals];
            for (n2 = 0; n2 < this.locals.length; ++n2) {
                this.locals[n2] = verification_type_info.read(classReader);
            }
            this.number_of_stack_items = classReader.readUnsignedShort();
            this.stack = new verification_type_info[this.number_of_stack_items];
            for (n2 = 0; n2 < this.stack.length; ++n2) {
                this.stack[n2] = verification_type_info.read(classReader);
            }
        }

        @Override
        public int length() {
            int n = super.length() + 2;
            for (verification_type_info verification_type_info2 : this.locals) {
                n += verification_type_info2.length();
            }
            n += 2;
            for (verification_type_info verification_type_info2 : this.stack) {
                n += verification_type_info2.length();
            }
            return n;
        }

        @Override
        public <R, D> R accept(stack_map_frame.Visitor<R, D> visitor, D d) {
            return visitor.visit_full_frame(this, d);
        }

        @Override
        public int getOffsetDelta() {
            return this.offset_delta;
        }
    }

    public static class same_frame
    extends stack_map_frame {
        same_frame(int n) {
            super(n);
        }

        @Override
        public <R, D> R accept(stack_map_frame.Visitor<R, D> visitor, D d) {
            return visitor.visit_same_frame(this, d);
        }

        @Override
        public int getOffsetDelta() {
            return this.frame_type;
        }
    }

    public static class same_frame_extended
    extends stack_map_frame {
        public final int offset_delta;

        same_frame_extended(int n, ClassReader classReader) throws IOException {
            super(n);
            this.offset_delta = classReader.readUnsignedShort();
        }

        @Override
        public int length() {
            return super.length() + 2;
        }

        @Override
        public <R, D> R accept(stack_map_frame.Visitor<R, D> visitor, D d) {
            return visitor.visit_same_frame_extended(this, d);
        }

        @Override
        public int getOffsetDelta() {
            return this.offset_delta;
        }
    }

    public static class same_locals_1_stack_item_frame
    extends stack_map_frame {
        public final verification_type_info[] stack = new verification_type_info[1];

        same_locals_1_stack_item_frame(int n, ClassReader classReader) throws IOException, InvalidStackMap {
            super(n);
            this.stack[0] = verification_type_info.read(classReader);
        }

        @Override
        public int length() {
            return super.length() + this.stack[0].length();
        }

        @Override
        public <R, D> R accept(stack_map_frame.Visitor<R, D> visitor, D d) {
            return visitor.visit_same_locals_1_stack_item_frame(this, d);
        }

        @Override
        public int getOffsetDelta() {
            return this.frame_type - 64;
        }
    }

    public static class same_locals_1_stack_item_frame_extended
    extends stack_map_frame {
        public final int offset_delta;
        public final verification_type_info[] stack;

        same_locals_1_stack_item_frame_extended(int n, ClassReader classReader) throws IOException, InvalidStackMap {
            super(n);
            this.offset_delta = classReader.readUnsignedShort();
            this.stack = new verification_type_info[1];
            this.stack[0] = verification_type_info.read(classReader);
        }

        @Override
        public int length() {
            return super.length() + 2 + this.stack[0].length();
        }

        @Override
        public <R, D> R accept(stack_map_frame.Visitor<R, D> visitor, D d) {
            return visitor.visit_same_locals_1_stack_item_frame_extended(this, d);
        }

        @Override
        public int getOffsetDelta() {
            return this.offset_delta;
        }
    }

    public static abstract class stack_map_frame {
        public final int frame_type;

        static stack_map_frame read(ClassReader classReader) throws IOException, InvalidStackMap {
            int n = classReader.readUnsignedByte();
            if (n <= 63) {
                return new same_frame(n);
            }
            if (n <= 127) {
                return new same_locals_1_stack_item_frame(n, classReader);
            }
            if (n <= 246) {
                throw new Error("unknown frame_type " + n);
            }
            if (n == 247) {
                return new same_locals_1_stack_item_frame_extended(n, classReader);
            }
            if (n <= 250) {
                return new chop_frame(n, classReader);
            }
            if (n == 251) {
                return new same_frame_extended(n, classReader);
            }
            if (n <= 254) {
                return new append_frame(n, classReader);
            }
            return new full_frame(n, classReader);
        }

        protected stack_map_frame(int n) {
            this.frame_type = n;
        }

        public int length() {
            return 1;
        }

        public abstract int getOffsetDelta();

        public abstract <R, D> R accept(Visitor<R, D> var1, D var2);

        public static interface Visitor<R, P> {
            public R visit_same_frame(same_frame var1, P var2);

            public R visit_same_locals_1_stack_item_frame(same_locals_1_stack_item_frame var1, P var2);

            public R visit_same_locals_1_stack_item_frame_extended(same_locals_1_stack_item_frame_extended var1, P var2);

            public R visit_chop_frame(chop_frame var1, P var2);

            public R visit_same_frame_extended(same_frame_extended var1, P var2);

            public R visit_append_frame(append_frame var1, P var2);

            public R visit_full_frame(full_frame var1, P var2);
        }
    }

    public static class verification_type_info {
        public static final int ITEM_Top = 0;
        public static final int ITEM_Integer = 1;
        public static final int ITEM_Float = 2;
        public static final int ITEM_Long = 4;
        public static final int ITEM_Double = 3;
        public static final int ITEM_Null = 5;
        public static final int ITEM_UninitializedThis = 6;
        public static final int ITEM_Object = 7;
        public static final int ITEM_Uninitialized = 8;
        public final int tag;

        static verification_type_info read(ClassReader classReader) throws IOException, InvalidStackMap {
            int n = classReader.readUnsignedByte();
            switch (n) {
                case 0: 
                case 1: 
                case 2: 
                case 3: 
                case 4: 
                case 5: 
                case 6: {
                    return new verification_type_info(n);
                }
                case 7: {
                    return new Object_variable_info(classReader);
                }
                case 8: {
                    return new Uninitialized_variable_info(classReader);
                }
            }
            throw new InvalidStackMap("unrecognized verification_type_info tag");
        }

        protected verification_type_info(int n) {
            this.tag = n;
        }

        public int length() {
            return 1;
        }
    }
}

