/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.api;

import com.sun.source.util.JavacTask;
import com.sun.tools.javac.Main;
import com.sun.tools.javac.api.ClientCodeWrapper;
import com.sun.tools.javac.api.JavacTaskImpl;
import com.sun.tools.javac.file.JavacFileManager;
import com.sun.tools.javac.main.Option;
import com.sun.tools.javac.main.OptionHelper;
import com.sun.tools.javac.util.ClientCodeException;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.Log;
import com.sun.tools.javac.util.Options;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;
import javax.lang.model.SourceVersion;
import javax.tools.DiagnosticListener;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;

public final class JavacTool
implements JavaCompiler {
    @Deprecated
    public JavacTool() {
    }

    public static JavacTool create() {
        return new JavacTool();
    }

    @Override
    public JavacFileManager getStandardFileManager(DiagnosticListener<? super JavaFileObject> diagnosticListener, Locale locale, Charset charset) {
        Context context = new Context();
        context.put(Locale.class, locale);
        if (diagnosticListener != null) {
            context.put(DiagnosticListener.class, diagnosticListener);
        }
        PrintWriter printWriter = charset == null ? new PrintWriter(System.err, true) : new PrintWriter(new OutputStreamWriter((OutputStream)System.err, charset), true);
        context.put(Log.outKey, printWriter);
        return new JavacFileManager(context, true, charset);
    }

    @Override
    public JavacTask getTask(Writer writer, JavaFileManager javaFileManager, DiagnosticListener<? super JavaFileObject> diagnosticListener, Iterable<String> iterable, Iterable<String> iterable2, Iterable<? extends JavaFileObject> iterable3) {
        Context context = new Context();
        return this.getTask(writer, javaFileManager, diagnosticListener, iterable, iterable2, iterable3, context);
    }

    public JavacTask getTask(Writer writer, JavaFileManager javaFileManager, DiagnosticListener<? super JavaFileObject> diagnosticListener, Iterable<String> iterable, Iterable<String> iterable2, Iterable<? extends JavaFileObject> iterable3, Context context) {
        try {
            ClientCodeWrapper clientCodeWrapper = ClientCodeWrapper.instance(context);
            if (iterable != null) {
                for (String object : iterable) {
                    object.getClass();
                }
            }
            if (iterable2 != null) {
                for (String string : iterable2) {
                    if (SourceVersion.isName(string)) continue;
                    throw new IllegalArgumentException("Not a valid class name: " + string);
                }
            }
            if (iterable3 != null) {
                iterable3 = clientCodeWrapper.wrapJavaFileObjects(iterable3);
                for (JavaFileObject javaFileObject : iterable3) {
                    if (javaFileObject.getKind() == JavaFileObject.Kind.SOURCE) continue;
                    String string = "Compilation unit is not of SOURCE kind: \"" + javaFileObject.getName() + "\"";
                    throw new IllegalArgumentException(string);
                }
            }
            if (diagnosticListener != null) {
                context.put(DiagnosticListener.class, clientCodeWrapper.wrap(diagnosticListener));
            }
            if (writer == null) {
                context.put(Log.outKey, new PrintWriter(System.err, true));
            } else {
                context.put(Log.outKey, new PrintWriter(writer, true));
            }
            if (javaFileManager == null) {
                javaFileManager = this.getStandardFileManager((DiagnosticListener)diagnosticListener, (Locale)null, (Charset)null);
            }
            javaFileManager = clientCodeWrapper.wrap(javaFileManager);
            context.put(JavaFileManager.class, javaFileManager);
            JavacTool.processOptions(context, javaFileManager, iterable);
            com.sun.tools.javac.main.Main main = new com.sun.tools.javac.main.Main("javacTask", context.get(Log.outKey));
            return new JavacTaskImpl(main, iterable, context, iterable2, iterable3);
        } catch (ClientCodeException clientCodeException) {
            throw new RuntimeException(clientCodeException.getCause());
        }
    }

    public static void processOptions(Context context, JavaFileManager javaFileManager, Iterable<String> iterable) {
        if (iterable == null) {
            return;
        }
        final Options options = Options.instance(context);
        Log log = Log.instance(context);
        Option[] optionArray = Option.getJavacToolOptions().toArray(new Option[0]);
        OptionHelper.GrumpyHelper grumpyHelper = new OptionHelper.GrumpyHelper(log){

            @Override
            public String get(Option option) {
                return options.get(option.getText());
            }

            @Override
            public void put(String string, String string2) {
                options.put(string, string2);
            }

            @Override
            public void remove(String string) {
                options.remove(string);
            }
        };
        Iterator<String> iterator2 = iterable.iterator();
        while (iterator2.hasNext()) {
            Object object;
            int n;
            String string = iterator2.next();
            for (n = 0; n < optionArray.length && !optionArray[n].matches(string); ++n) {
            }
            if (n == optionArray.length) {
                if (javaFileManager.handleOption(string, iterator2)) continue;
                object = log.localize(Log.PrefixKind.JAVAC, "err.invalid.flag", string);
                throw new IllegalArgumentException((String)object);
            }
            object = optionArray[n];
            if (object.hasArg()) {
                String string2;
                if (!iterator2.hasNext()) {
                    string2 = log.localize(Log.PrefixKind.JAVAC, "err.req.arg", string);
                    throw new IllegalArgumentException(string2);
                }
                string2 = iterator2.next();
                if (!object.process(grumpyHelper, string, string2)) continue;
                throw new IllegalArgumentException(string + " " + string2);
            }
            if (!object.process(grumpyHelper, string)) continue;
            throw new IllegalArgumentException(string);
        }
        options.notifyListeners();
    }

    @Override
    public int run(InputStream inputStream2, OutputStream outputStream2, OutputStream outputStream3, String ... stringArray) {
        if (outputStream3 == null) {
            outputStream3 = System.err;
        }
        for (String string : stringArray) {
            string.getClass();
        }
        return Main.compile(stringArray, new PrintWriter(outputStream3, true));
    }

    @Override
    public Set<SourceVersion> getSourceVersions() {
        return Collections.unmodifiableSet(EnumSet.range(SourceVersion.RELEASE_3, SourceVersion.latest()));
    }

    @Override
    public int isSupportedOption(String string) {
        Set<Option> set = Option.getJavacToolOptions();
        for (Option option : set) {
            if (!option.matches(string)) continue;
            return option.hasArg() ? 1 : 0;
        }
        return -1;
    }
}

