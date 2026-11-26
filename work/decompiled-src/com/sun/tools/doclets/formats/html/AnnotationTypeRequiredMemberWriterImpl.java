/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.AnnotationTypeDoc;
import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.ExecutableMemberDoc;
import com.sun.javadoc.FieldDoc;
import com.sun.javadoc.MemberDoc;
import com.sun.javadoc.MethodDoc;
import com.sun.javadoc.ProgramElementDoc;
import com.sun.javadoc.Type;
import com.sun.tools.doclets.formats.html.AbstractMemberWriter;
import com.sun.tools.doclets.formats.html.LinkInfoImpl;
import com.sun.tools.doclets.formats.html.SectionName;
import com.sun.tools.doclets.formats.html.SubWriterHolderWriter;
import com.sun.tools.doclets.formats.html.markup.HtmlConstants;
import com.sun.tools.doclets.formats.html.markup.HtmlStyle;
import com.sun.tools.doclets.formats.html.markup.HtmlTag;
import com.sun.tools.doclets.formats.html.markup.HtmlTree;
import com.sun.tools.doclets.formats.html.markup.StringContent;
import com.sun.tools.doclets.internal.toolkit.AnnotationTypeRequiredMemberWriter;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.MemberSummaryWriter;
import java.io.IOException;

public class AnnotationTypeRequiredMemberWriterImpl
extends AbstractMemberWriter
implements AnnotationTypeRequiredMemberWriter,
MemberSummaryWriter {
    public AnnotationTypeRequiredMemberWriterImpl(SubWriterHolderWriter subWriterHolderWriter, AnnotationTypeDoc annotationTypeDoc) {
        super(subWriterHolderWriter, annotationTypeDoc);
    }

    @Override
    public Content getMemberSummaryHeader(ClassDoc classDoc, Content content) {
        content.addContent(HtmlConstants.START_OF_ANNOTATION_TYPE_REQUIRED_MEMBER_SUMMARY);
        Content content2 = this.writer.getMemberTreeHeader();
        this.writer.addSummaryHeader(this, classDoc, content2);
        return content2;
    }

    @Override
    public Content getMemberTreeHeader() {
        return this.writer.getMemberTreeHeader();
    }

    @Override
    public void addAnnotationDetailsMarker(Content content) {
        content.addContent(HtmlConstants.START_OF_ANNOTATION_TYPE_DETAILS);
    }

    @Override
    public void addAnnotationDetailsTreeHeader(ClassDoc classDoc, Content content) {
        if (!this.writer.printedAnnotationHeading) {
            content.addContent(this.writer.getMarkerAnchor(SectionName.ANNOTATION_TYPE_ELEMENT_DETAIL));
            HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.DETAILS_HEADING, this.writer.annotationTypeDetailsLabel);
            content.addContent(htmlTree);
            this.writer.printedAnnotationHeading = true;
        }
    }

    @Override
    public Content getAnnotationDocTreeHeader(MemberDoc memberDoc, Content content) {
        content.addContent(this.writer.getMarkerAnchor(memberDoc.name() + ((ExecutableMemberDoc)memberDoc).signature()));
        Content content2 = this.writer.getMemberTreeHeader();
        HtmlTree htmlTree = new HtmlTree(HtmlConstants.MEMBER_HEADING);
        ((Content)htmlTree).addContent(memberDoc.name());
        content2.addContent(htmlTree);
        return content2;
    }

    @Override
    public Content getSignature(MemberDoc memberDoc) {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.PRE);
        this.writer.addAnnotationInfo(memberDoc, (Content)htmlTree);
        this.addModifiers(memberDoc, htmlTree);
        Content content = this.writer.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.MEMBER, this.getType(memberDoc)));
        ((Content)htmlTree).addContent(content);
        ((Content)htmlTree).addContent(this.writer.getSpace());
        if (this.configuration.linksource) {
            StringContent stringContent = new StringContent(memberDoc.name());
            this.writer.addSrcLink(memberDoc, stringContent, htmlTree);
        } else {
            this.addName(memberDoc.name(), htmlTree);
        }
        return htmlTree;
    }

    @Override
    public void addDeprecated(MemberDoc memberDoc, Content content) {
        this.addDeprecatedInfo(memberDoc, content);
    }

    @Override
    public void addComments(MemberDoc memberDoc, Content content) {
        this.addComment(memberDoc, content);
    }

    @Override
    public void addTags(MemberDoc memberDoc, Content content) {
        this.writer.addTagsInfo(memberDoc, content);
    }

    @Override
    public Content getAnnotationDetails(Content content) {
        return this.getMemberTree(content);
    }

    @Override
    public Content getAnnotationDoc(Content content, boolean bl) {
        return this.getMemberTree(content, bl);
    }

    @Override
    public void close() throws IOException {
        this.writer.close();
    }

    @Override
    public void addSummaryLabel(Content content) {
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.SUMMARY_HEADING, this.writer.getResource("doclet.Annotation_Type_Required_Member_Summary"));
        content.addContent(htmlTree);
    }

    @Override
    public String getTableSummary() {
        return this.configuration.getText("doclet.Member_Table_Summary", this.configuration.getText("doclet.Annotation_Type_Required_Member_Summary"), this.configuration.getText("doclet.annotation_type_required_members"));
    }

    @Override
    public Content getCaption() {
        return this.configuration.getResource("doclet.Annotation_Type_Required_Members");
    }

    @Override
    public String[] getSummaryTableHeader(ProgramElementDoc programElementDoc) {
        String[] stringArray = new String[]{this.writer.getModifierTypeHeader(), this.configuration.getText("doclet.0_and_1", this.configuration.getText("doclet.Annotation_Type_Required_Member"), this.configuration.getText("doclet.Description"))};
        return stringArray;
    }

    @Override
    public void addSummaryAnchor(ClassDoc classDoc, Content content) {
        content.addContent(this.writer.getMarkerAnchor(SectionName.ANNOTATION_TYPE_REQUIRED_ELEMENT_SUMMARY));
    }

    @Override
    public void addInheritedSummaryAnchor(ClassDoc classDoc, Content content) {
    }

    @Override
    public void addInheritedSummaryLabel(ClassDoc classDoc, Content content) {
    }

    @Override
    protected void addSummaryLink(LinkInfoImpl.Kind kind, ClassDoc classDoc, ProgramElementDoc programElementDoc, Content content) {
        HtmlTree htmlTree = HtmlTree.SPAN(HtmlStyle.memberNameLink, this.writer.getDocLink(kind, (MemberDoc)programElementDoc, programElementDoc.name(), false));
        HtmlTree htmlTree2 = HtmlTree.CODE(htmlTree);
        content.addContent(htmlTree2);
    }

    @Override
    protected void addInheritedSummaryLink(ClassDoc classDoc, ProgramElementDoc programElementDoc, Content content) {
    }

    @Override
    protected void addSummaryType(ProgramElementDoc programElementDoc, Content content) {
        MemberDoc memberDoc = (MemberDoc)programElementDoc;
        this.addModifierAndType(memberDoc, this.getType(memberDoc), content);
    }

    @Override
    protected Content getDeprecatedLink(ProgramElementDoc programElementDoc) {
        return this.writer.getDocLink(LinkInfoImpl.Kind.MEMBER, (MemberDoc)programElementDoc, ((MemberDoc)programElementDoc).qualifiedName());
    }

    @Override
    protected Content getNavSummaryLink(ClassDoc classDoc, boolean bl) {
        if (bl) {
            return this.writer.getHyperLink(SectionName.ANNOTATION_TYPE_REQUIRED_ELEMENT_SUMMARY, this.writer.getResource("doclet.navAnnotationTypeRequiredMember"));
        }
        return this.writer.getResource("doclet.navAnnotationTypeRequiredMember");
    }

    @Override
    protected void addNavDetailLink(boolean bl, Content content) {
        if (bl) {
            content.addContent(this.writer.getHyperLink(SectionName.ANNOTATION_TYPE_ELEMENT_DETAIL, this.writer.getResource("doclet.navAnnotationTypeMember")));
        } else {
            content.addContent(this.writer.getResource("doclet.navAnnotationTypeMember"));
        }
    }

    private Type getType(MemberDoc memberDoc) {
        if (memberDoc instanceof FieldDoc) {
            return ((FieldDoc)memberDoc).type();
        }
        return ((MethodDoc)memberDoc).returnType();
    }
}

