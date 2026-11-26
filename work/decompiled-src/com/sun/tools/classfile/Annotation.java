/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.AttributeException;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import java.io.IOException;

public class Annotation {
    public final int type_index;
    public final int num_element_value_pairs;
    public final element_value_pair[] element_value_pairs;

    Annotation(ClassReader classReader) throws IOException, InvalidAnnotation {
        this.type_index = classReader.readUnsignedShort();
        this.num_element_value_pairs = classReader.readUnsignedShort();
        this.element_value_pairs = new element_value_pair[this.num_element_value_pairs];
        for (int i = 0; i < this.element_value_pairs.length; ++i) {
            this.element_value_pairs[i] = new element_value_pair(classReader);
        }
    }

    public Annotation(ConstantPool constantPool, int n, element_value_pair[] element_value_pairArray) {
        this.type_index = n;
        this.num_element_value_pairs = element_value_pairArray.length;
        this.element_value_pairs = element_value_pairArray;
    }

    public int length() {
        int n = 4;
        for (element_value_pair element_value_pair2 : this.element_value_pairs) {
            n += element_value_pair2.length();
        }
        return n;
    }

    public static class Annotation_element_value
    extends element_value {
        public final Annotation annotation_value;

        Annotation_element_value(ClassReader classReader, int n) throws IOException, InvalidAnnotation {
            super(n);
            this.annotation_value = new Annotation(classReader);
        }

        @Override
        public int length() {
            return this.annotation_value.length();
        }

        @Override
        public <R, P> R accept(element_value.Visitor<R, P> visitor, P p) {
            return visitor.visitAnnotation(this, p);
        }
    }

    public static class Array_element_value
    extends element_value {
        public final int num_values;
        public final element_value[] values;

        Array_element_value(ClassReader classReader, int n) throws IOException, InvalidAnnotation {
            super(n);
            this.num_values = classReader.readUnsignedShort();
            this.values = new element_value[this.num_values];
            for (int i = 0; i < this.values.length; ++i) {
                this.values[i] = element_value.read(classReader);
            }
        }

        @Override
        public int length() {
            int n = 2;
            for (int i = 0; i < this.values.length; ++i) {
                n += this.values[i].length();
            }
            return n;
        }

        @Override
        public <R, P> R accept(element_value.Visitor<R, P> visitor, P p) {
            return visitor.visitArray(this, p);
        }
    }

    public static class Class_element_value
    extends element_value {
        public final int class_info_index;

        Class_element_value(ClassReader classReader, int n) throws IOException {
            super(n);
            this.class_info_index = classReader.readUnsignedShort();
        }

        @Override
        public int length() {
            return 2;
        }

        @Override
        public <R, P> R accept(element_value.Visitor<R, P> visitor, P p) {
            return visitor.visitClass(this, p);
        }
    }

    public static class Enum_element_value
    extends element_value {
        public final int type_name_index;
        public final int const_name_index;

        Enum_element_value(ClassReader classReader, int n) throws IOException {
            super(n);
            this.type_name_index = classReader.readUnsignedShort();
            this.const_name_index = classReader.readUnsignedShort();
        }

        @Override
        public int length() {
            return 4;
        }

        @Override
        public <R, P> R accept(element_value.Visitor<R, P> visitor, P p) {
            return visitor.visitEnum(this, p);
        }
    }

    static class InvalidAnnotation
    extends AttributeException {
        private static final long serialVersionUID = -4620480740735772708L;

        InvalidAnnotation(String string) {
            super(string);
        }
    }

    public static class Primitive_element_value
    extends element_value {
        public final int const_value_index;

        Primitive_element_value(ClassReader classReader, int n) throws IOException {
            super(n);
            this.const_value_index = classReader.readUnsignedShort();
        }

        @Override
        public int length() {
            return 2;
        }

        @Override
        public <R, P> R accept(element_value.Visitor<R, P> visitor, P p) {
            return visitor.visitPrimitive(this, p);
        }
    }

    public static abstract class element_value {
        public final int tag;

        public static element_value read(ClassReader classReader) throws IOException, InvalidAnnotation {
            int n = classReader.readUnsignedByte();
            switch (n) {
                case 66: 
                case 67: 
                case 68: 
                case 70: 
                case 73: 
                case 74: 
                case 83: 
                case 90: 
                case 115: {
                    return new Primitive_element_value(classReader, n);
                }
                case 101: {
                    return new Enum_element_value(classReader, n);
                }
                case 99: {
                    return new Class_element_value(classReader, n);
                }
                case 64: {
                    return new Annotation_element_value(classReader, n);
                }
                case 91: {
                    return new Array_element_value(classReader, n);
                }
            }
            throw new InvalidAnnotation("unrecognized tag: " + n);
        }

        protected element_value(int n) {
            this.tag = n;
        }

        public abstract int length();

        public abstract <R, P> R accept(Visitor<R, P> var1, P var2);

        public static interface Visitor<R, P> {
            public R visitPrimitive(Primitive_element_value var1, P var2);

            public R visitEnum(Enum_element_value var1, P var2);

            public R visitClass(Class_element_value var1, P var2);

            public R visitAnnotation(Annotation_element_value var1, P var2);

            public R visitArray(Array_element_value var1, P var2);
        }
    }

    public static class element_value_pair {
        public final int element_name_index;
        public final element_value value;

        element_value_pair(ClassReader classReader) throws IOException, InvalidAnnotation {
            this.element_name_index = classReader.readUnsignedShort();
            this.value = element_value.read(classReader);
        }

        public int length() {
            return 2 + this.value.length();
        }
    }
}

