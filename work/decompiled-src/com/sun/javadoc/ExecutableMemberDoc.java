/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.MemberDoc;
import com.sun.javadoc.ParamTag;
import com.sun.javadoc.Parameter;
import com.sun.javadoc.ThrowsTag;
import com.sun.javadoc.Type;
import com.sun.javadoc.TypeVariable;

public interface ExecutableMemberDoc
extends MemberDoc {
    public ClassDoc[] thrownExceptions();

    public Type[] thrownExceptionTypes();

    public boolean isNative();

    public boolean isSynchronized();

    public boolean isVarArgs();

    public Parameter[] parameters();

    public Type receiverType();

    public ThrowsTag[] throwsTags();

    public ParamTag[] paramTags();

    public ParamTag[] typeParamTags();

    public String signature();

    public String flatSignature();

    public TypeVariable[] typeParameters();
}

