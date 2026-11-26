/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JTypeVar;

public interface JGenerifiable {
    public JTypeVar generify(String var1);

    public JTypeVar generify(String var1, Class<?> var2);

    public JTypeVar generify(String var1, JClass var2);

    public JTypeVar[] typeParams();
}

