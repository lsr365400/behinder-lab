/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javafx.beans.value;

import javafx.beans.value.ObservableValue;

public interface ObservableNumberValue
extends ObservableValue<Number> {
    public int intValue();

    public long longValue();

    public float floatValue();

    public double doubleValue();
}

