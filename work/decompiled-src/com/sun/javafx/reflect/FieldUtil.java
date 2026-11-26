/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javafx.reflect;

import com.sun.javafx.reflect.ReflectUtil;
import java.lang.reflect.Field;

public final class FieldUtil {
    private FieldUtil() {
    }

    public static Field getField(Class<?> clazz, String string) throws NoSuchFieldException {
        ReflectUtil.checkPackageAccess(clazz);
        return clazz.getField(string);
    }
}

