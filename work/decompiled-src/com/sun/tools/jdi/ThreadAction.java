/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.ThreadReference;
import java.util.EventObject;

class ThreadAction
extends EventObject {
    private static final long serialVersionUID = 5690763191100515283L;
    static final int THREAD_RESUMABLE = 2;
    int id;

    ThreadAction(ThreadReference threadReference, int n) {
        super(threadReference);
        this.id = n;
    }

    ThreadReference thread() {
        return (ThreadReference)this.getSource();
    }

    int id() {
        return this.id;
    }
}

