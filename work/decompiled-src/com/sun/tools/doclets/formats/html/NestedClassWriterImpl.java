/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.ProgramElementDoc;
import com.sun.tools.doclets.formats.html.AbstractMemberWriter;
import com.sun.tools.doclets.formats.html.LinkInfoImpl;
import com.sun.tools.doclets.formats.html.SectionName;
import com.sun.tools.doclets.formats.html.SubWriterHolderWriter;
import com.sun.tools.doclets.formats.html.markup.HtmlConstants;
import com.sun.tools.doclets.formats.html.markup.HtmlStyle;
import com.sun.tools.doclets.formats.html.markup.HtmlTree;
import com.sun.tools.doclets.formats.html.markup.StringContent;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.MemberSummaryWriter;
import java.io.IOException;

public class NestedClassWriterImpl
extends AbstractMemberWriter
implements MemberSummaryWriter {
    public NestedClassWriterImpl(SubWriterHolderWriter subWriterHolderWriter, ClassDoc classDoc) {
        super(subWriterHolderWriter, classDoc);
    }

    public NestedClassWriterImpl(SubWriterHolderWriter subWriterHolderWriter) {
        super(subWriterHolderWriter);
    }

    @Override
    public Content getMemberSummaryHeader(ClassDoc classDoc, Content content) {
        content.addContent(HtmlConstants.START_OF_NESTED_CLASS_SUMMARY);
        Content content2 = this.writer.getMemberTreeHeader();
        this.writer.addSummaryHeader(this, classDoc, content2);
        return content2;
    }

    @Override
    public void close() throws IOException {
        this.writer.close();
    }

    public int getMemberKind() {
        return 0;
    }

    @Override
    public void addSummaryLabel(Content content) {
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.SUMMARY_HEADING, this.writer.getResource("doclet.Nested_Class_Summary"));
        content.addContent(htmlTree);
    }

    @Override
    public String getTableSummary() {
        return this.configuration.getText("doclet.Member_Table_Summary", this.configuration.getText("doclet.Nested_Class_Summary"), this.configuration.getText("doclet.nested_classes"));
    }

    @Override
    public Content getCaption() {
        return this.configuration.getResource("doclet.Nested_Classes");
    }

    @Override
    public String[] getSummaryTableHeader(ProgramElementDoc programElementDoc) {
        String[] stringArray = programElementDoc.isInterface() ? new String[]{this.writer.getModifierTypeHeader(), this.configuration.getText("doclet.0_and_1", this.configuration.getText("doclet.Interface"), this.configuration.getText("doclet.Description"))} : new String[]{this.writer.getModifierTypeHeader(), this.configuration.getText("doclet.0_and_1", this.configuration.getText("doclet.Class"), this.configuration.getText("doclet.Description"))};
        return stringArray;
    }

    @Override
    public void addSummaryAnchor(ClassDoc classDoc, Content content) {
        content.addContent(this.writer.getMarkerAnchor(SectionName.NESTED_CLASS_SUMMARY));
    }

    @Override
    public void addInheritedSummaryAnchor(ClassDoc classDoc, Content content) {
        content.addContent(this.writer.getMarkerAnchor(SectionName.NESTED_CLASSES_INHERITANCE, classDoc.qualifiedName()));
    }

    @Override
    public void addInheritedSummaryLabel(ClassDoc classDoc, Content content) {
        Content content2 = this.writer.getPreQualifiedClassLink(LinkInfoImpl.Kind.MEMBER, classDoc, false);
        StringContent stringContent = new StringContent(classDoc.isInterface() ? this.configuration.getText("doclet.Nested_Classes_Interface_Inherited_From_Interface") : this.configuration.getText("doclet.Nested_Classes_Interfaces_Inherited_From_Class"));
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.INHERITED_SUMMARY_HEADING, stringContent);
        ((Content)htmlTree).addContent(this.writer.getSpace());
        ((Content)htmlTree).addContent(content2);
        content.addContent(htmlTree);
    }

    @Override
    protected void addSummaryLink(LinkInfoImpl.Kind kind, ClassDoc classDoc, ProgramElementDoc programElementDoc, Content content) {
        HtmlTree htmlTree = HtmlTree.SPAN(HtmlStyle.memberNameLink, this.writer.getLink(new LinkInfoImpl(this.configuration, kind, (ClassDoc)programElementDoc)));
        HtmlTree htmlTree2 = HtmlTree.CODE(htmlTree);
        content.addContent(htmlTree2);
    }

    @Override
    protected void addInheritedSummaryLink(ClassDoc classDoc, ProgramElementDoc programElementDoc, Content content) {
        content.addContent(this.writer.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.MEMBER, (ClassDoc)programElementDoc)));
    }

    @Override
    protected void addSummaryType(ProgramElementDoc programElementDoc, Content content) {
        ClassDoc classDoc = (ClassDoc)programElementDoc;
        this.addModifierAndType(classDoc, null, content);
    }

    @Override
    protected Content getDeprecatedLink(ProgramElementDoc programElementDoc) {
        return this.writer.getQualifiedClassLink(LinkInfoImpl.Kind.MEMBER, (ClassDoc)programElementDoc);
    }

    @Override
    protected Content getNavSummaryLink(ClassDoc classDoc, boolean bl) {
        if (bl) {
            if (classDoc == null) {
                return this.writer.getHyperLink(SectionName.NESTED_CLASS_SUMMARY, this.writer.getResource("doclet.navNested"));
            }
            return this.writer.getHyperLink(SectionName.NESTED_CLASSES_INHERITANCE, classDoc.qualifiedName(), this.writer.getResource("doclet.navNested"));
        }
        return this.writer.getResource("doclet.navNested");
    }

    @Override
    protected void addNavDetailLink(boolean bl, Content content) {
    }
}

