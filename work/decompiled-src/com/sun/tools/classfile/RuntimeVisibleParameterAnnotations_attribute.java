/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Annotation;
import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import com.sun.tools.classfile.RuntimeParameterAnnotations_attribute;
import java.io.IOException;

public class RuntimeVisibleParameterAnnotations_attribute
extends RuntimeParameterAnnotations_attribute {
    RuntimeVisibleParameterAnnotations_attribute(ClassReader classReader, int n, int n2) throws IOException, Annotation.InvalidAnnotation {
        super(classReader, n, n2);
    }

    public RuntimeVisibleParameterAnnotations_attribute(ConstantPool constantPool, Annotation[][] annotationArray) throws ConstantPoolException {
        this(constantPool.getUTF8Index("RuntimeVisibleParameterAnnotations"), annotationArray);
    }

    public RuntimeVisibleParameterAnnotations_attribute(int n, Annotation[][] annotationArray) {
        super(n, annotationArray);
    }

    public <R, P> R accept(Attribute.Visitor<R, P> visitor, P p) {
        return visitor.visitRuntimeVisibleParameterAnnotations(this, p);
    }
}

