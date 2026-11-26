/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.Doc;
import com.sun.javadoc.ProgramElementDoc;
import com.sun.javadoc.Tag;
import com.sun.tools.doclets.formats.html.AbstractMemberWriter;
import com.sun.tools.doclets.formats.html.ConfigurationImpl;
import com.sun.tools.doclets.formats.html.HtmlDocletWriter;
import com.sun.tools.doclets.formats.html.markup.HtmlStyle;
import com.sun.tools.doclets.formats.html.markup.HtmlTag;
import com.sun.tools.doclets.formats.html.markup.HtmlTree;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.util.DocPath;
import com.sun.tools.doclets.internal.toolkit.util.MethodTypes;
import com.sun.tools.doclets.internal.toolkit.util.Util;
import java.io.IOException;
import java.util.List;
import java.util.Set;

public abstract class SubWriterHolderWriter
extends HtmlDocletWriter {
    public SubWriterHolderWriter(ConfigurationImpl configurationImpl, DocPath docPath) throws IOException {
        super(configurationImpl, docPath);
    }

    public void addSummaryHeader(AbstractMemberWriter abstractMemberWriter, ClassDoc classDoc, Content content) {
        abstractMemberWriter.addSummaryAnchor(classDoc, content);
        abstractMemberWriter.addSummaryLabel(content);
    }

    public Content getSummaryTableTree(AbstractMemberWriter abstractMemberWriter, ClassDoc classDoc, List<Content> list, boolean bl) {
        Content content;
        if (bl) {
            content = this.getTableCaption(abstractMemberWriter.methodTypes);
            this.generateMethodTypesScript(abstractMemberWriter.typeMap, abstractMemberWriter.methodTypes);
        } else {
            content = this.getTableCaption(abstractMemberWriter.getCaption());
        }
        HtmlTree htmlTree = HtmlTree.TABLE(HtmlStyle.memberSummary, 0, 3, 0, abstractMemberWriter.getTableSummary(), content);
        ((Content)htmlTree).addContent(this.getSummaryTableHeader(abstractMemberWriter.getSummaryTableHeader(classDoc), "col"));
        for (int i = 0; i < list.size(); ++i) {
            ((Content)htmlTree).addContent(list.get(i));
        }
        return htmlTree;
    }

    public Content getTableCaption(Set<MethodTypes> set) {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.CAPTION);
        for (MethodTypes methodTypes : set) {
            HtmlTree htmlTree2;
            HtmlTree htmlTree3;
            if (methodTypes.isDefaultTab()) {
                htmlTree3 = HtmlTree.SPAN(this.configuration.getResource(methodTypes.resourceKey()));
                htmlTree2 = HtmlTree.SPAN(methodTypes.tabId(), HtmlStyle.activeTableTab, htmlTree3);
            } else {
                htmlTree3 = HtmlTree.SPAN(this.getMethodTypeLinks(methodTypes));
                htmlTree2 = HtmlTree.SPAN(methodTypes.tabId(), HtmlStyle.tableTab, htmlTree3);
            }
            HtmlTree htmlTree4 = HtmlTree.SPAN(HtmlStyle.tabEnd, this.getSpace());
            ((Content)htmlTree2).addContent(htmlTree4);
            ((Content)htmlTree).addContent(htmlTree2);
        }
        return htmlTree;
    }

    public Content getMethodTypeLinks(MethodTypes methodTypes) {
        String string = "javascript:show(" + methodTypes.value() + ");";
        HtmlTree htmlTree = HtmlTree.A(string, this.configuration.getResource(methodTypes.resourceKey()));
        return htmlTree;
    }

    public void addInheritedSummaryHeader(AbstractMemberWriter abstractMemberWriter, ClassDoc classDoc, Content content) {
        abstractMemberWriter.addInheritedSummaryAnchor(classDoc, content);
        abstractMemberWriter.addInheritedSummaryLabel(classDoc, content);
    }

    protected void addIndexComment(Doc doc, Content content) {
        this.addIndexComment(doc, doc.firstSentenceTags(), content);
    }

    protected void addIndexComment(Doc doc, Tag[] tagArray, Content content) {
        Tag[] tagArray2 = doc.tags("deprecated");
        if (Util.isDeprecated((ProgramElementDoc)doc)) {
            HtmlTree htmlTree = HtmlTree.SPAN(HtmlStyle.deprecatedLabel, this.deprecatedPhrase);
            HtmlTree htmlTree2 = HtmlTree.DIV(HtmlStyle.block, htmlTree);
            ((Content)htmlTree2).addContent(this.getSpace());
            if (tagArray2.length > 0) {
                this.addInlineDeprecatedComment(doc, tagArray2[0], htmlTree2);
            }
            content.addContent(htmlTree2);
            return;
        }
        ClassDoc classDoc = ((ProgramElementDoc)doc).containingClass();
        if (classDoc != null && Util.isDeprecated(classDoc)) {
            HtmlTree htmlTree = HtmlTree.SPAN(HtmlStyle.deprecatedLabel, this.deprecatedPhrase);
            HtmlTree htmlTree3 = HtmlTree.DIV(HtmlStyle.block, htmlTree);
            ((Content)htmlTree3).addContent(this.getSpace());
            content.addContent(htmlTree3);
        }
        this.addSummaryComment(doc, tagArray, content);
    }

    public void addSummaryType(AbstractMemberWriter abstractMemberWriter, ProgramElementDoc programElementDoc, Content content) {
        abstractMemberWriter.addSummaryType(programElementDoc, content);
    }

    public void addSummaryLinkComment(AbstractMemberWriter abstractMemberWriter, ProgramElementDoc programElementDoc, Content content) {
        this.addSummaryLinkComment(abstractMemberWriter, programElementDoc, programElementDoc.firstSentenceTags(), content);
    }

    public void addSummaryLinkComment(AbstractMemberWriter abstractMemberWriter, ProgramElementDoc programElementDoc, Tag[] tagArray, Content content) {
        this.addIndexComment(programElementDoc, tagArray, content);
    }

    public void addInheritedMemberSummary(AbstractMemberWriter abstractMemberWriter, ClassDoc classDoc, ProgramElementDoc programElementDoc, boolean bl, Content content) {
        if (!bl) {
            content.addContent(", ");
        }
        abstractMemberWriter.addInheritedSummaryLink(classDoc, programElementDoc, content);
    }

    public Content getContentHeader() {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.DIV);
        htmlTree.addStyle(HtmlStyle.contentContainer);
        return htmlTree;
    }

    public Content getMemberTreeHeader() {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.LI);
        htmlTree.addStyle(HtmlStyle.blockList);
        return htmlTree;
    }

    public Content getMemberTree(Content content) {
        HtmlTree htmlTree = HtmlTree.UL(HtmlStyle.blockList, content);
        return htmlTree;
    }

    public Content getMemberSummaryTree(Content content) {
        return this.getMemberTree(HtmlStyle.summary, content);
    }

    public Content getMemberDetailsTree(Content content) {
        return this.getMemberTree(HtmlStyle.details, content);
    }

    public Content getMemberTree(HtmlStyle htmlStyle, Content content) {
        HtmlTree htmlTree = HtmlTree.DIV(htmlStyle, this.getMemberTree(content));
        return htmlTree;
    }
}

