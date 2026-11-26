/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.event;

import com.sun.jdi.Value;
import com.sun.jdi.event.WatchpointEvent;
import jdk.Exported;

@Exported
public interface ModificationWatchpointEvent
extends WatchpointEvent {
    public Value valueToBe();
}

