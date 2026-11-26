/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

public final class Ring {
    private final Map<Class, Object> components = new HashMap<Class, Object>();
    private static final ThreadLocal<Ring> instances = new ThreadLocal();

    private Ring() {
    }

    public static <T> void add(Class<T> clazz, T instance) {
        assert (!Ring.get().components.containsKey(clazz));
        Ring.get().components.put(clazz, instance);
    }

    public static <T> void add(T o) {
        Ring.add(o.getClass(), o);
    }

    public static <T> T get(Class<T> key) {
        Object t2 = Ring.get().components.get(key);
        if (t2 == null) {
            try {
                Constructor<T> c = key.getDeclaredConstructor(new Class[0]);
                c.setAccessible(true);
                t2 = c.newInstance(new Object[0]);
                if (!Ring.get().components.containsKey(key)) {
                    Ring.add(key, t2);
                }
            } catch (InstantiationException e) {
                throw new Error(e);
            } catch (IllegalAccessException e) {
                throw new Error(e);
            } catch (NoSuchMethodException e) {
                throw new Error(e);
            } catch (InvocationTargetException e) {
                throw new Error(e);
            }
        }
        assert (t2 != null);
        return (T)t2;
    }

    public static Ring get() {
        return instances.get();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static Ring begin() {
        Ring r = null;
        ThreadLocal<Ring> threadLocal = instances;
        synchronized (threadLocal) {
            r = instances.get();
            instances.set(new Ring());
        }
        return r;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void end(Ring old) {
        ThreadLocal<Ring> threadLocal = instances;
        synchronized (threadLocal) {
            instances.remove();
            instances.set(old);
        }
    }
}

