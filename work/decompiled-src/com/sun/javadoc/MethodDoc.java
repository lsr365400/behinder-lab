/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.ExecutableMemberDoc;
import com.sun.javadoc.Type;

public interface MethodDoc
extends ExecutableMemberDoc {
    public boolean isAbstract();

    public boolean isDefault();

    public Type returnType();

    public ClassDoc overriddenClass();

    public Type overriddenType();

    public MethodDoc overriddenMethod();

    public boolean overrides(MethodDoc var1);
}

