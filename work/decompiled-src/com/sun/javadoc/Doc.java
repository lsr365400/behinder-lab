/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.SeeTag;
import com.sun.javadoc.SourcePosition;
import com.sun.javadoc.Tag;

public interface Doc
extends Comparable<Object> {
    public String commentText();

    public Tag[] tags();

    public Tag[] tags(String var1);

    public SeeTag[] seeTags();

    public Tag[] inlineTags();

    public Tag[] firstSentenceTags();

    public String getRawCommentText();

    public void setRawCommentText(String var1);

    public String name();

    @Override
    public int compareTo(Object var1);

    public boolean isField();

    public boolean isEnumConstant();

    public boolean isConstructor();

    public boolean isMethod();

    public boolean isAnnotationTypeElement();

    public boolean isInterface();

    public boolean isException();

    public boolean isError();

    public boolean isEnum();

    public boolean isAnnotationType();

    public boolean isOrdinaryClass();

    public boolean isClass();

    public boolean isIncluded();

    public SourcePosition position();
}

