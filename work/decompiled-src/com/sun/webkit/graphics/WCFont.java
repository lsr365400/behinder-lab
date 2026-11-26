/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.webkit.graphics;

import com.sun.webkit.graphics.Ref;
import com.sun.webkit.graphics.WCTextRun;

public abstract class WCFont
extends Ref {
    public abstract Object getPlatformFont();

    public abstract WCFont deriveFont(float var1);

    public abstract WCTextRun[] getTextRuns(String var1);

    public abstract int[] getGlyphCodes(char[] var1);

    public abstract float getXHeight();

    public abstract double getGlyphWidth(int var1);

    public abstract float[] getGlyphBoundingBox(int var1);

    public int hashCode() {
        Object object = this.getPlatformFont();
        return object != null ? object.hashCode() : 0;
    }

    public boolean equals(Object object) {
        if (object instanceof WCFont) {
            Object object2 = this.getPlatformFont();
            Object object3 = ((WCFont)object).getPlatformFont();
            return object2 == null ? object3 == null : object2.equals(object3);
        }
        return false;
    }

    public abstract float getAscent();

    public abstract float getDescent();

    public abstract float getLineSpacing();

    public abstract float getLineGap();

    public abstract boolean hasUniformLineMetrics();

    public abstract float getCapHeight();
}

