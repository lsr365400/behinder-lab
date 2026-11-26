/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal.fmt;

import com.sun.codemodel.internal.JResourceFile;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Properties;

public class JPropertyFile
extends JResourceFile {
    private final Properties data = new Properties();

    public JPropertyFile(String name) {
        super(name);
    }

    public void add(String key, String value) {
        this.data.put(key, value);
    }

    @Override
    public void build(OutputStream out) throws IOException {
        this.data.store(out, null);
    }
}

