/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.prism.es2;

import com.sun.prism.es2.GLContext;
import com.sun.prism.es2.GLDrawable;
import com.sun.prism.es2.GLPixelFormat;

class MacGLDrawable
extends GLDrawable {
    private static native long nCreateDrawable(long var0, long var2);

    private static native long nGetDummyDrawable(long var0);

    private static native boolean nSwapBuffers(long var0, long var2);

    MacGLDrawable(GLPixelFormat gLPixelFormat) {
        super(0L, gLPixelFormat);
        long l = MacGLDrawable.nGetDummyDrawable(gLPixelFormat.getNativePFInfo());
        this.setNativeDrawableInfo(l);
    }

    MacGLDrawable(long l, GLPixelFormat gLPixelFormat) {
        super(l, gLPixelFormat);
        long l2 = MacGLDrawable.nCreateDrawable(l, gLPixelFormat.getNativePFInfo());
        this.setNativeDrawableInfo(l2);
    }

    @Override
    boolean swapBuffers(GLContext gLContext) {
        return MacGLDrawable.nSwapBuffers(gLContext.getNativeCtxInfo(), this.getNativeDrawableInfo());
    }
}

