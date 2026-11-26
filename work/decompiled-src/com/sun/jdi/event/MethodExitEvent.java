/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.event;

import com.sun.jdi.Method;
import com.sun.jdi.Value;
import com.sun.jdi.event.LocatableEvent;
import jdk.Exported;

@Exported
public interface MethodExitEvent
extends LocatableEvent {
    public Method method();

    public Value returnValue();
}

