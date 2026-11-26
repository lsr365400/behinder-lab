/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Annotation;
import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.AttributeException;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.ConstantPool;
import com.sun.tools.classfile.ConstantPoolException;
import com.sun.tools.classfile.RuntimeAnnotations_attribute;
import java.io.IOException;

public class RuntimeInvisibleAnnotations_attribute
extends RuntimeAnnotations_attribute {
    RuntimeInvisibleAnnotations_attribute(ClassReader classReader, int n, int n2) throws IOException, AttributeException {
        super(classReader, n, n2);
    }

    public RuntimeInvisibleAnnotations_attribute(ConstantPool constantPool, Annotation[] annotationArray) throws ConstantPoolException {
        this(constantPool.getUTF8Index("RuntimeInvisibleAnnotations"), annotationArray);
    }

    public RuntimeInvisibleAnnotations_attribute(int n, Annotation[] annotationArray) {
        super(n, annotationArray);
    }

    public <R, P> R accept(Attribute.Visitor<R, P> visitor, P p) {
        return visitor.visitRuntimeInvisibleAnnotations(this, p);
    }
}

