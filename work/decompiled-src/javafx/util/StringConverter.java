/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javafx.util;

public abstract class StringConverter<T> {
    public abstract String toString(T var1);

    public abstract T fromString(String var1);
}

