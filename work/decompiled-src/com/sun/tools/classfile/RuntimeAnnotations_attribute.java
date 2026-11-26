/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Annotation;
import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import java.io.IOException;

public abstract class RuntimeAnnotations_attribute
extends Attribute {
    public final Annotation[] annotations;

    protected RuntimeAnnotations_attribute(ClassReader classReader, int n, int n2) throws IOException, Annotation.InvalidAnnotation {
        super(n, n2);
        int n3 = classReader.readUnsignedShort();
        this.annotations = new Annotation[n3];
        for (int i = 0; i < this.annotations.length; ++i) {
            this.annotations[i] = new Annotation(classReader);
        }
    }

    protected RuntimeAnnotations_attribute(int n, Annotation[] annotationArray) {
        super(n, RuntimeAnnotations_attribute.length(annotationArray));
        this.annotations = annotationArray;
    }

    private static int length(Annotation[] annotationArray) {
        int n = 2;
        for (Annotation annotation2 : annotationArray) {
            n += annotation2.length();
        }
        return n;
    }
}

