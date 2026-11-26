/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.ClassDoc;
import com.sun.tools.doclets.formats.html.ConfigurationImpl;
import com.sun.tools.doclets.formats.html.HtmlSerialFieldWriter;
import com.sun.tools.doclets.formats.html.HtmlSerialMethodWriter;
import com.sun.tools.doclets.formats.html.LinkInfoImpl;
import com.sun.tools.doclets.formats.html.SubWriterHolderWriter;
import com.sun.tools.doclets.formats.html.markup.HtmlConstants;
import com.sun.tools.doclets.formats.html.markup.HtmlStyle;
import com.sun.tools.doclets.formats.html.markup.HtmlTag;
import com.sun.tools.doclets.formats.html.markup.HtmlTree;
import com.sun.tools.doclets.formats.html.markup.StringContent;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.SerializedFormWriter;
import com.sun.tools.doclets.internal.toolkit.util.DocPaths;
import java.io.IOException;

public class SerializedFormWriterImpl
extends SubWriterHolderWriter
implements SerializedFormWriter {
    public SerializedFormWriterImpl(ConfigurationImpl configurationImpl) throws IOException {
        super(configurationImpl, DocPaths.SERIALIZED_FORM);
    }

    @Override
    public Content getHeader(String string) {
        HtmlTree htmlTree = this.getBody(true, this.getWindowTitle(string));
        this.addTop(htmlTree);
        this.addNavLinks(true, htmlTree);
        StringContent stringContent = new StringContent(string);
        HtmlTree htmlTree2 = HtmlTree.HEADING(HtmlConstants.TITLE_HEADING, true, HtmlStyle.title, stringContent);
        HtmlTree htmlTree3 = HtmlTree.DIV(HtmlStyle.header, htmlTree2);
        ((Content)htmlTree).addContent(htmlTree3);
        return htmlTree;
    }

    @Override
    public Content getSerializedSummariesHeader() {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.UL);
        htmlTree.addStyle(HtmlStyle.blockList);
        return htmlTree;
    }

    @Override
    public Content getPackageSerializedHeader() {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.LI);
        htmlTree.addStyle(HtmlStyle.blockList);
        return htmlTree;
    }

    @Override
    public Content getPackageHeader(String string) {
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.PACKAGE_HEADING, true, this.packageLabel);
        ((Content)htmlTree).addContent(this.getSpace());
        ((Content)htmlTree).addContent(string);
        return htmlTree;
    }

    @Override
    public Content getClassSerializedHeader() {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.UL);
        htmlTree.addStyle(HtmlStyle.blockList);
        return htmlTree;
    }

    @Override
    public Content getClassHeader(ClassDoc classDoc) {
        StringContent stringContent = classDoc.isPublic() || classDoc.isProtected() ? this.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.DEFAULT, classDoc).label(this.configuration.getClassName(classDoc))) : new StringContent(classDoc.qualifiedName());
        HtmlTree htmlTree = HtmlTree.LI(HtmlStyle.blockList, this.getMarkerAnchor(classDoc.qualifiedName()));
        Content content = classDoc.superclassType() != null ? this.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.SERIALIZED_FORM, classDoc.superclassType())) : null;
        Content content2 = content == null ? this.configuration.getResource("doclet.Class_0_implements_serializable", stringContent) : this.configuration.getResource("doclet.Class_0_extends_implements_serializable", stringContent, content);
        ((Content)htmlTree).addContent(HtmlTree.HEADING(HtmlConstants.SERIALIZED_MEMBER_HEADING, content2));
        return htmlTree;
    }

    @Override
    public Content getSerialUIDInfoHeader() {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.DL);
        htmlTree.addStyle(HtmlStyle.nameValue);
        return htmlTree;
    }

    @Override
    public void addSerialUIDInfo(String string, String string2, Content content) {
        StringContent stringContent = new StringContent(string);
        content.addContent(HtmlTree.DT(stringContent));
        StringContent stringContent2 = new StringContent(string2);
        content.addContent(HtmlTree.DD(stringContent2));
    }

    @Override
    public Content getClassContentHeader() {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.UL);
        htmlTree.addStyle(HtmlStyle.blockList);
        return htmlTree;
    }

    @Override
    public Content getSerializedContent(Content content) {
        HtmlTree htmlTree = HtmlTree.DIV(HtmlStyle.serializedFormContainer, content);
        return htmlTree;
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

    @Override
    public SerializedFormWriter.SerialFieldWriter getSerialFieldWriter(ClassDoc classDoc) {
        return new HtmlSerialFieldWriter(this, classDoc);
    }

    @Override
    public SerializedFormWriter.SerialMethodWriter getSerialMethodWriter(ClassDoc classDoc) {
        return new HtmlSerialMethodWriter(this, classDoc);
    }
}

