/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.glass.ui.mac;

import com.sun.glass.ui.Cursor;
import com.sun.glass.ui.Pixels;
import com.sun.glass.ui.Screen;
import com.sun.glass.ui.View;
import com.sun.glass.ui.Window;
import com.sun.glass.ui.mac.MacCursor;
import java.nio.ByteBuffer;

final class MacWindow
extends Window {
    private ByteBuffer iconBuffer;

    private static native void _initIDs();

    protected MacWindow(Window window, Screen screen, int n) {
        super(window, screen, n);
    }

    @Override
    protected native long _createWindow(long var1, long var3, int var5);

    @Override
    protected native boolean _close(long var1);

    @Override
    protected native boolean _setView(long var1, View var3);

    @Override
    protected native boolean _setMenubar(long var1, long var3);

    @Override
    protected native boolean _minimize(long var1, boolean var3);

    @Override
    protected native boolean _maximize(long var1, boolean var3, boolean var4);

    @Override
    protected void _setBounds(long l, int n, int n2, boolean bl, boolean bl2, int n3, int n4, int n5, int n6, float f, float f2) {
        float f3 = this.getPlatformScaleX();
        float f4 = this.getPlatformScaleY();
        if (bl) {
            n = Math.round((float)n / f3);
        }
        if (bl2) {
            n2 = Math.round((float)n2 / f4);
        }
        if (n3 > 0) {
            n3 = Math.round((float)n3 / f3);
        }
        if (n4 > 0) {
            n4 = Math.round((float)n4 / f4);
        }
        if (n5 > 0) {
            n5 = Math.round((float)n5 / f3);
        }
        if (n6 > 0) {
            n6 = Math.round((float)n6 / f4);
        }
        this._setBounds2(l, n, n2, bl, bl2, n3, n4, n5, n6, f, f2);
    }

    protected native void _setBounds2(long var1, int var3, int var4, boolean var5, boolean var6, int var7, int var8, int var9, int var10, float var11, float var12);

    @Override
    protected native boolean _setVisible(long var1, boolean var3);

    @Override
    protected native boolean _setResizable(long var1, boolean var3);

    private native boolean _requestFocus(long var1);

    @Override
    protected boolean _requestFocus(long l, int n) {
        if (n != 541) {
            return this._requestFocus(l);
        }
        return false;
    }

    @Override
    protected native void _setFocusable(long var1, boolean var3);

    @Override
    protected native boolean _setTitle(long var1, String var3);

    @Override
    protected native void _setLevel(long var1, int var3);

    @Override
    protected native void _setAlpha(long var1, float var3);

    @Override
    protected native boolean _setBackground(long var1, float var3, float var4, float var5);

    @Override
    protected native void _setEnabled(long var1, boolean var3);

    @Override
    protected native boolean _setMinimumSize(long var1, int var3, int var4);

    @Override
    protected native boolean _setMaximumSize(long var1, int var3, int var4);

    @Override
    protected void _setIcon(long l, Pixels pixels) {
        if (pixels != null) {
            this.iconBuffer = pixels.asByteBuffer();
            this._setIcon(l, this.iconBuffer, pixels.getWidth(), pixels.getHeight());
        } else {
            this.iconBuffer = null;
            this._setIcon(l, null, 0, 0);
        }
    }

    private native void _setIcon(long var1, Object var3, int var4, int var5);

    @Override
    protected native void _toFront(long var1);

    @Override
    protected native void _toBack(long var1);

    @Override
    protected native void _enterModal(long var1);

    @Override
    protected native void _enterModalWithWindow(long var1, long var3);

    @Override
    protected native void _exitModal(long var1);

    @Override
    protected native boolean _grabFocus(long var1);

    @Override
    protected native void _ungrabFocus(long var1);

    @Override
    protected void notifyResize(int n, int n2, int n3) {
        n2 = Math.round((float)n2 * this.getPlatformScaleX());
        n3 = Math.round((float)n3 * this.getPlatformScaleY());
        super.notifyResize(n, n2, n3);
    }

    protected void notifyMove(int n, int n2, boolean bl) {
        if (this.isMaximized() != bl && !this.isMinimized()) {
            this.setState(bl ? 3 : 1);
            this.handleWindowEvent(System.nanoTime(), bl ? 532 : 533);
        }
        this.notifyMove(n, n2);
    }

    @Override
    protected void _setCursor(long l, Cursor cursor) {
        ((MacCursor)cursor).set();
    }

    @Override
    protected void _requestInput(long l, String string, int n, double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9, double d10, double d11, double d12, double d13, double d14) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    protected void _releaseInput(long l) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    static {
        MacWindow._initIDs();
    }
}

