/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

import com.sun.tools.hat.internal.model.JavaClass;
import com.sun.tools.hat.internal.model.JavaField;
import com.sun.tools.hat.internal.model.JavaHeapObject;
import com.sun.tools.hat.internal.model.JavaHeapObjectVisitor;

public abstract class AbstractJavaHeapObjectVisitor
implements JavaHeapObjectVisitor {
    @Override
    public abstract void visit(JavaHeapObject var1);

    @Override
    public boolean exclude(JavaClass javaClass, JavaField javaField) {
        return false;
    }

    @Override
    public boolean mightExclude() {
        return false;
    }
}

