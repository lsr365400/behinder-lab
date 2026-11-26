/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.util;

import com.sun.source.util.JavacTask;
import jdk.Exported;

@Exported
public interface Plugin {
    public String getName();

    public void init(JavacTask var1, String ... var2);
}

