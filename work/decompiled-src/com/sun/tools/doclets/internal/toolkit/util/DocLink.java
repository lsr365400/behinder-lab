/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.util;

import com.sun.tools.doclets.internal.toolkit.util.DocPath;

public class DocLink {
    final String path;
    final String query;
    final String fragment;

    public static DocLink fragment(String string) {
        return new DocLink((String)null, (String)null, string);
    }

    public DocLink(DocPath docPath) {
        this(docPath.getPath(), null, null);
    }

    public DocLink(DocPath docPath, String string, String string2) {
        this(docPath.getPath(), string, string2);
    }

    public DocLink(String string, String string2, String string3) {
        this.path = string;
        this.query = string2;
        this.fragment = string3;
    }

    public String toString() {
        if (this.path != null && DocLink.isEmpty(this.query) && DocLink.isEmpty(this.fragment)) {
            return this.path;
        }
        StringBuilder stringBuilder = new StringBuilder();
        if (this.path != null) {
            stringBuilder.append(this.path);
        }
        if (!DocLink.isEmpty(this.query)) {
            stringBuilder.append("?").append(this.query);
        }
        if (!DocLink.isEmpty(this.fragment)) {
            stringBuilder.append("#").append(this.fragment);
        }
        return stringBuilder.toString();
    }

    private static boolean isEmpty(String string) {
        return string == null || string.isEmpty();
    }
}

