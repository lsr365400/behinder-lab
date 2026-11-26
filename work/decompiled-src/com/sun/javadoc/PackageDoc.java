/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.AnnotationDesc;
import com.sun.javadoc.AnnotationTypeDoc;
import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.Doc;

public interface PackageDoc
extends Doc {
    public ClassDoc[] allClasses(boolean var1);

    public ClassDoc[] allClasses();

    public ClassDoc[] ordinaryClasses();

    public ClassDoc[] exceptions();

    public ClassDoc[] errors();

    public ClassDoc[] enums();

    public ClassDoc[] interfaces();

    public AnnotationTypeDoc[] annotationTypes();

    public AnnotationDesc[] annotations();

    public ClassDoc findClass(String var1);
}

