/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc.api;

import com.sun.tools.javac.util.ClientCodeException;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javadoc.Start;
import java.util.Collections;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.tools.DocumentationTool;
import javax.tools.JavaFileObject;

public class JavadocTaskImpl
implements DocumentationTool.DocumentationTask {
    private final AtomicBoolean used = new AtomicBoolean();
    private final Context context;
    private Class<?> docletClass;
    private Iterable<String> options;
    private Iterable<? extends JavaFileObject> fileObjects;
    private Locale locale;

    public JavadocTaskImpl(Context context, Class<?> clazz, Iterable<String> iterable, Iterable<? extends JavaFileObject> iterable2) {
        this.context = context;
        this.docletClass = clazz;
        this.options = iterable == null ? Collections.emptySet() : JavadocTaskImpl.nullCheck(iterable);
        this.fileObjects = iterable2 == null ? Collections.emptySet() : JavadocTaskImpl.nullCheck(iterable2);
        this.setLocale(Locale.getDefault());
    }

    @Override
    public void setLocale(Locale locale) {
        if (this.used.get()) {
            throw new IllegalStateException();
        }
        this.locale = locale;
    }

    @Override
    public Boolean call() {
        if (!this.used.getAndSet(true)) {
            this.initContext();
            Start start = new Start(this.context);
            try {
                return start.begin(this.docletClass, this.options, this.fileObjects);
            } catch (ClientCodeException clientCodeException) {
                throw new RuntimeException(clientCodeException.getCause());
            }
        }
        throw new IllegalStateException("multiple calls to method 'call'");
    }

    private void initContext() {
        this.context.put(Locale.class, this.locale);
    }

    private static <T> Iterable<T> nullCheck(Iterable<T> iterable) {
        for (T t2 : iterable) {
            if (t2 != null) continue;
            throw new NullPointerException();
        }
        return iterable;
    }
}

