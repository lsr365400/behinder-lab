/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.webkit.prism;

import com.sun.javafx.scene.text.GlyphList;
import com.sun.javafx.text.TextRun;
import com.sun.webkit.graphics.WCTextRun;

public final class WCTextRunImpl
implements WCTextRun {
    private final TextRun run;
    private static float[] POS_AND_ADVANCE = new float[4];

    public WCTextRunImpl(GlyphList glyphList) {
        this.run = (TextRun)glyphList;
    }

    @Override
    public int getGlyphCount() {
        return this.run.getGlyphCount();
    }

    @Override
    public boolean isLeftToRight() {
        return this.run.isLeftToRight();
    }

    @Override
    public int getGlyph(int n) {
        return n < this.run.getGlyphCount() ? this.run.getGlyphCode(n) : 0;
    }

    @Override
    public float[] getGlyphPosAndAdvance(int n) {
        WCTextRunImpl.POS_AND_ADVANCE[0] = this.run.getPosX(n);
        WCTextRunImpl.POS_AND_ADVANCE[1] = this.run.getPosY(n);
        WCTextRunImpl.POS_AND_ADVANCE[2] = this.run.getAdvance(n);
        WCTextRunImpl.POS_AND_ADVANCE[3] = 0.0f;
        return POS_AND_ADVANCE;
    }

    @Override
    public int getStart() {
        return this.run.getStart();
    }

    @Override
    public int getEnd() {
        return this.run.getEnd();
    }

    @Override
    public int getCharOffset(int n) {
        return this.run.getCharOffset(n);
    }
}

