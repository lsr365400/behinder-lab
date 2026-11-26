/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.scenario.effect.impl.hw;

import com.sun.scenario.effect.Effect;
import java.io.InputStream;

public interface ShaderSource {
    public InputStream loadSource(String var1);

    public Effect.AccelType getAccelType();
}

