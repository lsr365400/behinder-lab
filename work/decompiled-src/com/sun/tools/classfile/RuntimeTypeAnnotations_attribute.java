/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Annotation;
import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import com.sun.tools.classfile.TypeAnnotation;
import java.io.IOException;

public abstract class RuntimeTypeAnnotations_attribute
extends Attribute {
    public final TypeAnnotation[] annotations;

    protected RuntimeTypeAnnotations_attribute(ClassReader classReader, int n, int n2) throws IOException, Annotation.InvalidAnnotation {
        super(n, n2);
        int n3 = classReader.readUnsignedShort();
        this.annotations = new TypeAnnotation[n3];
        for (int i = 0; i < this.annotations.length; ++i) {
            this.annotations[i] = new TypeAnnotation(classReader);
        }
    }

    protected RuntimeTypeAnnotations_attribute(int n, TypeAnnotation[] typeAnnotationArray) {
        super(n, RuntimeTypeAnnotations_attribute.length(typeAnnotationArray));
        this.annotations = typeAnnotationArray;
    }

    private static int length(TypeAnnotation[] typeAnnotationArray) {
        int n = 2;
        for (TypeAnnotation typeAnnotation : typeAnnotationArray) {
            n += typeAnnotation.length();
        }
        return n;
    }
}

