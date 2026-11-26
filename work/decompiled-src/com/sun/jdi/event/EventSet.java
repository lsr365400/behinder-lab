/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.event;

import com.sun.jdi.Mirror;
import com.sun.jdi.event.Event;
import com.sun.jdi.event.EventIterator;
import java.util.Set;
import jdk.Exported;

@Exported
public interface EventSet
extends Mirror,
Set<Event> {
    public int suspendPolicy();

    public EventIterator eventIterator();

    public void resume();
}

