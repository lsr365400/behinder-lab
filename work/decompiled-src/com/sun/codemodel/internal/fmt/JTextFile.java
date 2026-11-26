/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal.fmt;

import com.sun.codemodel.internal.JResourceFile;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;

public class JTextFile
extends JResourceFile {
    private String contents = null;

    public JTextFile(String name) {
        super(name);
    }

    public void setContents(String _contents) {
        this.contents = _contents;
    }

    @Override
    public void build(OutputStream out) throws IOException {
        OutputStreamWriter w = new OutputStreamWriter(out);
        w.write(this.contents);
        ((Writer)w).close();
    }
}

