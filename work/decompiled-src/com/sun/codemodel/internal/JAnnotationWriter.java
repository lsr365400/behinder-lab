/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JAnnotationUse;
import java.lang.annotation.Annotation;

public interface JAnnotationWriter<A extends Annotation> {
    public JAnnotationUse getAnnotationUse();

    public Class<A> getAnnotationType();
}

