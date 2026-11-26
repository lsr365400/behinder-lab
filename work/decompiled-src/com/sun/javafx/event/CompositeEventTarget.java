/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.event;

import java.util.Set;
import javafx.event.EventTarget;

public interface CompositeEventTarget
extends EventTarget {
    public Set<EventTarget> getTargets();

    public boolean containsTarget(EventTarget var1);
}

