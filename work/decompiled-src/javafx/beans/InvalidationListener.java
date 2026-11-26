/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javafx.beans;

import javafx.beans.Observable;

@FunctionalInterface
public interface InvalidationListener {
    public void invalidated(Observable var1);
}

