/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.Doc;
import com.sun.javadoc.SourcePosition;
import com.sun.javadoc.Tag;
import com.sun.tools.javadoc.Comment;
import com.sun.tools.javadoc.DocEnv;
import com.sun.tools.javadoc.DocImpl;

class TagImpl
implements Tag {
    protected final String text;
    protected final String name;
    protected final DocImpl holder;
    private Tag[] firstSentence;
    private Tag[] inlineTags;

    TagImpl(DocImpl docImpl, String string, String string2) {
        this.holder = docImpl;
        this.name = string;
        this.text = string2;
    }

    @Override
    public String name() {
        return this.name;
    }

    @Override
    public Doc holder() {
        return this.holder;
    }

    @Override
    public String kind() {
        return this.name;
    }

    @Override
    public String text() {
        return this.text;
    }

    DocEnv docenv() {
        return this.holder.env;
    }

    String[] divideAtWhite() {
        String[] stringArray = new String[2];
        int n = this.text.length();
        stringArray[0] = this.text;
        stringArray[1] = "";
        block0: for (int i = 0; i < n; ++i) {
            char c = this.text.charAt(i);
            if (!Character.isWhitespace(c)) continue;
            stringArray[0] = this.text.substring(0, i);
            while (i < n) {
                c = this.text.charAt(i);
                if (!Character.isWhitespace(c)) {
                    stringArray[1] = this.text.substring(i, n);
                    break block0;
                }
                ++i;
            }
            break;
        }
        return stringArray;
    }

    @Override
    public String toString() {
        return this.name + ":" + this.text;
    }

    @Override
    public Tag[] inlineTags() {
        if (this.inlineTags == null) {
            this.inlineTags = Comment.getInlineTags(this.holder, this.text);
        }
        return this.inlineTags;
    }

    @Override
    public Tag[] firstSentenceTags() {
        if (this.firstSentence == null) {
            this.inlineTags();
            try {
                this.docenv().setSilent(true);
                this.firstSentence = Comment.firstSentenceTags(this.holder, this.text);
            } finally {
                this.docenv().setSilent(false);
            }
        }
        return this.firstSentence;
    }

    @Override
    public SourcePosition position() {
        return this.holder.position();
    }
}

