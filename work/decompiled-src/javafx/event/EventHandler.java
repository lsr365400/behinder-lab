/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javafx.event;

import java.util.EventListener;
import javafx.event.Event;

@FunctionalInterface
public interface EventHandler<T extends Event>
extends EventListener {
    public void handle(T var1);
}

