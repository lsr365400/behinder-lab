/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.webkit;

import com.sun.webkit.Invoker;

final class MainThread {
    MainThread() {
    }

    private static void fwkScheduleDispatchFunctions() {
        Invoker.getInvoker().postOnEventThread(() -> MainThread.twkScheduleDispatchFunctions());
    }

    private static native void twkScheduleDispatchFunctions();
}

