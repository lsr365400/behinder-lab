/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.util;

import com.sun.javadoc.Doc;
import com.sun.javadoc.SourcePosition;
import com.sun.javadoc.Tag;

public class TextTag
implements Tag {
    protected final String text;
    protected final String name = "Text";
    protected final Doc holder;

    public TextTag(Doc doc, String string) {
        this.holder = doc;
        this.text = string;
    }

    @Override
    public String name() {
        return "Text";
    }

    @Override
    public Doc holder() {
        return this.holder;
    }

    @Override
    public String kind() {
        return "Text";
    }

    @Override
    public String text() {
        return this.text;
    }

    @Override
    public String toString() {
        return "Text:" + this.text;
    }

    @Override
    public Tag[] inlineTags() {
        return new Tag[]{this};
    }

    @Override
    public Tag[] firstSentenceTags() {
        return new Tag[]{this};
    }

    @Override
    public SourcePosition position() {
        return this.holder.position();
    }
}

