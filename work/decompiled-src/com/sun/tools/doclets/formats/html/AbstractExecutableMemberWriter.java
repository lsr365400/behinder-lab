/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.AnnotatedType;
import com.sun.javadoc.AnnotationDesc;
import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.ExecutableMemberDoc;
import com.sun.javadoc.MemberDoc;
import com.sun.javadoc.MethodDoc;
import com.sun.javadoc.Parameter;
import com.sun.javadoc.ProgramElementDoc;
import com.sun.javadoc.Type;
import com.sun.tools.doclets.formats.html.AbstractMemberWriter;
import com.sun.tools.doclets.formats.html.LinkInfoImpl;
import com.sun.tools.doclets.formats.html.SubWriterHolderWriter;
import com.sun.tools.doclets.formats.html.markup.HtmlStyle;
import com.sun.tools.doclets.formats.html.markup.HtmlTree;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.util.DocletConstants;

public abstract class AbstractExecutableMemberWriter
extends AbstractMemberWriter {
    public AbstractExecutableMemberWriter(SubWriterHolderWriter subWriterHolderWriter, ClassDoc classDoc) {
        super(subWriterHolderWriter, classDoc);
    }

    public AbstractExecutableMemberWriter(SubWriterHolderWriter subWriterHolderWriter) {
        super(subWriterHolderWriter);
    }

    protected void addTypeParameters(ExecutableMemberDoc executableMemberDoc, Content content) {
        Content content2 = this.getTypeParameters(executableMemberDoc);
        if (!content2.isEmpty()) {
            content.addContent(content2);
            content.addContent(this.writer.getSpace());
        }
    }

    protected Content getTypeParameters(ExecutableMemberDoc executableMemberDoc) {
        LinkInfoImpl linkInfoImpl = new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.MEMBER_TYPE_PARAMS, executableMemberDoc);
        return this.writer.getTypeParameterLinks(linkInfoImpl);
    }

    @Override
    protected Content getDeprecatedLink(ProgramElementDoc programElementDoc) {
        ExecutableMemberDoc executableMemberDoc = (ExecutableMemberDoc)programElementDoc;
        return this.writer.getDocLink(LinkInfoImpl.Kind.MEMBER, executableMemberDoc, executableMemberDoc.qualifiedName() + executableMemberDoc.flatSignature());
    }

    @Override
    protected void addSummaryLink(LinkInfoImpl.Kind kind, ClassDoc classDoc, ProgramElementDoc programElementDoc, Content content) {
        ExecutableMemberDoc executableMemberDoc = (ExecutableMemberDoc)programElementDoc;
        String string = executableMemberDoc.name();
        HtmlTree htmlTree = HtmlTree.SPAN(HtmlStyle.memberNameLink, this.writer.getDocLink(kind, classDoc, (MemberDoc)executableMemberDoc, string, false));
        HtmlTree htmlTree2 = HtmlTree.CODE(htmlTree);
        this.addParameters(executableMemberDoc, false, htmlTree2, string.length() - 1);
        content.addContent(htmlTree2);
    }

    @Override
    protected void addInheritedSummaryLink(ClassDoc classDoc, ProgramElementDoc programElementDoc, Content content) {
        content.addContent(this.writer.getDocLink(LinkInfoImpl.Kind.MEMBER, classDoc, (MemberDoc)programElementDoc, programElementDoc.name(), false));
    }

    protected void addParam(ExecutableMemberDoc executableMemberDoc, Parameter parameter, boolean bl, Content content) {
        if (parameter.type() != null) {
            Content content2 = this.writer.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.EXECUTABLE_MEMBER_PARAM, parameter.type()).varargs(bl));
            content.addContent(content2);
        }
        if (parameter.name().length() > 0) {
            content.addContent(this.writer.getSpace());
            content.addContent(parameter.name());
        }
    }

    protected void addReceiverAnnotations(ExecutableMemberDoc executableMemberDoc, Type type, AnnotationDesc[] annotationDescArray, Content content) {
        this.writer.addReceiverAnnotationInfo(executableMemberDoc, annotationDescArray, content);
        content.addContent(this.writer.getSpace());
        content.addContent(type.typeName());
        LinkInfoImpl linkInfoImpl = new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.CLASS_SIGNATURE, type);
        content.addContent(this.writer.getTypeParameterLinks(linkInfoImpl));
        content.addContent(this.writer.getSpace());
        content.addContent("this");
    }

    protected void addParameters(ExecutableMemberDoc executableMemberDoc, Content content, int n) {
        this.addParameters(executableMemberDoc, true, content, n);
    }

    protected void addParameters(ExecutableMemberDoc executableMemberDoc, boolean bl, Content content, int n) {
        boolean bl2;
        AnnotationDesc[] annotationDescArray;
        content.addContent("(");
        String string = "";
        Parameter[] parameterArray = executableMemberDoc.parameters();
        String string2 = this.makeSpace(n + 1);
        Type type = executableMemberDoc.receiverType();
        if (bl && type instanceof AnnotatedType && (annotationDescArray = type.asAnnotatedType().annotations()).length > 0) {
            this.addReceiverAnnotations(executableMemberDoc, type, annotationDescArray, content);
            string = "," + DocletConstants.NL + string2;
        }
        for (int i = 0; i < parameterArray.length; ++i) {
            content.addContent(string);
            Parameter parameter = parameterArray[i];
            if (parameter.name().startsWith("this$")) continue;
            if (bl && (bl2 = this.writer.addAnnotationInfo(string2.length(), executableMemberDoc, parameter, content))) {
                content.addContent(DocletConstants.NL);
                content.addContent(string2);
            }
            this.addParam(executableMemberDoc, parameter, i == parameterArray.length - 1 && executableMemberDoc.isVarArgs(), content);
            break;
        }
        for (int i = i + 1; i < parameterArray.length; ++i) {
            content.addContent(",");
            content.addContent(DocletConstants.NL);
            content.addContent(string2);
            if (bl && (bl2 = this.writer.addAnnotationInfo(string2.length(), executableMemberDoc, parameterArray[i], content))) {
                content.addContent(DocletConstants.NL);
                content.addContent(string2);
            }
            this.addParam(executableMemberDoc, parameterArray[i], i == parameterArray.length - 1 && executableMemberDoc.isVarArgs(), content);
        }
        content.addContent(")");
    }

    protected void addExceptions(ExecutableMemberDoc executableMemberDoc, Content content, int n) {
        Type[] typeArray = executableMemberDoc.thrownExceptionTypes();
        if (typeArray.length > 0) {
            LinkInfoImpl linkInfoImpl = new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.MEMBER, executableMemberDoc);
            String string = this.makeSpace(n + 1 - 7);
            content.addContent(DocletConstants.NL);
            content.addContent(string);
            content.addContent("throws ");
            string = this.makeSpace(n + 1);
            Content content2 = this.writer.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.MEMBER, typeArray[0]));
            content.addContent(content2);
            for (int i = 1; i < typeArray.length; ++i) {
                content.addContent(",");
                content.addContent(DocletConstants.NL);
                content.addContent(string);
                Content content3 = this.writer.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.MEMBER, typeArray[i]));
                content.addContent(content3);
            }
        }
    }

    protected ClassDoc implementsMethodInIntfac(MethodDoc methodDoc, ClassDoc[] classDocArray) {
        for (int i = 0; i < classDocArray.length; ++i) {
            MethodDoc[] methodDocArray = classDocArray[i].methods();
            if (methodDocArray.length <= 0) continue;
            for (int j = 0; j < methodDocArray.length; ++j) {
                if (!methodDocArray[j].name().equals(methodDoc.name()) || !methodDocArray[j].signature().equals(methodDoc.signature())) continue;
                return classDocArray[i];
            }
        }
        return null;
    }

    protected String getErasureAnchor(ExecutableMemberDoc executableMemberDoc) {
        StringBuilder stringBuilder = new StringBuilder(executableMemberDoc.name() + "(");
        Parameter[] parameterArray = executableMemberDoc.parameters();
        boolean bl = false;
        for (int i = 0; i < parameterArray.length; ++i) {
            if (i > 0) {
                stringBuilder.append(",");
            }
            Type type = parameterArray[i].type();
            bl = bl || type.asTypeVariable() != null;
            stringBuilder.append(type.isPrimitive() ? type.typeName() : type.asClassDoc().qualifiedName());
            stringBuilder.append(type.dimension());
        }
        stringBuilder.append(")");
        return bl ? this.writer.getName(stringBuilder.toString()) : null;
    }
}

