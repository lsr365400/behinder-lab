/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javah;

import java.io.Writer;
import java.nio.charset.Charset;
import java.util.Locale;
import java.util.concurrent.Callable;
import javax.tools.DiagnosticListener;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;
import javax.tools.OptionChecker;
import javax.tools.StandardJavaFileManager;
import javax.tools.Tool;

public interface NativeHeaderTool
extends Tool,
OptionChecker {
    public NativeHeaderTask getTask(Writer var1, JavaFileManager var2, DiagnosticListener<? super JavaFileObject> var3, Iterable<String> var4, Iterable<String> var5);

    public StandardJavaFileManager getStandardFileManager(DiagnosticListener<? super JavaFileObject> var1, Locale var2, Charset var3);

    public static interface NativeHeaderTask
    extends Callable<Boolean> {
        public void setLocale(Locale var1);

        @Override
        public Boolean call();
    }
}

