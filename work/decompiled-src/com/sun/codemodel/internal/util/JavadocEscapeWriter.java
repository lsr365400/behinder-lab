/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal.util;

import java.io.FilterWriter;
import java.io.IOException;
import java.io.Writer;

public class JavadocEscapeWriter
extends FilterWriter {
    public JavadocEscapeWriter(Writer next) {
        super(next);
    }

    @Override
    public void write(int ch) throws IOException {
        if (ch == 60) {
            this.out.write("&lt;");
        } else if (ch == 38) {
            this.out.write("&amp;");
        } else {
            this.out.write(ch);
        }
    }

    @Override
    public void write(char[] buf, int off, int len) throws IOException {
        for (int i = 0; i < len; ++i) {
            this.write(buf[off + i]);
        }
    }

    @Override
    public void write(char[] buf) throws IOException {
        this.write(buf, 0, buf.length);
    }

    @Override
    public void write(String buf, int off, int len) throws IOException {
        this.write(buf.toCharArray(), off, len);
    }

    @Override
    public void write(String buf) throws IOException {
        this.write(buf.toCharArray(), 0, buf.length());
    }
}

