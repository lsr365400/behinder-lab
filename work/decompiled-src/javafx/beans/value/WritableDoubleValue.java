/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javafx.beans.value;

import javafx.beans.value.WritableNumberValue;

public interface WritableDoubleValue
extends WritableNumberValue {
    public double get();

    public void set(double var1);

    @Override
    public void setValue(Number var1);
}

