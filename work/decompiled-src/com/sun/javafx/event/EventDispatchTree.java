/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.event;

import javafx.event.EventDispatchChain;
import javafx.event.EventDispatcher;

public interface EventDispatchTree
extends EventDispatchChain {
    public EventDispatchTree createTree();

    public EventDispatchTree mergeTree(EventDispatchTree var1);

    @Override
    public EventDispatchTree append(EventDispatcher var1);

    @Override
    public EventDispatchTree prepend(EventDispatcher var1);
}

