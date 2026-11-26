/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javafx.event;

import javafx.event.EventDispatchChain;

public interface EventTarget {
    public EventDispatchChain buildEventDispatchChain(EventDispatchChain var1);
}

