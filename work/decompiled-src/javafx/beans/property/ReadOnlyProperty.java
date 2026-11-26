/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javafx.beans.property;

import javafx.beans.value.ObservableValue;

public interface ReadOnlyProperty<T>
extends ObservableValue<T> {
    public Object getBean();

    public String getName();
}

