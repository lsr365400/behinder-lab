/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JAnnotationUse;
import com.sun.codemodel.internal.JAnnotationWriter;
import com.sun.codemodel.internal.JClass;
import java.lang.annotation.Annotation;
import java.util.Collection;

public interface JAnnotatable {
    public JAnnotationUse annotate(JClass var1);

    public JAnnotationUse annotate(Class<? extends Annotation> var1);

    public <W extends JAnnotationWriter> W annotate2(Class<W> var1);

    public Collection<JAnnotationUse> annotations();
}

