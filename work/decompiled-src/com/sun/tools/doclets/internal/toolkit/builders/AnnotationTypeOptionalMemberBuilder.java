/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.builders;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.MemberDoc;
import com.sun.tools.doclets.internal.toolkit.AnnotationTypeOptionalMemberWriter;
import com.sun.tools.doclets.internal.toolkit.AnnotationTypeRequiredMemberWriter;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.builders.AbstractBuilder;
import com.sun.tools.doclets.internal.toolkit.builders.AnnotationTypeRequiredMemberBuilder;
import com.sun.tools.doclets.internal.toolkit.builders.XMLNode;

public class AnnotationTypeOptionalMemberBuilder
extends AnnotationTypeRequiredMemberBuilder {
    private AnnotationTypeOptionalMemberBuilder(AbstractBuilder.Context context, ClassDoc classDoc, AnnotationTypeOptionalMemberWriter annotationTypeOptionalMemberWriter) {
        super(context, classDoc, annotationTypeOptionalMemberWriter, 6);
    }

    public static AnnotationTypeOptionalMemberBuilder getInstance(AbstractBuilder.Context context, ClassDoc classDoc, AnnotationTypeOptionalMemberWriter annotationTypeOptionalMemberWriter) {
        return new AnnotationTypeOptionalMemberBuilder(context, classDoc, annotationTypeOptionalMemberWriter);
    }

    @Override
    public String getName() {
        return "AnnotationTypeOptionalMemberDetails";
    }

    public void buildAnnotationTypeOptionalMember(XMLNode xMLNode, Content content) {
        this.buildAnnotationTypeMember(xMLNode, content);
    }

    public void buildDefaultValueInfo(XMLNode xMLNode, Content content) {
        ((AnnotationTypeOptionalMemberWriter)this.writer).addDefaultValueInfo((MemberDoc)this.members.get(this.currentMemberIndex), content);
    }

    @Override
    public AnnotationTypeRequiredMemberWriter getWriter() {
        return this.writer;
    }
}

