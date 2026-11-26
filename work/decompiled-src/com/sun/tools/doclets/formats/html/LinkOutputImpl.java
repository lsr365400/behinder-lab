/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.tools.doclets.internal.toolkit.util.links.LinkOutput;

public class LinkOutputImpl
implements LinkOutput {
    public StringBuilder output = new StringBuilder();

    @Override
    public void append(Object object) {
        this.output.append(object instanceof String ? (String)object : ((LinkOutputImpl)object).toString());
    }

    @Override
    public void insert(int n, Object object) {
        this.output.insert(n, object.toString());
    }

    public String toString() {
        return this.output.toString();
    }
}

