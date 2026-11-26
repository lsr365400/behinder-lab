/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.event;

import com.sun.jdi.Mirror;
import com.sun.jdi.event.EventSet;
import jdk.Exported;

@Exported
public interface EventQueue
extends Mirror {
    public EventSet remove() throws InterruptedException;

    public EventSet remove(long var1) throws InterruptedException;
}

