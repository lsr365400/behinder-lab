/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.event;

import com.sun.jdi.event.Event;
import java.util.Iterator;
import jdk.Exported;

@Exported
public interface EventIterator
extends Iterator<Event> {
    public Event nextEvent();
}

