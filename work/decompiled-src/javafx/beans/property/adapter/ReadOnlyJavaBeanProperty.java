/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javafx.beans.property.adapter;

import javafx.beans.property.ReadOnlyProperty;

public interface ReadOnlyJavaBeanProperty<T>
extends ReadOnlyProperty<T> {
    public void fireValueChangedEvent();

    public void dispose();
}

