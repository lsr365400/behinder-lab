/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.event;

import com.sun.jdi.ObjectReference;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.event.LocatableEvent;
import jdk.Exported;

@Exported
public interface MonitorWaitedEvent
extends LocatableEvent {
    @Override
    public ThreadReference thread();

    public ObjectReference monitor();

    public boolean timedout();
}

