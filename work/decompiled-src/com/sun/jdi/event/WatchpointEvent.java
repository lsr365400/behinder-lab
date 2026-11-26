/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.event;

import com.sun.jdi.Field;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.Value;
import com.sun.jdi.event.LocatableEvent;
import jdk.Exported;

@Exported
public interface WatchpointEvent
extends LocatableEvent {
    public Field field();

    public ObjectReference object();

    public Value valueCurrent();
}

