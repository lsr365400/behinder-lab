/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.webkit;

import com.sun.webkit.graphics.RenderTheme;
import com.sun.webkit.graphics.ScrollBarTheme;

public abstract class ThemeClient {
    private static RenderTheme defaultRenderTheme;

    public static void setDefaultRenderTheme(RenderTheme renderTheme) {
        defaultRenderTheme = renderTheme;
    }

    public static RenderTheme getDefaultRenderTheme() {
        return defaultRenderTheme;
    }

    protected abstract RenderTheme createRenderTheme();

    protected abstract ScrollBarTheme createScrollBarTheme();
}

