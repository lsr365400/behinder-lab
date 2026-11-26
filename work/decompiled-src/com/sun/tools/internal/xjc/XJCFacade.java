/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc;

import com.sun.tools.internal.xjc.ClassLoaderBuilder;
import com.sun.tools.internal.xjc.SecureLoader;
import java.io.Closeable;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URLClassLoader;

public class XJCFacade {
    private static final String JDK6_REQUIRED = "XJC requires JDK 6.0 or later. Please download it from http://www.oracle.com/technetwork/java/javase/downloads";

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void main(String[] args2) throws Throwable {
        ClassLoader cl;
        ClassLoader oldContextCl;
        block25: {
            String v = "2.0";
            for (int i = 0; i < args2.length; ++i) {
                if (!args2[i].equals("-source") || i + 1 >= args2.length) continue;
                v = XJCFacade.parseVersion(args2[i + 1]);
            }
            oldContextCl = SecureLoader.getContextClassLoader();
            try {
                cl = ClassLoaderBuilder.createProtectiveClassLoader(SecureLoader.getClassClassLoader(XJCFacade.class), v);
                SecureLoader.setContextClassLoader(cl);
                Class<?> driver = cl.loadClass("com.sun.tools.internal.xjc.Driver");
                Method mainMethod = driver.getDeclaredMethod("main", String[].class);
                try {
                    mainMethod.invoke(null, new Object[]{args2});
                } catch (InvocationTargetException e) {
                    if (e.getTargetException() == null) break block25;
                    throw e.getTargetException();
                }
            } catch (UnsupportedClassVersionError e) {
                try {
                    System.err.println(JDK6_REQUIRED);
                } catch (Throwable throwable) {
                    ClassLoader cl2 = SecureLoader.getContextClassLoader();
                    SecureLoader.setContextClassLoader(oldContextCl);
                    while (cl2 != null && !oldContextCl.equals(cl2)) {
                        if (cl2 instanceof Closeable) {
                            ((Closeable)((Object)cl2)).close();
                        } else if (cl2 instanceof URLClassLoader) {
                            try {
                                Class<?> clUtil = oldContextCl.loadClass("sun.misc.ClassLoaderUtil");
                                Method release = clUtil.getDeclaredMethod("releaseLoader", URLClassLoader.class);
                                release.invoke(null, cl2);
                            } catch (ClassNotFoundException ex) {
                                System.err.println(JDK6_REQUIRED);
                            }
                        }
                        cl2 = SecureLoader.getParentClassLoader(cl2);
                    }
                    throw throwable;
                }
                ClassLoader cl3 = SecureLoader.getContextClassLoader();
                SecureLoader.setContextClassLoader(oldContextCl);
                while (cl3 != null && !oldContextCl.equals(cl3)) {
                    if (cl3 instanceof Closeable) {
                        ((Closeable)((Object)cl3)).close();
                    } else if (cl3 instanceof URLClassLoader) {
                        try {
                            Class<?> clUtil = oldContextCl.loadClass("sun.misc.ClassLoaderUtil");
                            Method release = clUtil.getDeclaredMethod("releaseLoader", URLClassLoader.class);
                            release.invoke(null, cl3);
                        } catch (ClassNotFoundException ex) {
                            System.err.println(JDK6_REQUIRED);
                        }
                    }
                    cl3 = SecureLoader.getParentClassLoader(cl3);
                }
            }
        }
        cl = SecureLoader.getContextClassLoader();
        SecureLoader.setContextClassLoader(oldContextCl);
        while (cl != null && !oldContextCl.equals(cl)) {
            if (cl instanceof Closeable) {
                ((Closeable)((Object)cl)).close();
            } else if (cl instanceof URLClassLoader) {
                try {
                    Class<?> clUtil = oldContextCl.loadClass("sun.misc.ClassLoaderUtil");
                    Method release = clUtil.getDeclaredMethod("releaseLoader", URLClassLoader.class);
                    release.invoke(null, cl);
                } catch (ClassNotFoundException ex) {
                    System.err.println(JDK6_REQUIRED);
                }
            }
            cl = SecureLoader.getParentClassLoader(cl);
        }
    }

    public static String parseVersion(String version2) {
        return "2.0";
    }
}

