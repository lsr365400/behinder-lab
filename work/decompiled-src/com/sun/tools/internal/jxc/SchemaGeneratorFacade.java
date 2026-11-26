/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.jxc;

import com.sun.tools.internal.jxc.SecureLoader;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class SchemaGeneratorFacade {
    public static void main(String[] args2) throws Throwable {
        try {
            ClassLoader cl = SecureLoader.getClassClassLoader(SchemaGeneratorFacade.class);
            if (cl == null) {
                cl = SecureLoader.getSystemClassLoader();
            }
            Class<?> driver = cl.loadClass("com.sun.tools.internal.jxc.SchemaGenerator");
            Method mainMethod = driver.getDeclaredMethod("main", String[].class);
            try {
                mainMethod.invoke(null, new Object[]{args2});
            } catch (IllegalAccessException e) {
                throw e;
            } catch (InvocationTargetException e) {
                if (e.getTargetException() != null) {
                    throw e.getTargetException();
                }
            }
        } catch (UnsupportedClassVersionError e) {
            System.err.println("schemagen requires JDK 6.0 or later. Please download it from http://www.oracle.com/technetwork/java/javase/downloads");
        }
    }
}

