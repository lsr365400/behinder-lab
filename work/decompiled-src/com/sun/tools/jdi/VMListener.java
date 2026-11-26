/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.jdi;

import com.sun.tools.jdi.VMAction;
import java.util.EventListener;

interface VMListener
extends EventListener {
    public boolean vmSuspended(VMAction var1);

    public boolean vmNotSuspended(VMAction var1);
}

