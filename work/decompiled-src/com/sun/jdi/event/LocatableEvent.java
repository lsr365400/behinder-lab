/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.event;

import com.sun.jdi.Locatable;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.event.Event;
import jdk.Exported;

@Exported
public interface LocatableEvent
extends Event,
Locatable {
    public ThreadReference thread();
}

