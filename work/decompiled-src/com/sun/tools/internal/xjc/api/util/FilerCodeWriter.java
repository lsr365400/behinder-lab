/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.api.util;

import com.sun.codemodel.internal.CodeWriter;
import com.sun.codemodel.internal.JPackage;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;
import javax.annotation.processing.Filer;
import javax.lang.model.element.Element;
import javax.tools.StandardLocation;

public final class FilerCodeWriter
extends CodeWriter {
    private final Filer filer;

    public FilerCodeWriter(Filer filer) {
        this.filer = filer;
    }

    @Override
    public OutputStream openBinary(JPackage pkg, String fileName) throws IOException {
        StandardLocation loc = fileName.endsWith(".java") ? StandardLocation.SOURCE_PATH : StandardLocation.CLASS_PATH;
        return this.filer.createResource(loc, pkg.name(), fileName, new Element[0]).openOutputStream();
    }

    @Override
    public Writer openSource(JPackage pkg, String fileName) throws IOException {
        String name = pkg.isUnnamed() ? fileName : pkg.name() + '.' + fileName;
        name = name.substring(0, name.length() - 5);
        return this.filer.createSourceFile(name, new Element[0]).openWriter();
    }

    @Override
    public void close() {
    }
}

