/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package javafx.util;

import javafx.util.Builder;

@FunctionalInterface
public interface BuilderFactory {
    public Builder<?> getBuilder(Class<?> var1);
}

