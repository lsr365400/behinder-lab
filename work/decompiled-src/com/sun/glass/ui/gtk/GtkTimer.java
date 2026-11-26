/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.glass.ui.gtk;

import com.sun.glass.ui.Timer;

final class GtkTimer
extends Timer {
    public GtkTimer(Runnable runnable2) {
        super(runnable2);
    }

    @Override
    protected long _start(Runnable runnable2) {
        throw new RuntimeException("vsync timer not supported");
    }

    @Override
    protected native long _start(Runnable var1, int var2);

    @Override
    protected native void _stop(long var1);

    @Override
    protected void _pause(long l) {
    }

    @Override
    protected void _resume(long l) {
    }
}

