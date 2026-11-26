/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.AnnotationTypeDoc;
import com.sun.javadoc.AnnotationTypeElementDoc;
import com.sun.javadoc.AnnotationValue;

public interface AnnotationDesc {
    public AnnotationTypeDoc annotationType();

    public ElementValuePair[] elementValues();

    public boolean isSynthesized();

    public static interface ElementValuePair {
        public AnnotationTypeElementDoc element();

        public AnnotationValue value();
    }
}

