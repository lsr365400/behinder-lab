/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Annotation;
import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import java.io.IOException;

public class AnnotationDefault_attribute
extends Attribute {
    public final Annotation.element_value default_value;

    AnnotationDefault_attribute(ClassReader classReader, int n, int n2) throws IOException, Annotation.InvalidAnnotation {
        super(n, n2);
        this.default_value = Annotation.element_value.read(classReader);
    }

    public AnnotationDefault_attribute(ConstantPool constantPool, Annotation.element_value element_value2) throws ConstantPoolException {
        this(constantPool.getUTF8Index("AnnotationDefault"), element_value2);
    }

    public AnnotationDefault_attribute(int n, Annotation.element_value element_value2) {
        super(n, element_value2.length());
        this.default_value = element_value2;
    }

    @Override
    public <R, D> R accept(Attribute.Visitor<R, D> visitor, D d) {
        return visitor.visitAnnotationDefault(this, d);
    }
}

