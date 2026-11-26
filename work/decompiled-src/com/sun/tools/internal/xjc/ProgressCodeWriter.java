/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc;

import com.sun.codemodel.internal.CodeWriter;
import com.sun.codemodel.internal.JPackage;
import com.sun.codemodel.internal.writer.FilterCodeWriter;
import com.sun.tools.internal.xjc.AbortException;
import com.sun.tools.internal.xjc.XJCListener;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;

final class ProgressCodeWriter
extends FilterCodeWriter {
    private int current;
    private final int totalFileCount;
    private final XJCListener progress;

    public ProgressCodeWriter(CodeWriter output, XJCListener progress, int totalFileCount) {
        super(output);
        this.progress = progress;
        this.totalFileCount = totalFileCount;
        if (progress == null) {
            throw new IllegalArgumentException();
        }
    }

    @Override
    public Writer openSource(JPackage pkg, String fileName) throws IOException {
        this.report(pkg, fileName);
        return super.openSource(pkg, fileName);
    }

    @Override
    public OutputStream openBinary(JPackage pkg, String fileName) throws IOException {
        this.report(pkg, fileName);
        return super.openBinary(pkg, fileName);
    }

    private void report(JPackage pkg, String fileName) {
        String name = pkg.name().replace('.', File.separatorChar);
        if (name.length() != 0) {
            name = name + File.separatorChar;
        }
        name = name + fileName;
        if (this.progress.isCanceled()) {
            throw new AbortException();
        }
        this.progress.generatedFile(name, this.current++, this.totalFileCount);
    }
}

