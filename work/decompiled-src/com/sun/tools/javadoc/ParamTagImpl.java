/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.ParamTag;
import com.sun.javadoc.Tag;
import com.sun.tools.javadoc.Comment;
import com.sun.tools.javadoc.DocImpl;
import com.sun.tools.javadoc.TagImpl;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class ParamTagImpl
extends TagImpl
implements ParamTag {
    private static final Pattern typeParamRE = Pattern.compile("<([^<>]+)>");
    private final String parameterName;
    private final String parameterComment;
    private final boolean isTypeParameter;
    private Tag[] inlineTags;

    ParamTagImpl(DocImpl docImpl, String string, String string2) {
        super(docImpl, string, string2);
        String[] stringArray = this.divideAtWhite();
        Matcher matcher = typeParamRE.matcher(stringArray[0]);
        this.isTypeParameter = matcher.matches();
        this.parameterName = this.isTypeParameter ? matcher.group(1) : stringArray[0];
        this.parameterComment = stringArray[1];
    }

    @Override
    public String parameterName() {
        return this.parameterName;
    }

    @Override
    public String parameterComment() {
        return this.parameterComment;
    }

    @Override
    public String kind() {
        return "@param";
    }

    @Override
    public boolean isTypeParameter() {
        return this.isTypeParameter;
    }

    @Override
    public String toString() {
        return this.name + ":" + this.text;
    }

    @Override
    public Tag[] inlineTags() {
        if (this.inlineTags == null) {
            this.inlineTags = Comment.getInlineTags(this.holder, this.parameterComment);
        }
        return this.inlineTags;
    }
}

