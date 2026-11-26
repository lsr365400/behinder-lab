/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.scenario.effect.impl.sw;

import com.sun.scenario.effect.Effect;

public interface RendererDelegate {
    public Effect.AccelType getAccelType();

    public String getPlatformPeerName(String var1, int var2);
}

