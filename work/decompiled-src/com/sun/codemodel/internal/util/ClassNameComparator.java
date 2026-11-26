/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal.util;

import com.sun.codemodel.internal.JClass;
import java.util.Comparator;

public class ClassNameComparator
implements Comparator<JClass> {
    public static final Comparator<JClass> theInstance = new ClassNameComparator();

    private ClassNameComparator() {
    }

    @Override
    public int compare(JClass l, JClass r) {
        return l.fullName().compareTo(r.fullName());
    }
}

