/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit;

import com.sun.javadoc.MemberDoc;
import com.sun.tools.doclets.internal.toolkit.AnnotationTypeRequiredMemberWriter;
import com.sun.tools.doclets.internal.toolkit.Content;

public interface AnnotationTypeOptionalMemberWriter
extends AnnotationTypeRequiredMemberWriter {
    public void addDefaultValueInfo(MemberDoc var1, Content var2);
}

