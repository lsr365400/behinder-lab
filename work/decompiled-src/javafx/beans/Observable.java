/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javafx.beans;

import javafx.beans.InvalidationListener;

public interface Observable {
    public void addListener(InvalidationListener var1);

    public void removeListener(InvalidationListener var1);
}

