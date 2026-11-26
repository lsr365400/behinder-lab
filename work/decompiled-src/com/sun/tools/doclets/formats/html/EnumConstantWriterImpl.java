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
import com.sun.tools.doclets.internal.toolkit.EnumConstantWriter;
import com.sun.tools.doclets.internal.toolkit.MemberSummaryWriter;
import java.io.IOException;

public class EnumConstantWriterImpl
extends AbstractMemberWriter
implements EnumConstantWriter,
MemberSummaryWriter {
    public EnumConstantWriterImpl(SubWriterHolderWriter subWriterHolderWriter, ClassDoc classDoc) {
        super(subWriterHolderWriter, classDoc);
    }

    public EnumConstantWriterImpl(SubWriterHolderWriter subWriterHolderWriter) {
        super(subWriterHolderWriter);
    }

    @Override
    public Content getMemberSummaryHeader(ClassDoc classDoc, Content content) {
        content.addContent(HtmlConstants.START_OF_ENUM_CONSTANT_SUMMARY);
        Content content2 = this.writer.getMemberTreeHeader();
        this.writer.addSummaryHeader(this, classDoc, content2);
        return content2;
    }

    @Override
    public Content getEnumConstantsDetailsTreeHeader(ClassDoc classDoc, Content content) {
        content.addContent(HtmlConstants.START_OF_ENUM_CONSTANT_DETAILS);
        Content content2 = this.writer.getMemberTreeHeader();
        content2.addContent(this.writer.getMarkerAnchor(SectionName.ENUM_CONSTANT_DETAIL));
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.DETAILS_HEADING, this.writer.enumConstantsDetailsLabel);
        content2.addContent(htmlTree);
        return content2;
    }

    @Override
    public Content getEnumConstantsTreeHeader(FieldDoc fieldDoc, Content content) {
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
        this.addComment(fieldDoc, content);
    }

    @Override
    public void addTags(FieldDoc fieldDoc, Content content) {
        this.writer.addTagsInfo(fieldDoc, content);
    }

    @Override
    public Content getEnumConstantsDetails(Content content) {
        return this.getMemberTree(content);
    }

    @Override
    public Content getEnumConstants(Content content, boolean bl) {
        return this.getMemberTree(content, bl);
    }

    @Override
    public void close() throws IOException {
        this.writer.close();
    }

    public int getMemberKind() {
        return 1;
    }

    @Override
    public void addSummaryLabel(Content content) {
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.SUMMARY_HEADING, this.writer.getResource("doclet.Enum_Constant_Summary"));
        content.addContent(htmlTree);
    }

    @Override
    public String getTableSummary() {
        return this.configuration.getText("doclet.Member_Table_Summary", this.configuration.getText("doclet.Enum_Constant_Summary"), this.configuration.getText("doclet.enum_constants"));
    }

    @Override
    public Content getCaption() {
        return this.configuration.getResource("doclet.Enum_Constants");
    }

    @Override
    public String[] getSummaryTableHeader(ProgramElementDoc programElementDoc) {
        String[] stringArray = new String[]{this.configuration.getText("doclet.0_and_1", this.configuration.getText("doclet.Enum_Constant"), this.configuration.getText("doclet.Description"))};
        return stringArray;
    }

    @Override
    public void addSummaryAnchor(ClassDoc classDoc, Content content) {
        content.addContent(this.writer.getMarkerAnchor(SectionName.ENUM_CONSTANT_SUMMARY));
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
    public void setSummaryColumnStyle(HtmlTree htmlTree) {
        htmlTree.addStyle(HtmlStyle.colOne);
    }

    @Override
    protected void addInheritedSummaryLink(ClassDoc classDoc, ProgramElementDoc programElementDoc, Content content) {
    }

    @Override
    protected void addSummaryType(ProgramElementDoc programElementDoc, Content content) {
    }

    @Override
    protected Content getDeprecatedLink(ProgramElementDoc programElementDoc) {
        return this.writer.getDocLink(LinkInfoImpl.Kind.MEMBER, (MemberDoc)programElementDoc, ((FieldDoc)programElementDoc).qualifiedName());
    }

    @Override
    protected Content getNavSummaryLink(ClassDoc classDoc, boolean bl) {
        if (bl) {
            if (classDoc == null) {
                return this.writer.getHyperLink(SectionName.ENUM_CONSTANT_SUMMARY, this.writer.getResource("doclet.navEnum"));
            }
            return this.writer.getHyperLink(SectionName.ENUM_CONSTANTS_INHERITANCE, this.configuration.getClassName(classDoc), this.writer.getResource("doclet.navEnum"));
        }
        return this.writer.getResource("doclet.navEnum");
    }

    @Override
    protected void addNavDetailLink(boolean bl, Content content) {
        if (bl) {
            content.addContent(this.writer.getHyperLink(SectionName.ENUM_CONSTANT_DETAIL, this.writer.getResource("doclet.navEnum")));
        } else {
            content.addContent(this.writer.getResource("doclet.navEnum"));
        }
    }
}

