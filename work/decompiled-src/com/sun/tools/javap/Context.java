/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javap;

import java.util.HashMap;
import java.util.Map;

public class Context {
    Map<Class<?>, Object> map = new HashMap();

    public <T> T get(Class<T> clazz) {
        return (T)this.map.get(clazz);
    }

    public <T> T put(Class<T> clazz, T t2) {
        return (T)this.map.put(clazz, t2);
    }
}

