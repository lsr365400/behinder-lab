/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javah;

import com.sun.tools.javah.JavahTask;
import com.sun.tools.javah.NativeHeaderTool;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Writer;
import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import javax.lang.model.SourceVersion;
import javax.tools.DiagnosticListener;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;

public class JavahTool
implements NativeHeaderTool {
    @Override
    public NativeHeaderTool.NativeHeaderTask getTask(Writer writer, JavaFileManager javaFileManager, DiagnosticListener<? super JavaFileObject> diagnosticListener, Iterable<String> iterable, Iterable<String> iterable2) {
        return new JavahTask(writer, javaFileManager, diagnosticListener, iterable, iterable2);
    }

    @Override
    public StandardJavaFileManager getStandardFileManager(DiagnosticListener<? super JavaFileObject> diagnosticListener, Locale locale, Charset charset) {
        return JavahTask.getDefaultFileManager(diagnosticListener, null);
    }

    @Override
    public int run(InputStream inputStream2, OutputStream outputStream2, OutputStream outputStream3, String ... stringArray) {
        JavahTask javahTask = new JavahTask(JavahTask.getPrintWriterForStream(outputStream2), null, null, Arrays.asList(stringArray), null);
        return javahTask.run() ? 0 : 1;
    }

    @Override
    public Set<SourceVersion> getSourceVersions() {
        return EnumSet.allOf(SourceVersion.class);
    }

    @Override
    public int isSupportedOption(String string) {
        JavahTask.Option[] optionArray = JavahTask.recognizedOptions;
        for (int i = 0; i < optionArray.length; ++i) {
            if (!optionArray[i].matches(string)) continue;
            return optionArray[i].hasArg ? 1 : 0;
        }
        return -1;
    }
}

