/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.Doc;
import com.sun.javadoc.SourcePosition;

public interface Tag {
    public String name();

    public Doc holder();

    public String kind();

    public String text();

    public String toString();

    public Tag[] inlineTags();

    public Tag[] firstSentenceTags();

    public SourcePosition position();
}

