/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.FieldDoc;
import com.sun.javadoc.PackageDoc;
import com.sun.tools.doclets.formats.html.ConfigurationImpl;
import com.sun.tools.doclets.formats.html.HtmlDocletWriter;
import com.sun.tools.doclets.formats.html.LinkInfoImpl;
import com.sun.tools.doclets.formats.html.SectionName;
import com.sun.tools.doclets.formats.html.markup.ContentBuilder;
import com.sun.tools.doclets.formats.html.markup.HtmlConstants;
import com.sun.tools.doclets.formats.html.markup.HtmlStyle;
import com.sun.tools.doclets.formats.html.markup.HtmlTag;
import com.sun.tools.doclets.formats.html.markup.HtmlTree;
import com.sun.tools.doclets.formats.html.markup.StringContent;
import com.sun.tools.doclets.internal.toolkit.ConstantsSummaryWriter;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.util.DocLink;
import com.sun.tools.doclets.internal.toolkit.util.DocPaths;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.StringTokenizer;

public class ConstantsSummaryWriterImpl
extends HtmlDocletWriter
implements ConstantsSummaryWriter {
    ConfigurationImpl configuration;
    private ClassDoc currentClassDoc;
    private final String constantsTableSummary;
    private final String[] constantsTableHeader;

    public ConstantsSummaryWriterImpl(ConfigurationImpl configurationImpl) throws IOException {
        super(configurationImpl, DocPaths.CONSTANT_VALUES);
        this.configuration = configurationImpl;
        this.constantsTableSummary = configurationImpl.getText("doclet.Constants_Table_Summary", configurationImpl.getText("doclet.Constants_Summary"));
        this.constantsTableHeader = new String[]{this.getModifierTypeHeader(), configurationImpl.getText("doclet.ConstantField"), configurationImpl.getText("doclet.Value")};
    }

    @Override
    public Content getHeader() {
        String string = this.configuration.getText("doclet.Constants_Summary");
        HtmlTree htmlTree = this.getBody(true, this.getWindowTitle(string));
        this.addTop(htmlTree);
        this.addNavLinks(true, htmlTree);
        return htmlTree;
    }

    @Override
    public Content getContentsHeader() {
        return new HtmlTree(HtmlTag.UL);
    }

    @Override
    public void addLinkToPackageContent(PackageDoc packageDoc, String string, Set<String> set, Content content) {
        Content content2;
        String string2 = packageDoc.name();
        if (string2.length() == 0) {
            content2 = this.getHyperLink(this.getDocLink(SectionName.UNNAMED_PACKAGE_ANCHOR), this.defaultPackageLabel, "", "");
        } else {
            Content content3 = this.getPackageLabel(string);
            content3.addContent(".*");
            content2 = this.getHyperLink(DocLink.fragment(string), content3, "", "");
            set.add(string);
        }
        content.addContent(HtmlTree.LI(content2));
    }

    @Override
    public Content getContentsList(Content content) {
        Content content2 = this.getResource("doclet.Constants_Summary");
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.TITLE_HEADING, true, HtmlStyle.title, content2);
        HtmlTree htmlTree2 = HtmlTree.DIV(HtmlStyle.header, htmlTree);
        Content content3 = this.getResource("doclet.Contents");
        ((Content)htmlTree2).addContent(HtmlTree.HEADING(HtmlConstants.CONTENT_HEADING, true, content3));
        ((Content)htmlTree2).addContent(content);
        return htmlTree2;
    }

    @Override
    public Content getConstantSummaries() {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.DIV);
        htmlTree.addStyle(HtmlStyle.constantValuesContainer);
        return htmlTree;
    }

    @Override
    public void addPackageName(PackageDoc packageDoc, String string, Content content) {
        Content content2;
        if (string.length() == 0) {
            content.addContent(this.getMarkerAnchor(SectionName.UNNAMED_PACKAGE_ANCHOR));
            content2 = this.defaultPackageLabel;
        } else {
            content.addContent(this.getMarkerAnchor(string));
            content2 = this.getPackageLabel(string);
        }
        StringContent stringContent = new StringContent(".*");
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.PACKAGE_HEADING, true, content2);
        ((Content)htmlTree).addContent(stringContent);
        content.addContent(htmlTree);
    }

    @Override
    public Content getClassConstantHeader() {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.UL);
        htmlTree.addStyle(HtmlStyle.blockList);
        return htmlTree;
    }

    public Content getConstantMembersHeader(ClassDoc classDoc) {
        StringContent stringContent = classDoc.isPublic() || classDoc.isProtected() ? this.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.CONSTANT_SUMMARY, classDoc)) : new StringContent(classDoc.qualifiedName());
        String string = classDoc.containingPackage().name();
        if (string.length() > 0) {
            ContentBuilder contentBuilder = new ContentBuilder();
            ((Content)contentBuilder).addContent(string);
            ((Content)contentBuilder).addContent(".");
            ((Content)contentBuilder).addContent(stringContent);
            return this.getClassName(contentBuilder);
        }
        return this.getClassName(stringContent);
    }

    protected Content getClassName(Content content) {
        HtmlTree htmlTree = HtmlTree.TABLE(HtmlStyle.constantsSummary, 0, 3, 0, this.constantsTableSummary, this.getTableCaption(content));
        ((Content)htmlTree).addContent(this.getSummaryTableHeader(this.constantsTableHeader, "col"));
        return htmlTree;
    }

    @Override
    public void addConstantMembers(ClassDoc classDoc, List<FieldDoc> list, Content content) {
        HtmlTree htmlTree;
        this.currentClassDoc = classDoc;
        HtmlTree htmlTree2 = new HtmlTree(HtmlTag.TBODY);
        for (int i = 0; i < list.size(); ++i) {
            htmlTree = new HtmlTree(HtmlTag.TR);
            if (i % 2 == 0) {
                htmlTree.addStyle(HtmlStyle.altColor);
            } else {
                htmlTree.addStyle(HtmlStyle.rowColor);
            }
            this.addConstantMember(list.get(i), htmlTree);
            ((Content)htmlTree2).addContent(htmlTree);
        }
        Content content2 = this.getConstantMembersHeader(classDoc);
        content2.addContent(htmlTree2);
        htmlTree = HtmlTree.LI(HtmlStyle.blockList, content2);
        content.addContent(htmlTree);
    }

    private void addConstantMember(FieldDoc fieldDoc, HtmlTree htmlTree) {
        htmlTree.addContent(this.getTypeColumn(fieldDoc));
        htmlTree.addContent(this.getNameColumn(fieldDoc));
        htmlTree.addContent(this.getValue(fieldDoc));
    }

    private Content getTypeColumn(FieldDoc fieldDoc) {
        Content content;
        Content content2 = this.getMarkerAnchor(this.currentClassDoc.qualifiedName() + "." + fieldDoc.name());
        HtmlTree htmlTree = HtmlTree.TD(HtmlStyle.colFirst, content2);
        HtmlTree htmlTree2 = new HtmlTree(HtmlTag.CODE);
        StringTokenizer stringTokenizer = new StringTokenizer(fieldDoc.modifiers());
        while (stringTokenizer.hasMoreTokens()) {
            content = new StringContent(stringTokenizer.nextToken());
            ((Content)htmlTree2).addContent(content);
            ((Content)htmlTree2).addContent(this.getSpace());
        }
        content = this.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.CONSTANT_SUMMARY, fieldDoc.type()));
        ((Content)htmlTree2).addContent(content);
        ((Content)htmlTree).addContent(htmlTree2);
        return htmlTree;
    }

    private Content getNameColumn(FieldDoc fieldDoc) {
        Content content = this.getDocLink(LinkInfoImpl.Kind.CONSTANT_SUMMARY, fieldDoc, fieldDoc.name(), false);
        HtmlTree htmlTree = HtmlTree.CODE(content);
        return HtmlTree.TD(htmlTree);
    }

    private Content getValue(FieldDoc fieldDoc) {
        StringContent stringContent = new StringContent(fieldDoc.constantValueExpression());
        HtmlTree htmlTree = HtmlTree.CODE(stringContent);
        return HtmlTree.TD(HtmlStyle.colLast, htmlTree);
    }

    @Override
    public void addFooter(Content content) {
        this.addNavLinks(false, content);
        this.addBottom(content);
    }

    @Override
    public void printDocument(Content content) throws IOException {
        this.printHtmlDocument(null, true, content);
    }
}

