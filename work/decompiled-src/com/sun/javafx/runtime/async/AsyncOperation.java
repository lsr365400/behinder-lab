/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.runtime.async;

public interface AsyncOperation {
    public void start();

    public void cancel();

    public boolean isCancelled();

    public boolean isDone();
}

