/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.FieldDoc;
import com.sun.javadoc.MemberDoc;
import com.sun.javadoc.ProgramElementDoc;
import com.sun.tools.doclets.formats.html.AbstractMemberWriter;
import com.sun.tools.doclets.formats.html.LinkInfoImpl;
import com.sun.tools.doclets.formats.html.SectionName;
import com.sun.tools.doclets.formats.html.SubWriterHolderWriter;
import com.sun.tools.doclets.formats.html.markup.HtmlConstants;
import com.sun.tools.doclets.formats.html.markup.HtmlStyle;
import com.sun.tools.doclets.formats.html.markup.HtmlTag;
import com.sun.tools.doclets.formats.html.markup.HtmlTree;
import com.sun.tools.doclets.formats.html.markup.StringContent;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.FieldWriter;
import com.sun.tools.doclets.internal.toolkit.MemberSummaryWriter;
import com.sun.tools.doclets.internal.toolkit.util.Util;
import java.io.IOException;

public class FieldWriterImpl
extends AbstractMemberWriter
implements FieldWriter,
MemberSummaryWriter {
    public FieldWriterImpl(SubWriterHolderWriter subWriterHolderWriter, ClassDoc classDoc) {
        super(subWriterHolderWriter, classDoc);
    }

    public FieldWriterImpl(SubWriterHolderWriter subWriterHolderWriter) {
        super(subWriterHolderWriter);
    }

    @Override
    public Content getMemberSummaryHeader(ClassDoc classDoc, Content content) {
        content.addContent(HtmlConstants.START_OF_FIELD_SUMMARY);
        Content content2 = this.writer.getMemberTreeHeader();
        this.writer.addSummaryHeader(this, classDoc, content2);
        return content2;
    }

    @Override
    public Content getFieldDetailsTreeHeader(ClassDoc classDoc, Content content) {
        content.addContent(HtmlConstants.START_OF_FIELD_DETAILS);
        Content content2 = this.writer.getMemberTreeHeader();
        content2.addContent(this.writer.getMarkerAnchor(SectionName.FIELD_DETAIL));
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.DETAILS_HEADING, this.writer.fieldDetailsLabel);
        content2.addContent(htmlTree);
        return content2;
    }

    @Override
    public Content getFieldDocTreeHeader(FieldDoc fieldDoc, Content content) {
        content.addContent(this.writer.getMarkerAnchor(fieldDoc.name()));
        Content content2 = this.writer.getMemberTreeHeader();
        HtmlTree htmlTree = new HtmlTree(HtmlConstants.MEMBER_HEADING);
        ((Content)htmlTree).addContent(fieldDoc.name());
        content2.addContent(htmlTree);
        return content2;
    }

    @Override
    public Content getSignature(FieldDoc fieldDoc) {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.PRE);
        this.writer.addAnnotationInfo(fieldDoc, (Content)htmlTree);
        this.addModifiers(fieldDoc, htmlTree);
        Content content = this.writer.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.MEMBER, fieldDoc.type()));
        ((Content)htmlTree).addContent(content);
        ((Content)htmlTree).addContent(" ");
        if (this.configuration.linksource) {
            StringContent stringContent = new StringContent(fieldDoc.name());
            this.writer.addSrcLink(fieldDoc, stringContent, htmlTree);
        } else {
            this.addName(fieldDoc.name(), htmlTree);
        }
        return htmlTree;
    }

    @Override
    public void addDeprecated(FieldDoc fieldDoc, Content content) {
        this.addDeprecatedInfo(fieldDoc, content);
    }

    @Override
    public void addComments(FieldDoc fieldDoc, Content content) {
        ClassDoc classDoc = fieldDoc.containingClass();
        if (fieldDoc.inlineTags().length > 0) {
            if (classDoc.equals(this.classdoc) || !classDoc.isPublic() && !Util.isLinkable(classDoc, this.configuration)) {
                this.writer.addInlineComment(fieldDoc, content);
            } else {
                Content content2 = this.writer.getDocLink(LinkInfoImpl.Kind.FIELD_DOC_COPY, classDoc, (MemberDoc)fieldDoc, classDoc.isIncluded() ? classDoc.typeName() : classDoc.qualifiedTypeName(), false);
                HtmlTree htmlTree = HtmlTree.CODE(content2);
                HtmlTree htmlTree2 = HtmlTree.SPAN(HtmlStyle.descfrmTypeLabel, classDoc.isClass() ? this.writer.descfrmClassLabel : this.writer.descfrmInterfaceLabel);
                ((Content)htmlTree2).addContent(this.writer.getSpace());
                ((Content)htmlTree2).addContent(htmlTree);
                content.addContent(HtmlTree.DIV(HtmlStyle.block, htmlTree2));
                this.writer.addInlineComment(fieldDoc, content);
            }
        }
    }

    @Override
    public void addTags(FieldDoc fieldDoc, Content content) {
        this.writer.addTagsInfo(fieldDoc, content);
    }

    @Override
    public Content getFieldDetails(Content content) {
        return this.getMemberTree(content);
    }

    @Override
    public Content getFieldDoc(Content content, boolean bl) {
        return this.getMemberTree(content, bl);
    }

    @Override
    public void close() throws IOException {
        this.writer.close();
    }

    public int getMemberKind() {
        return 2;
    }

    @Override
    public void addSummaryLabel(Content content) {
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.SUMMARY_HEADING, this.writer.getResource("doclet.Field_Summary"));
        content.addContent(htmlTree);
    }

    @Override
    public String getTableSummary() {
        return this.configuration.getText("doclet.Member_Table_Summary", this.configuration.getText("doclet.Field_Summary"), this.configuration.getText("doclet.fields"));
    }

    @Override
    public Content getCaption() {
        return this.configuration.getResource("doclet.Fields");
    }

    @Override
    public String[] getSummaryTableHeader(ProgramElementDoc programElementDoc) {
        String[] stringArray = new String[]{this.writer.getModifierTypeHeader(), this.configuration.getText("doclet.0_and_1", this.configuration.getText("doclet.Field"), this.configuration.getText("doclet.Description"))};
        return stringArray;
    }

    @Override
    public void addSummaryAnchor(ClassDoc classDoc, Content content) {
        content.addContent(this.writer.getMarkerAnchor(SectionName.FIELD_SUMMARY));
    }

    @Override
    public void addInheritedSummaryAnchor(ClassDoc classDoc, Content content) {
        content.addContent(this.writer.getMarkerAnchor(SectionName.FIELDS_INHERITANCE, this.configuration.getClassName(classDoc)));
    }

    @Override
    public void addInheritedSummaryLabel(ClassDoc classDoc, Content content) {
        Content content2 = this.writer.getPreQualifiedClassLink(LinkInfoImpl.Kind.MEMBER, classDoc, false);
        StringContent stringContent = new StringContent(classDoc.isClass() ? this.configuration.getText("doclet.Fields_Inherited_From_Class") : this.configuration.getText("doclet.Fields_Inherited_From_Interface"));
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.INHERITED_SUMMARY_HEADING, stringContent);
        ((Content)htmlTree).addContent(this.writer.getSpace());
        ((Content)htmlTree).addContent(content2);
        content.addContent(htmlTree);
    }

    @Override
    protected void addSummaryLink(LinkInfoImpl.Kind kind, ClassDoc classDoc, ProgramElementDoc programElementDoc, Content content) {
        HtmlTree htmlTree = HtmlTree.SPAN(HtmlStyle.memberNameLink, this.writer.getDocLink(kind, classDoc, (MemberDoc)programElementDoc, programElementDoc.name(), false));
        HtmlTree htmlTree2 = HtmlTree.CODE(htmlTree);
        content.addContent(htmlTree2);
    }

    @Override
    protected void addInheritedSummaryLink(ClassDoc classDoc, ProgramElementDoc programElementDoc, Content content) {
        content.addContent(this.writer.getDocLink(LinkInfoImpl.Kind.MEMBER, classDoc, (MemberDoc)programElementDoc, programElementDoc.name(), false));
    }

    @Override
    protected void addSummaryType(ProgramElementDoc programElementDoc, Content content) {
        FieldDoc fieldDoc = (FieldDoc)programElementDoc;
        this.addModifierAndType(fieldDoc, fieldDoc.type(), content);
    }

    @Override
    protected Content getDeprecatedLink(ProgramElementDoc programElementDoc) {
        return this.writer.getDocLink(LinkInfoImpl.Kind.MEMBER, (MemberDoc)programElementDoc, ((FieldDoc)programElementDoc).qualifiedName());
    }

    @Override
    protected Content getNavSummaryLink(ClassDoc classDoc, boolean bl) {
        if (bl) {
            if (classDoc == null) {
                return this.writer.getHyperLink(SectionName.FIELD_SUMMARY, this.writer.getResource("doclet.navField"));
            }
            return this.writer.getHyperLink(SectionName.FIELDS_INHERITANCE, this.configuration.getClassName(classDoc), this.writer.getResource("doclet.navField"));
        }
        return this.writer.getResource("doclet.navField");
    }

    @Override
    protected void addNavDetailLink(boolean bl, Content content) {
        if (bl) {
            content.addContent(this.writer.getHyperLink(SectionName.FIELD_DETAIL, this.writer.getResource("doclet.navField")));
        } else {
            content.addContent(this.writer.getResource("doclet.navField"));
        }
    }
}

