/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.MemberDoc;
import com.sun.javadoc.MethodDoc;
import com.sun.javadoc.ProgramElementDoc;
import com.sun.javadoc.Type;
import com.sun.tools.doclets.formats.html.AbstractExecutableMemberWriter;
import com.sun.tools.doclets.formats.html.HtmlDocletWriter;
import com.sun.tools.doclets.formats.html.LinkInfoImpl;
import com.sun.tools.doclets.formats.html.SectionName;
import com.sun.tools.doclets.formats.html.SubWriterHolderWriter;
import com.sun.tools.doclets.formats.html.markup.HtmlConstants;
import com.sun.tools.doclets.formats.html.markup.HtmlStyle;
import com.sun.tools.doclets.formats.html.markup.HtmlTag;
import com.sun.tools.doclets.formats.html.markup.HtmlTree;
import com.sun.tools.doclets.formats.html.markup.StringContent;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.MemberSummaryWriter;
import com.sun.tools.doclets.internal.toolkit.MethodWriter;
import com.sun.tools.doclets.internal.toolkit.util.ImplementedMethods;
import com.sun.tools.doclets.internal.toolkit.util.Util;
import java.io.IOException;

public class MethodWriterImpl
extends AbstractExecutableMemberWriter
implements MethodWriter,
MemberSummaryWriter {
    public MethodWriterImpl(SubWriterHolderWriter subWriterHolderWriter, ClassDoc classDoc) {
        super(subWriterHolderWriter, classDoc);
    }

    public MethodWriterImpl(SubWriterHolderWriter subWriterHolderWriter) {
        super(subWriterHolderWriter);
    }

    @Override
    public Content getMemberSummaryHeader(ClassDoc classDoc, Content content) {
        content.addContent(HtmlConstants.START_OF_METHOD_SUMMARY);
        Content content2 = this.writer.getMemberTreeHeader();
        this.writer.addSummaryHeader(this, classDoc, content2);
        return content2;
    }

    @Override
    public Content getMethodDetailsTreeHeader(ClassDoc classDoc, Content content) {
        content.addContent(HtmlConstants.START_OF_METHOD_DETAILS);
        Content content2 = this.writer.getMemberTreeHeader();
        content2.addContent(this.writer.getMarkerAnchor(SectionName.METHOD_DETAIL));
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.DETAILS_HEADING, this.writer.methodDetailsLabel);
        content2.addContent(htmlTree);
        return content2;
    }

    @Override
    public Content getMethodDocTreeHeader(MethodDoc methodDoc, Content content) {
        String string = this.getErasureAnchor(methodDoc);
        if (string != null) {
            content.addContent(this.writer.getMarkerAnchor(string));
        }
        content.addContent(this.writer.getMarkerAnchor(this.writer.getAnchor(methodDoc)));
        Content content2 = this.writer.getMemberTreeHeader();
        HtmlTree htmlTree = new HtmlTree(HtmlConstants.MEMBER_HEADING);
        ((Content)htmlTree).addContent(methodDoc.name());
        content2.addContent(htmlTree);
        return content2;
    }

    @Override
    public Content getSignature(MethodDoc methodDoc) {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.PRE);
        this.writer.addAnnotationInfo(methodDoc, (Content)htmlTree);
        this.addModifiers(methodDoc, htmlTree);
        this.addTypeParameters(methodDoc, htmlTree);
        this.addReturnType(methodDoc, htmlTree);
        if (this.configuration.linksource) {
            StringContent stringContent = new StringContent(methodDoc.name());
            this.writer.addSrcLink(methodDoc, stringContent, htmlTree);
        } else {
            this.addName(methodDoc.name(), htmlTree);
        }
        int n = ((Content)htmlTree).charCount();
        this.addParameters(methodDoc, htmlTree, n);
        this.addExceptions(methodDoc, htmlTree, n);
        return htmlTree;
    }

    @Override
    public void addDeprecated(MethodDoc methodDoc, Content content) {
        this.addDeprecatedInfo(methodDoc, content);
    }

    @Override
    public void addComments(Type type, MethodDoc methodDoc, Content content) {
        ClassDoc classDoc = type.asClassDoc();
        if (methodDoc.inlineTags().length > 0) {
            if (type.asClassDoc().equals(this.classdoc) || !classDoc.isPublic() && !Util.isLinkable(classDoc, this.configuration)) {
                this.writer.addInlineComment(methodDoc, content);
            } else {
                Content content2 = this.writer.getDocLink(LinkInfoImpl.Kind.METHOD_DOC_COPY, type.asClassDoc(), (MemberDoc)methodDoc, type.asClassDoc().isIncluded() ? type.typeName() : type.qualifiedTypeName(), false);
                HtmlTree htmlTree = HtmlTree.CODE(content2);
                HtmlTree htmlTree2 = HtmlTree.SPAN(HtmlStyle.descfrmTypeLabel, type.asClassDoc().isClass() ? this.writer.descfrmClassLabel : this.writer.descfrmInterfaceLabel);
                ((Content)htmlTree2).addContent(this.writer.getSpace());
                ((Content)htmlTree2).addContent(htmlTree);
                content.addContent(HtmlTree.DIV(HtmlStyle.block, htmlTree2));
                this.writer.addInlineComment(methodDoc, content);
            }
        }
    }

    @Override
    public void addTags(MethodDoc methodDoc, Content content) {
        this.writer.addTagsInfo(methodDoc, content);
    }

    @Override
    public Content getMethodDetails(Content content) {
        return this.getMemberTree(content);
    }

    @Override
    public Content getMethodDoc(Content content, boolean bl) {
        return this.getMemberTree(content, bl);
    }

    @Override
    public void close() throws IOException {
        this.writer.close();
    }

    public int getMemberKind() {
        return 4;
    }

    @Override
    public void addSummaryLabel(Content content) {
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.SUMMARY_HEADING, this.writer.getResource("doclet.Method_Summary"));
        content.addContent(htmlTree);
    }

    @Override
    public String getTableSummary() {
        return this.configuration.getText("doclet.Member_Table_Summary", this.configuration.getText("doclet.Method_Summary"), this.configuration.getText("doclet.methods"));
    }

    @Override
    public Content getCaption() {
        return this.configuration.getResource("doclet.Methods");
    }

    @Override
    public String[] getSummaryTableHeader(ProgramElementDoc programElementDoc) {
        String[] stringArray = new String[]{this.writer.getModifierTypeHeader(), this.configuration.getText("doclet.0_and_1", this.configuration.getText("doclet.Method"), this.configuration.getText("doclet.Description"))};
        return stringArray;
    }

    @Override
    public void addSummaryAnchor(ClassDoc classDoc, Content content) {
        content.addContent(this.writer.getMarkerAnchor(SectionName.METHOD_SUMMARY));
    }

    @Override
    public void addInheritedSummaryAnchor(ClassDoc classDoc, Content content) {
        content.addContent(this.writer.getMarkerAnchor(SectionName.METHODS_INHERITANCE, this.configuration.getClassName(classDoc)));
    }

    @Override
    public void addInheritedSummaryLabel(ClassDoc classDoc, Content content) {
        Content content2 = this.writer.getPreQualifiedClassLink(LinkInfoImpl.Kind.MEMBER, classDoc, false);
        StringContent stringContent = new StringContent(classDoc.isClass() ? this.configuration.getText("doclet.Methods_Inherited_From_Class") : this.configuration.getText("doclet.Methods_Inherited_From_Interface"));
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.INHERITED_SUMMARY_HEADING, stringContent);
        ((Content)htmlTree).addContent(this.writer.getSpace());
        ((Content)htmlTree).addContent(content2);
        content.addContent(htmlTree);
    }

    @Override
    protected void addSummaryType(ProgramElementDoc programElementDoc, Content content) {
        MethodDoc methodDoc = (MethodDoc)programElementDoc;
        this.addModifierAndType(methodDoc, methodDoc.returnType(), content);
    }

    protected static void addOverridden(HtmlDocletWriter htmlDocletWriter, Type type, MethodDoc methodDoc, Content content) {
        if (htmlDocletWriter.configuration.nocomment) {
            return;
        }
        ClassDoc classDoc = type.asClassDoc();
        if (!classDoc.isPublic() && !Util.isLinkable(classDoc, htmlDocletWriter.configuration)) {
            return;
        }
        if (type.asClassDoc().isIncluded() && !methodDoc.isIncluded()) {
            return;
        }
        Content content2 = htmlDocletWriter.overridesLabel;
        LinkInfoImpl.Kind kind = LinkInfoImpl.Kind.METHOD_OVERRIDES;
        if (methodDoc != null) {
            if (type.asClassDoc().isAbstract() && methodDoc.isAbstract()) {
                content2 = htmlDocletWriter.specifiedByLabel;
                kind = LinkInfoImpl.Kind.METHOD_SPECIFIED_BY;
            }
            HtmlTree htmlTree = HtmlTree.DT(HtmlTree.SPAN(HtmlStyle.overrideSpecifyLabel, content2));
            content.addContent(htmlTree);
            Content content3 = htmlDocletWriter.getLink(new LinkInfoImpl(htmlDocletWriter.configuration, kind, type));
            HtmlTree htmlTree2 = HtmlTree.CODE(content3);
            String string = methodDoc.name();
            Content content4 = htmlDocletWriter.getLink(new LinkInfoImpl(htmlDocletWriter.configuration, LinkInfoImpl.Kind.MEMBER, type.asClassDoc()).where(htmlDocletWriter.getName(htmlDocletWriter.getAnchor(methodDoc))).label(string));
            HtmlTree htmlTree3 = HtmlTree.CODE(content4);
            HtmlTree htmlTree4 = HtmlTree.DD(htmlTree3);
            ((Content)htmlTree4).addContent(htmlDocletWriter.getSpace());
            ((Content)htmlTree4).addContent(htmlDocletWriter.getResource("doclet.in_class"));
            ((Content)htmlTree4).addContent(htmlDocletWriter.getSpace());
            ((Content)htmlTree4).addContent(htmlTree2);
            content.addContent(htmlTree4);
        }
    }

    protected static void addImplementsInfo(HtmlDocletWriter htmlDocletWriter, MethodDoc methodDoc, Content content) {
        if (htmlDocletWriter.configuration.nocomment) {
            return;
        }
        ImplementedMethods implementedMethods = new ImplementedMethods(methodDoc, htmlDocletWriter.configuration);
        MethodDoc[] methodDocArray = implementedMethods.build();
        for (int i = 0; i < methodDocArray.length; ++i) {
            MethodDoc methodDoc2 = methodDocArray[i];
            Type type = implementedMethods.getMethodHolder(methodDoc2);
            Content content2 = htmlDocletWriter.getLink(new LinkInfoImpl(htmlDocletWriter.configuration, LinkInfoImpl.Kind.METHOD_SPECIFIED_BY, type));
            HtmlTree htmlTree = HtmlTree.CODE(content2);
            HtmlTree htmlTree2 = HtmlTree.DT(HtmlTree.SPAN(HtmlStyle.overrideSpecifyLabel, htmlDocletWriter.specifiedByLabel));
            content.addContent(htmlTree2);
            Content content3 = htmlDocletWriter.getDocLink(LinkInfoImpl.Kind.MEMBER, methodDoc2, methodDoc2.name(), false);
            HtmlTree htmlTree3 = HtmlTree.CODE(content3);
            HtmlTree htmlTree4 = HtmlTree.DD(htmlTree3);
            ((Content)htmlTree4).addContent(htmlDocletWriter.getSpace());
            ((Content)htmlTree4).addContent(htmlDocletWriter.getResource("doclet.in_interface"));
            ((Content)htmlTree4).addContent(htmlDocletWriter.getSpace());
            ((Content)htmlTree4).addContent(htmlTree);
            content.addContent(htmlTree4);
        }
    }

    protected void addReturnType(MethodDoc methodDoc, Content content) {
        Type type = methodDoc.returnType();
        if (type != null) {
            Content content2 = this.writer.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.RETURN_TYPE, type));
            content.addContent(content2);
            content.addContent(this.writer.getSpace());
        }
    }

    @Override
    protected Content getNavSummaryLink(ClassDoc classDoc, boolean bl) {
        if (bl) {
            if (classDoc == null) {
                return this.writer.getHyperLink(SectionName.METHOD_SUMMARY, this.writer.getResource("doclet.navMethod"));
            }
            return this.writer.getHyperLink(SectionName.METHODS_INHERITANCE, this.configuration.getClassName(classDoc), this.writer.getResource("doclet.navMethod"));
        }
        return this.writer.getResource("doclet.navMethod");
    }

    @Override
    protected void addNavDetailLink(boolean bl, Content content) {
        if (bl) {
            content.addContent(this.writer.getHyperLink(SectionName.METHOD_DETAIL, this.writer.getResource("doclet.navMethod")));
        } else {
            content.addContent(this.writer.getResource("doclet.navMethod"));
        }
    }
}

