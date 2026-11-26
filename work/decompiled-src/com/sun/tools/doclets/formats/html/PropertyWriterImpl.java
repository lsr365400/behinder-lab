/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.MemberDoc;
import com.sun.javadoc.MethodDoc;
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
import com.sun.tools.doclets.internal.toolkit.MemberSummaryWriter;
import com.sun.tools.doclets.internal.toolkit.PropertyWriter;
import com.sun.tools.doclets.internal.toolkit.util.Util;
import java.io.IOException;

public class PropertyWriterImpl
extends AbstractMemberWriter
implements PropertyWriter,
MemberSummaryWriter {
    public PropertyWriterImpl(SubWriterHolderWriter subWriterHolderWriter, ClassDoc classDoc) {
        super(subWriterHolderWriter, classDoc);
    }

    @Override
    public Content getMemberSummaryHeader(ClassDoc classDoc, Content content) {
        content.addContent(HtmlConstants.START_OF_PROPERTY_SUMMARY);
        Content content2 = this.writer.getMemberTreeHeader();
        this.writer.addSummaryHeader(this, classDoc, content2);
        return content2;
    }

    @Override
    public Content getPropertyDetailsTreeHeader(ClassDoc classDoc, Content content) {
        content.addContent(HtmlConstants.START_OF_PROPERTY_DETAILS);
        Content content2 = this.writer.getMemberTreeHeader();
        content2.addContent(this.writer.getMarkerAnchor(SectionName.PROPERTY_DETAIL));
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.DETAILS_HEADING, this.writer.propertyDetailsLabel);
        content2.addContent(htmlTree);
        return content2;
    }

    @Override
    public Content getPropertyDocTreeHeader(MethodDoc methodDoc, Content content) {
        content.addContent(this.writer.getMarkerAnchor(methodDoc.name()));
        Content content2 = this.writer.getMemberTreeHeader();
        HtmlTree htmlTree = new HtmlTree(HtmlConstants.MEMBER_HEADING);
        ((Content)htmlTree).addContent(methodDoc.name().substring(0, methodDoc.name().lastIndexOf("Property")));
        content2.addContent(htmlTree);
        return content2;
    }

    @Override
    public Content getSignature(MethodDoc methodDoc) {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.PRE);
        this.writer.addAnnotationInfo(methodDoc, (Content)htmlTree);
        this.addModifiers(methodDoc, htmlTree);
        Content content = this.writer.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.MEMBER, methodDoc.returnType()));
        ((Content)htmlTree).addContent(content);
        ((Content)htmlTree).addContent(" ");
        if (this.configuration.linksource) {
            StringContent stringContent = new StringContent(methodDoc.name());
            this.writer.addSrcLink(methodDoc, stringContent, htmlTree);
        } else {
            this.addName(methodDoc.name(), htmlTree);
        }
        return htmlTree;
    }

    @Override
    public void addDeprecated(MethodDoc methodDoc, Content content) {
    }

    @Override
    public void addComments(MethodDoc methodDoc, Content content) {
        ClassDoc classDoc = methodDoc.containingClass();
        if (methodDoc.inlineTags().length > 0) {
            if (classDoc.equals(this.classdoc) || !classDoc.isPublic() && !Util.isLinkable(classDoc, this.configuration)) {
                this.writer.addInlineComment(methodDoc, content);
            } else {
                Content content2 = this.writer.getDocLink(LinkInfoImpl.Kind.PROPERTY_DOC_COPY, classDoc, (MemberDoc)methodDoc, classDoc.isIncluded() ? classDoc.typeName() : classDoc.qualifiedTypeName(), false);
                HtmlTree htmlTree = HtmlTree.CODE(content2);
                HtmlTree htmlTree2 = HtmlTree.SPAN(HtmlStyle.descfrmTypeLabel, classDoc.isClass() ? this.writer.descfrmClassLabel : this.writer.descfrmInterfaceLabel);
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
    public Content getPropertyDetails(Content content) {
        return this.getMemberTree(content);
    }

    @Override
    public Content getPropertyDoc(Content content, boolean bl) {
        return this.getMemberTree(content, bl);
    }

    @Override
    public void close() throws IOException {
        this.writer.close();
    }

    public int getMemberKind() {
        return 8;
    }

    @Override
    public void addSummaryLabel(Content content) {
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.SUMMARY_HEADING, this.writer.getResource("doclet.Property_Summary"));
        content.addContent(htmlTree);
    }

    @Override
    public String getTableSummary() {
        return this.configuration.getText("doclet.Member_Table_Summary", this.configuration.getText("doclet.Property_Summary"), this.configuration.getText("doclet.properties"));
    }

    @Override
    public Content getCaption() {
        return this.configuration.getResource("doclet.Properties");
    }

    @Override
    public String[] getSummaryTableHeader(ProgramElementDoc programElementDoc) {
        String[] stringArray = new String[]{this.configuration.getText("doclet.Type"), this.configuration.getText("doclet.0_and_1", this.configuration.getText("doclet.Property"), this.configuration.getText("doclet.Description"))};
        return stringArray;
    }

    @Override
    public void addSummaryAnchor(ClassDoc classDoc, Content content) {
        content.addContent(this.writer.getMarkerAnchor(SectionName.PROPERTY_SUMMARY));
    }

    @Override
    public void addInheritedSummaryAnchor(ClassDoc classDoc, Content content) {
        content.addContent(this.writer.getMarkerAnchor(SectionName.PROPERTIES_INHERITANCE, this.configuration.getClassName(classDoc)));
    }

    @Override
    public void addInheritedSummaryLabel(ClassDoc classDoc, Content content) {
        Content content2 = this.writer.getPreQualifiedClassLink(LinkInfoImpl.Kind.MEMBER, classDoc, false);
        StringContent stringContent = new StringContent(classDoc.isClass() ? this.configuration.getText("doclet.Properties_Inherited_From_Class") : this.configuration.getText("doclet.Properties_Inherited_From_Interface"));
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.INHERITED_SUMMARY_HEADING, stringContent);
        ((Content)htmlTree).addContent(this.writer.getSpace());
        ((Content)htmlTree).addContent(content2);
        content.addContent(htmlTree);
    }

    @Override
    protected void addSummaryLink(LinkInfoImpl.Kind kind, ClassDoc classDoc, ProgramElementDoc programElementDoc, Content content) {
        HtmlTree htmlTree = HtmlTree.SPAN(HtmlStyle.memberNameLink, this.writer.getDocLink(kind, classDoc, (MemberDoc)programElementDoc, programElementDoc.name().substring(0, programElementDoc.name().lastIndexOf("Property")), false, true));
        HtmlTree htmlTree2 = HtmlTree.CODE(htmlTree);
        content.addContent(htmlTree2);
    }

    @Override
    protected void addInheritedSummaryLink(ClassDoc classDoc, ProgramElementDoc programElementDoc, Content content) {
        content.addContent(this.writer.getDocLink(LinkInfoImpl.Kind.MEMBER, classDoc, (MemberDoc)programElementDoc, programElementDoc.name().lastIndexOf("Property") != -1 && this.configuration.javafx ? programElementDoc.name().substring(0, programElementDoc.name().length() - "Property".length()) : programElementDoc.name(), false, true));
    }

    @Override
    protected void addSummaryType(ProgramElementDoc programElementDoc, Content content) {
        MethodDoc methodDoc = (MethodDoc)programElementDoc;
        this.addModifierAndType(methodDoc, methodDoc.returnType(), content);
    }

    @Override
    protected Content getDeprecatedLink(ProgramElementDoc programElementDoc) {
        return this.writer.getDocLink(LinkInfoImpl.Kind.MEMBER, (MemberDoc)programElementDoc, ((MethodDoc)programElementDoc).qualifiedName());
    }

    @Override
    protected Content getNavSummaryLink(ClassDoc classDoc, boolean bl) {
        if (bl) {
            if (classDoc == null) {
                return this.writer.getHyperLink(SectionName.PROPERTY_SUMMARY, this.writer.getResource("doclet.navProperty"));
            }
            return this.writer.getHyperLink(SectionName.PROPERTIES_INHERITANCE, this.configuration.getClassName(classDoc), this.writer.getResource("doclet.navProperty"));
        }
        return this.writer.getResource("doclet.navProperty");
    }

    @Override
    protected void addNavDetailLink(boolean bl, Content content) {
        if (bl) {
            content.addContent(this.writer.getHyperLink(SectionName.PROPERTY_DETAIL, this.writer.getResource("doclet.navProperty")));
        } else {
            content.addContent(this.writer.getResource("doclet.navProperty"));
        }
    }
}

