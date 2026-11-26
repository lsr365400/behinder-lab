/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Annotation;
import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import com.sun.tools.classfile.RuntimeTypeAnnotations_attribute;
import com.sun.tools.classfile.TypeAnnotation;
import java.io.IOException;

public class RuntimeInvisibleTypeAnnotations_attribute
extends RuntimeTypeAnnotations_attribute {
    RuntimeInvisibleTypeAnnotations_attribute(ClassReader classReader, int n, int n2) throws IOException, Annotation.InvalidAnnotation {
        super(classReader, n, n2);
    }

    public RuntimeInvisibleTypeAnnotations_attribute(ConstantPool constantPool, TypeAnnotation[] typeAnnotationArray) throws ConstantPoolException {
        this(constantPool.getUTF8Index("RuntimeInvisibleTypeAnnotations"), typeAnnotationArray);
    }

    public RuntimeInvisibleTypeAnnotations_attribute(int n, TypeAnnotation[] typeAnnotationArray) {
        super(n, typeAnnotationArray);
    }

    public <R, P> R accept(Attribute.Visitor<R, P> visitor, P p) {
        return visitor.visitRuntimeInvisibleTypeAnnotations(this, p);
    }
}

