/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.webkit.graphics;

public interface WCTextRun {
    public boolean isLeftToRight();

    public float[] getGlyphPosAndAdvance(int var1);

    public int getCharOffset(int var1);

    public int getEnd();

    public int getGlyph(int var1);

    public int getGlyphCount();

    public int getStart();
}

