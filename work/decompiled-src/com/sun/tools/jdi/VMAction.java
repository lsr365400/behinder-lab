/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.jdi.ThreadReference;
import com.sun.jdi.VirtualMachine;
import java.util.EventObject;

class VMAction
extends EventObject {
    private static final long serialVersionUID = -1701944679310296090L;
    static final int VM_SUSPENDED = 1;
    static final int VM_NOT_SUSPENDED = 2;
    int id;
    ThreadReference resumingThread;

    VMAction(VirtualMachine virtualMachine, int n) {
        this(virtualMachine, null, n);
    }

    VMAction(VirtualMachine virtualMachine, ThreadReference threadReference, int n) {
        super(virtualMachine);
        this.id = n;
        this.resumingThread = threadReference;
    }

    VirtualMachine vm() {
        return (VirtualMachine)this.getSource();
    }

    int id() {
        return this.id;
    }

    ThreadReference resumingThread() {
        return this.resumingThread;
    }
}

