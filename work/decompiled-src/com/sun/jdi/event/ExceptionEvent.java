/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.event;

import com.sun.jdi.Location;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.event.LocatableEvent;
import jdk.Exported;

@Exported
public interface ExceptionEvent
extends LocatableEvent {
    public ObjectReference exception();

    public Location catchLocation();
}

