/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.prism;

import com.sun.prism.RenderTarget;
import com.sun.prism.Texture;

public interface ReadbackRenderTarget
extends RenderTarget {
    public Texture getBackBuffer();
}

