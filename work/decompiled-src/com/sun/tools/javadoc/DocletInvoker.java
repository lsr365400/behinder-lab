/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.DocErrorReporter;
import com.sun.javadoc.LanguageVersion;
import com.sun.javadoc.RootDoc;
import com.sun.tools.javac.file.Locations;
import com.sun.tools.javac.util.ClientCodeException;
import com.sun.tools.javac.util.List;
import com.sun.tools.javadoc.Messager;
import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLClassLoader;
import javax.tools.DocumentationTool;
import javax.tools.JavaFileManager;

public class DocletInvoker {
    private final Class<?> docletClass;
    private final String docletClassName;
    private final ClassLoader appClassLoader;
    private final Messager messager;
    private final boolean apiMode;

    private String appendPath(String string, String string2) {
        if (string == null || string.length() == 0) {
            return string2 == null ? "." : string2;
        }
        if (string2 == null || string2.length() == 0) {
            return string;
        }
        return string + File.pathSeparator + string2;
    }

    public DocletInvoker(Messager messager, Class<?> clazz, boolean bl) {
        this.messager = messager;
        this.docletClass = clazz;
        this.docletClassName = clazz.getName();
        this.appClassLoader = null;
        this.apiMode = bl;
    }

    public DocletInvoker(Messager messager, JavaFileManager javaFileManager, String string, String string2, ClassLoader classLoader, boolean bl) {
        Object object;
        this.messager = messager;
        this.docletClassName = string;
        this.apiMode = bl;
        if (javaFileManager != null && javaFileManager.hasLocation(DocumentationTool.Location.DOCLET_PATH)) {
            this.appClassLoader = javaFileManager.getClassLoader(DocumentationTool.Location.DOCLET_PATH);
        } else {
            object = null;
            object = this.appendPath(System.getProperty("env.class.path"), (String)object);
            object = this.appendPath(System.getProperty("java.class.path"), (String)object);
            object = this.appendPath(string2, (String)object);
            URL[] uRLArray = Locations.pathToURLs((String)object);
            this.appClassLoader = classLoader == null ? new URLClassLoader(uRLArray, this.getDelegationClassLoader(string)) : new URLClassLoader(uRLArray, classLoader);
        }
        object = null;
        try {
            object = this.appClassLoader.loadClass(string);
        } catch (ClassNotFoundException classNotFoundException) {
            messager.error(Messager.NOPOS, "main.doclet_class_not_found", string);
            messager.exit();
        }
        this.docletClass = object;
    }

    private ClassLoader getDelegationClassLoader(String string) {
        ClassLoader classLoader;
        block12: {
            classLoader = Thread.currentThread().getContextClassLoader();
            ClassLoader classLoader2 = ClassLoader.getSystemClassLoader();
            if (classLoader2 == null) {
                return classLoader;
            }
            if (classLoader == null) {
                return classLoader2;
            }
            try {
                classLoader2.loadClass(string);
                try {
                    classLoader.loadClass(string);
                } catch (ClassNotFoundException classNotFoundException) {
                    return classLoader2;
                }
            } catch (ClassNotFoundException classNotFoundException) {
                // empty catch block
            }
            try {
                if (this.getClass() != classLoader2.loadClass(this.getClass().getName())) break block12;
                try {
                    if (this.getClass() != classLoader.loadClass(this.getClass().getName())) {
                        return classLoader2;
                    }
                } catch (ClassNotFoundException classNotFoundException) {
                    return classLoader2;
                }
            } catch (ClassNotFoundException classNotFoundException) {
                // empty catch block
            }
        }
        return classLoader;
    }

    public boolean start(RootDoc rootDoc) {
        Object object;
        String string = "start";
        Class[] classArray = new Class[]{RootDoc.class};
        Object[] objectArray = new Object[]{rootDoc};
        try {
            object = this.invoke(string, null, classArray, objectArray);
        } catch (DocletInvokeException docletInvokeException) {
            return false;
        }
        if (object instanceof Boolean) {
            return (Boolean)object;
        }
        this.messager.error(Messager.NOPOS, "main.must_return_boolean", this.docletClassName, string);
        return false;
    }

