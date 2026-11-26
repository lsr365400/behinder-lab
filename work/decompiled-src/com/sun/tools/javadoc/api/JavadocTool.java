/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc.api;

import com.sun.tools.javac.api.ClientCodeWrapper;
import com.sun.tools.javac.file.JavacFileManager;
import com.sun.tools.javac.util.ClientCodeException;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.Log;
import com.sun.tools.javadoc.Main;
import com.sun.tools.javadoc.ToolOption;
import com.sun.tools.javadoc.api.JavadocTaskImpl;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import javax.lang.model.SourceVersion;
import javax.tools.DiagnosticListener;
import javax.tools.DocumentationTool;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;

public class JavadocTool
implements DocumentationTool {
    @Override
    public DocumentationTool.DocumentationTask getTask(Writer writer, JavaFileManager javaFileManager, DiagnosticListener<? super JavaFileObject> diagnosticListener, Class<?> clazz, Iterable<String> iterable, Iterable<? extends JavaFileObject> iterable2) {
        Context context = new Context();
        return this.getTask(writer, javaFileManager, diagnosticListener, clazz, iterable, iterable2, context);
    }

    public DocumentationTool.DocumentationTask getTask(Writer writer, JavaFileManager javaFileManager, DiagnosticListener<? super JavaFileObject> diagnosticListener, Class<?> clazz, Iterable<String> iterable, Iterable<? extends JavaFileObject> iterable2, Context context) {
        try {
            ClientCodeWrapper clientCodeWrapper = ClientCodeWrapper.instance(context);
            if (iterable != null) {
                for (String object : iterable) {
                    object.getClass();
                }
            }
            if (iterable2 != null) {
                iterable2 = clientCodeWrapper.wrapJavaFileObjects(iterable2);
                for (JavaFileObject javaFileObject : iterable2) {
                    if (javaFileObject.getKind() == JavaFileObject.Kind.SOURCE) continue;
                    throw new IllegalArgumentException("All compilation units must be of SOURCE kind");
                }
            }
            if (diagnosticListener != null) {
                context.put(DiagnosticListener.class, clientCodeWrapper.wrap(diagnosticListener));
            }
            if (writer == null) {
                context.put(Log.outKey, new PrintWriter(System.err, true));
            } else if (writer instanceof PrintWriter) {
                context.put(Log.outKey, (PrintWriter)writer);
            } else {
                context.put(Log.outKey, new PrintWriter(writer, true));
            }
            if (javaFileManager == null) {
                javaFileManager = this.getStandardFileManager(diagnosticListener, null, null);
            }
            javaFileManager = clientCodeWrapper.wrap(javaFileManager);
            context.put(JavaFileManager.class, javaFileManager);
            return new JavadocTaskImpl(context, clazz, iterable, iterable2);
        } catch (ClientCodeException clientCodeException) {
            throw new RuntimeException(clientCodeException.getCause());
        }
    }

    @Override
    public StandardJavaFileManager getStandardFileManager(DiagnosticListener<? super JavaFileObject> diagnosticListener, Locale locale, Charset charset) {
        Context context = new Context();
        context.put(Locale.class, locale);
        if (diagnosticListener != null) {
            context.put(DiagnosticListener.class, diagnosticListener);
        }
        PrintWriter printWriter = charset == null ? new PrintWriter(System.err, true) : new PrintWriter(new OutputStreamWriter((OutputStream)System.err, charset), true);
        context.put(Log.outKey, printWriter);
        return new JavacFileManager(context, true, charset);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public int run(InputStream inputStream2, OutputStream outputStream2, OutputStream outputStream3, String ... stringArray) {
        PrintWriter printWriter = new PrintWriter(outputStream3 == null ? System.err : outputStream3, true);
        PrintWriter printWriter2 = new PrintWriter(outputStream2 == null ? System.out : outputStream2);
        try {
            String string = "com.sun.tools.doclets.standard.Standard";
            ClassLoader classLoader = this.getClass().getClassLoader();
            int n = Main.execute("javadoc", printWriter, printWriter, printWriter2, string, classLoader, stringArray);
            return n;
        } finally {
            printWriter.flush();
            printWriter2.flush();
        }
    }

    @Override
    public Set<SourceVersion> getSourceVersions() {
        return Collections.unmodifiableSet(EnumSet.range(SourceVersion.RELEASE_3, SourceVersion.latest()));
    }

    @Override
    public int isSupportedOption(String string) {
        if (string == null) {
            throw new NullPointerException();
        }
        for (ToolOption toolOption : ToolOption.values()) {
            if (!toolOption.opt.equals(string)) continue;
            return toolOption.hasArg ? 1 : 0;
        }
        return -1;
    }
}

