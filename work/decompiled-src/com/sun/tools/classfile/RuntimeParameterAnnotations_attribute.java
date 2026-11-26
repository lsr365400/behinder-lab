/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

import com.sun.tools.classfile.Annotation;
import com.sun.tools.classfile.Attribute;
import com.sun.tools.classfile.ClassReader;
import java.io.IOException;

public abstract class RuntimeParameterAnnotations_attribute
extends Attribute {
    public final Annotation[][] parameter_annotations;

    RuntimeParameterAnnotations_attribute(ClassReader classReader, int n, int n2) throws IOException, Annotation.InvalidAnnotation {
        super(n, n2);
        int n3 = classReader.readUnsignedByte();
        this.parameter_annotations = new Annotation[n3][];
        for (int i = 0; i < this.parameter_annotations.length; ++i) {
            int n4 = classReader.readUnsignedShort();
            Annotation[] annotationArray = new Annotation[n4];
            for (int j = 0; j < n4; ++j) {
                annotationArray[j] = new Annotation(classReader);
            }
            this.parameter_annotations[i] = annotationArray;
        }
    }

    protected RuntimeParameterAnnotations_attribute(int n, Annotation[][] annotationArray) {
        super(n, RuntimeParameterAnnotations_attribute.length(annotationArray));
        this.parameter_annotations = annotationArray;
    }

    private static int length(Annotation[][] annotationArray) {
        int n = 1;
        for (Annotation[] annotationArray2 : annotationArray) {
            n += 2;
            for (Annotation annotation2 : annotationArray2) {
                n += annotation2.length();
            }
        }
        return n;
    }
}

