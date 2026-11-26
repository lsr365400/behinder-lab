/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.model;

import com.sun.tools.hat.internal.model.JavaClass;
import com.sun.tools.hat.internal.model.JavaField;
import com.sun.tools.hat.internal.model.JavaHeapObject;

public interface JavaHeapObjectVisitor {
    public void visit(JavaHeapObject var1);

    public boolean exclude(JavaClass var1, JavaField var2);

    public boolean mightExclude();
}