    public int optionLength(String string) {
        Object object;
        String string2 = "optionLength";
        Class[] classArray = new Class[]{String.class};
        Object[] objectArray = new Object[]{string};
        try {
            object = this.invoke(string2, new Integer(0), classArray, objectArray);
        } catch (DocletInvokeException docletInvokeException) {
            return -1;
        }
        if (object instanceof Integer) {
            return (Integer)object;
        }
        this.messager.error(Messager.NOPOS, "main.must_return_int", this.docletClassName, string2);
        return -1;
    }

    public boolean validOptions(List<String[]> list) {
        Object object;
        String[][] stringArray = (String[][])list.toArray((T[])new String[list.length()][]);
        String string = "validOptions";
        Messager messager = this.messager;
        Class[] classArray = new Class[]{String[][].class, DocErrorReporter.class};
        Object[] objectArray = new Object[]{stringArray, messager};
        try {
            object = this.invoke(string, Boolean.TRUE, classArray, objectArray);
        } catch (DocletInvokeException docletInvokeException) {
            return false;
        }
        if (object instanceof Boolean) {
            return (Boolean)object;
        }
        this.messager.error(Messager.NOPOS, "main.must_return_boolean", this.docletClassName, string);
        return false;
    }

    public LanguageVersion languageVersion() {
        try {
            Object object;
            String string = "languageVersion";
            Class[] classArray = new Class[]{};
            Object[] objectArray = new Object[]{};
            try {
                object = this.invoke(string, (Object)LanguageVersion.JAVA_1_1, classArray, objectArray);
            } catch (DocletInvokeException docletInvokeException) {
                return LanguageVersion.JAVA_1_1;
            }
            if (object instanceof LanguageVersion) {
                return (LanguageVersion)((Object)object);
            }
            this.messager.error(Messager.NOPOS, "main.must_return_languageversion", this.docletClassName, string);
            return LanguageVersion.JAVA_1_1;
        } catch (NoClassDefFoundError noClassDefFoundError) {
            return null;
        }
    }

    private Object invoke(String string, Object object, Class<?>[] classArray, Object[] objectArray) throws DocletInvokeException {
        Method method;
        try {
            method = this.docletClass.getMethod(string, classArray);
        } catch (NoSuchMethodException noSuchMethodException) {
            if (object == null) {
                this.messager.error(Messager.NOPOS, "main.doclet_method_not_found", this.docletClassName, string);
                throw new DocletInvokeException();
            }
            return object;
        } catch (SecurityException securityException) {
            this.messager.error(Messager.NOPOS, "main.doclet_method_not_accessible", this.docletClassName, string);
            throw new DocletInvokeException();
        }
        if (!Modifier.isStatic(method.getModifiers())) {
            this.messager.error(Messager.NOPOS, "main.doclet_method_must_be_static", this.docletClassName, string);
            throw new DocletInvokeException();
        }
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        try {
            if (this.appClassLoader != null) {
                Thread.currentThread().setContextClassLoader(this.appClassLoader);
            }
            Object object2 = method.invoke(null, objectArray);
            return object2;
        } catch (IllegalArgumentException illegalArgumentException) {
            this.messager.error(Messager.NOPOS, "main.internal_error_exception_thrown", this.docletClassName, string, illegalArgumentException.toString());
            throw new DocletInvokeException();
        } catch (IllegalAccessException illegalAccessException) {
            this.messager.error(Messager.NOPOS, "main.doclet_method_not_accessible", this.docletClassName, string);
            throw new DocletInvokeException();
        } catch (NullPointerException nullPointerException) {
            this.messager.error(Messager.NOPOS, "main.internal_error_exception_thrown", this.docletClassName, string, nullPointerException.toString());
            throw new DocletInvokeException();
        } catch (InvocationTargetException invocationTargetException) {
            Throwable throwable = invocationTargetException.getTargetException();
            if (this.apiMode) {
                throw new ClientCodeException(throwable);
            }
            if (throwable instanceof OutOfMemoryError) {
                this.messager.error(Messager.NOPOS, "main.out.of.memory", new Object[0]);
            } else {
                this.messager.error(Messager.NOPOS, "main.exception_thrown", this.docletClassName, string, invocationTargetException.toString());
                invocationTargetException.getTargetException().printStackTrace();
            }
            throw new DocletInvokeException();
        } finally {
            Thread.currentThread().setContextClassLoader(classLoader);
        }
    }

    private static class DocletInvokeException
    extends Exception {
        private static final long serialVersionUID = 0L;

        private DocletInvokeException() {
        }
    }
}

