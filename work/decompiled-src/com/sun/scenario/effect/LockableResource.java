/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.scenario.effect;

public interface LockableResource {
    public void lock();

    public void unlock();

    public boolean isLost();
}

