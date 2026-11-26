/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.prism.es2;

import com.sun.prism.es2.GLPixelFormat;

class MacGLPixelFormat
extends GLPixelFormat {
    private static native long nCreatePixelFormat(long var0, int[] var2);

    MacGLPixelFormat(long l, GLPixelFormat.Attributes attributes) {
        super(l, attributes);
        int[] nArray = new int[]{attributes.getRedSize(), attributes.getGreenSize(), attributes.getBlueSize(), attributes.getAlphaSize(), attributes.getDepthSize(), attributes.isDoubleBuffer() ? 1 : 0, attributes.isOnScreen() ? 1 : 0};
        long l2 = MacGLPixelFormat.nCreatePixelFormat(l, nArray);
        this.setNativePFInfo(l2);
    }
}

