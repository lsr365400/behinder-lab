/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.AccessFlags;
import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import java.io.IOException;

public class InnerClasses_attribute
extends Attribute {
    public final int number_of_classes;
    public final Info[] classes;

    InnerClasses_attribute(ClassReader classReader, int n, int n2) throws IOException {
        super(n, n2);
        this.number_of_classes = classReader.readUnsignedShort();
        this.classes = new Info[this.number_of_classes];
        for (int i = 0; i < this.number_of_classes; ++i) {
            this.classes[i] = new Info(classReader);
        }
    }

    public InnerClasses_attribute(ConstantPool constantPool, Info[] infoArray) throws ConstantPoolException {
        this(constantPool.getUTF8Index("InnerClasses"), infoArray);
    }

    public InnerClasses_attribute(int n, Info[] infoArray) {
        super(n, 2 + Info.length() * infoArray.length);
        this.number_of_classes = infoArray.length;
        this.classes = infoArray;
    }

    @Override
    public <R, D> R accept(Attribute.Visitor<R, D> visitor, D d) {
        return visitor.visitInnerClasses(this, d);
    }

    public static class Info {
        public final int inner_class_info_index;
        public final int outer_class_info_index;
        public final int inner_name_index;
        public final AccessFlags inner_class_access_flags;

        Info(ClassReader classReader) throws IOException {
            this.inner_class_info_index = classReader.readUnsignedShort();
            this.outer_class_info_index = classReader.readUnsignedShort();
            this.inner_name_index = classReader.readUnsignedShort();
            this.inner_class_access_flags = new AccessFlags(classReader.readUnsignedShort());
        }

        public ConstantPool.CONSTANT_Class_info getInnerClassInfo(ConstantPool constantPool) throws ConstantPoolException {
            if (this.inner_class_info_index == 0) {
                return null;
            }
            return constantPool.getClassInfo(this.inner_class_info_index);
        }

        public ConstantPool.CONSTANT_Class_info getOuterClassInfo(ConstantPool constantPool) throws ConstantPoolException {
            if (this.outer_class_info_index == 0) {
                return null;
            }
            return constantPool.getClassInfo(this.outer_class_info_index);
        }

        public String getInnerName(ConstantPool constantPool) throws ConstantPoolException {
            if (this.inner_name_index == 0) {
                return null;
            }
            return constantPool.getUTF8Value(this.inner_name_index);
        }

        public static int length() {
            return 8;
        }
    }
}

