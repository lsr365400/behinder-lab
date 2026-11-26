/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.scene.text;

import com.sun.javafx.scene.text.TextLayout;

public interface TextLayoutFactory {
    public TextLayout createLayout();

    public TextLayout getLayout();

    public void disposeLayout(TextLayout var1);
}

