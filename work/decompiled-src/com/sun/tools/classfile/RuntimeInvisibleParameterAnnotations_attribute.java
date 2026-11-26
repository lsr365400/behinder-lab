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

public class RuntimeInvisibleParameterAnnotations_attribute
extends RuntimeParameterAnnotations_attribute {
    RuntimeInvisibleParameterAnnotations_attribute(ClassReader classReader, int n, int n2) throws IOException, Annotation.InvalidAnnotation {
        super(classReader, n, n2);
    }

    public RuntimeInvisibleParameterAnnotations_attribute(ConstantPool constantPool, Annotation[][] annotationArray) throws ConstantPoolException {
        this(constantPool.getUTF8Index("RuntimeInvisibleParameterAnnotations"), annotationArray);
    }

    public RuntimeInvisibleParameterAnnotations_attribute(int n, Annotation[][] annotationArray) {
        super(n, annotationArray);
    }

    public <R, P> R accept(Attribute.Visitor<R, P> visitor, P p) {
        return visitor.visitRuntimeInvisibleParameterAnnotations(this, p);
    }
}

