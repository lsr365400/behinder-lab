/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.AnnotationTypeDoc;
import com.sun.javadoc.Tag;
import com.sun.javadoc.Type;
import com.sun.tools.doclets.formats.html.AbstractMemberWriter;
import com.sun.tools.doclets.formats.html.ConfigurationImpl;
import com.sun.tools.doclets.formats.html.LinkInfoImpl;
import com.sun.tools.doclets.formats.html.SubWriterHolderWriter;
import com.sun.tools.doclets.formats.html.markup.HtmlConstants;
import com.sun.tools.doclets.formats.html.markup.HtmlStyle;
import com.sun.tools.doclets.formats.html.markup.HtmlTag;
import com.sun.tools.doclets.formats.html.markup.HtmlTree;
import com.sun.tools.doclets.formats.html.markup.StringContent;
import com.sun.tools.doclets.internal.toolkit.AnnotationTypeWriter;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.builders.MemberSummaryBuilder;
import com.sun.tools.doclets.internal.toolkit.util.DocPath;
import com.sun.tools.doclets.internal.toolkit.util.DocPaths;
import com.sun.tools.doclets.internal.toolkit.util.DocletAbortException;
import com.sun.tools.doclets.internal.toolkit.util.Util;
import java.io.IOException;

public class AnnotationTypeWriterImpl
extends SubWriterHolderWriter
implements AnnotationTypeWriter {
    protected AnnotationTypeDoc annotationType;
    protected Type prev;
    protected Type next;

    public AnnotationTypeWriterImpl(ConfigurationImpl configurationImpl, AnnotationTypeDoc annotationTypeDoc, Type type, Type type2) throws Exception {
        super(configurationImpl, DocPath.forClass(annotationTypeDoc));
        this.annotationType = annotationTypeDoc;
        configurationImpl.currentcd = annotationTypeDoc.asClassDoc();
        this.prev = type;
        this.next = type2;
    }

    @Override
    protected Content getNavLinkPackage() {
        Content content = this.getHyperLink(DocPaths.PACKAGE_SUMMARY, this.packageLabel);
        HtmlTree htmlTree = HtmlTree.LI(content);
        return htmlTree;
    }

    @Override
    protected Content getNavLinkClass() {
        HtmlTree htmlTree = HtmlTree.LI(HtmlStyle.navBarCell1Rev, this.classLabel);
        return htmlTree;
    }

    @Override
    protected Content getNavLinkClassUse() {
        Content content = this.getHyperLink(DocPaths.CLASS_USE.resolve(this.filename), this.useLabel);
        HtmlTree htmlTree = HtmlTree.LI(content);
        return htmlTree;
    }

    @Override
    public Content getNavLinkPrevious() {
        HtmlTree htmlTree;
        if (this.prev != null) {
            Content content = this.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.CLASS, this.prev.asClassDoc()).label(this.prevclassLabel).strong(true));
            htmlTree = HtmlTree.LI(content);
        } else {
            htmlTree = HtmlTree.LI(this.prevclassLabel);
        }
        return htmlTree;
    }

    @Override
    public Content getNavLinkNext() {
        HtmlTree htmlTree;
        if (this.next != null) {
            Content content = this.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.CLASS, this.next.asClassDoc()).label(this.nextclassLabel).strong(true));
            htmlTree = HtmlTree.LI(content);
        } else {
            htmlTree = HtmlTree.LI(this.nextclassLabel);
        }
        return htmlTree;
    }

    @Override
    public Content getHeader(String string) {
        Content content;
        Object object;
        String string2 = this.annotationType.containingPackage() != null ? this.annotationType.containingPackage().name() : "";
        String string3 = this.annotationType.name();
        HtmlTree htmlTree = this.getBody(true, this.getWindowTitle(string3));
        this.addTop(htmlTree);
        this.addNavLinks(true, htmlTree);
        ((Content)htmlTree).addContent(HtmlConstants.START_OF_CLASS_DATA);
        HtmlTree htmlTree2 = new HtmlTree(HtmlTag.DIV);
        htmlTree2.addStyle(HtmlStyle.header);
        if (string2.length() > 0) {
            object = new StringContent(string2);
            content = HtmlTree.DIV(HtmlStyle.subTitle, (Content)object);
            htmlTree2.addContent(content);
        }
        object = new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.CLASS_HEADER, this.annotationType);
        content = new StringContent(string);
        HtmlTree htmlTree3 = HtmlTree.HEADING(HtmlConstants.CLASS_PAGE_HEADING, true, HtmlStyle.title, content);
        ((Content)htmlTree3).addContent(this.getTypeParameterLinks((LinkInfoImpl)object));
        htmlTree2.addContent(htmlTree3);
        ((Content)htmlTree).addContent(htmlTree2);
        return htmlTree;
    }

    @Override
    public Content getAnnotationContentHeader() {
        return this.getContentHeader();
    }

    @Override
    public void addFooter(Content content) {
        content.addContent(HtmlConstants.END_OF_CLASS_DATA);
        this.addNavLinks(false, content);
        this.addBottom(content);
    }

    @Override
    public void printDocument(Content content) throws IOException {
        this.printHtmlDocument(this.configuration.metakeywords.getMetaKeywords(this.annotationType), true, content);
    }

    @Override
    public Content getAnnotationInfoTreeHeader() {
        return this.getMemberTreeHeader();
    }

    @Override
    public Content getAnnotationInfo(Content content) {
        return this.getMemberTree(HtmlStyle.description, content);
    }

    @Override
    public void addAnnotationTypeSignature(String string, Content content) {
        content.addContent(new HtmlTree(HtmlTag.BR));
        HtmlTree htmlTree = new HtmlTree(HtmlTag.PRE);
        this.addAnnotationInfo(this.annotationType, (Content)htmlTree);
        ((Content)htmlTree).addContent(string);
        LinkInfoImpl linkInfoImpl = new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.CLASS_SIGNATURE, this.annotationType);
        StringContent stringContent = new StringContent(this.annotationType.name());
        Content content2 = this.getTypeParameterLinks(linkInfoImpl);
        if (this.configuration.linksource) {
            this.addSrcLink(this.annotationType, stringContent, htmlTree);
            ((Content)htmlTree).addContent(content2);
        } else {
            HtmlTree htmlTree2 = HtmlTree.SPAN(HtmlStyle.memberNameLabel, stringContent);
            ((Content)htmlTree2).addContent(content2);
            ((Content)htmlTree).addContent(htmlTree2);
        }
        content.addContent(htmlTree);
    }

    @Override
    public void addAnnotationTypeDescription(Content content) {
        if (!this.configuration.nocomment && this.annotationType.inlineTags().length > 0) {
            this.addInlineComment(this.annotationType, content);
        }
    }

    @Override
    public void addAnnotationTypeTagInfo(Content content) {
        if (!this.configuration.nocomment) {
            this.addTagsInfo(this.annotationType, content);
        }
    }

    @Override
    public void addAnnotationTypeDeprecationInfo(Content content) {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.HR);
        content.addContent(htmlTree);
        Tag[] tagArray = this.annotationType.tags("deprecated");
        if (Util.isDeprecated(this.annotationType)) {
            Tag[] tagArray2;
            HtmlTree htmlTree2 = HtmlTree.SPAN(HtmlStyle.deprecatedLabel, this.deprecatedPhrase);
            HtmlTree htmlTree3 = HtmlTree.DIV(HtmlStyle.block, htmlTree2);
            if (tagArray.length > 0 && (tagArray2 = tagArray[0].inlineTags()).length > 0) {
                ((Content)htmlTree3).addContent(this.getSpace());
                this.addInlineDeprecatedComment(this.annotationType, tagArray[0], htmlTree3);
            }
            content.addContent(htmlTree3);
        }
    }

    @Override
    protected Content getNavLinkTree() {
        Content content = this.getHyperLink(DocPaths.PACKAGE_TREE, this.treeLabel, "", "");
        HtmlTree htmlTree = HtmlTree.LI(content);
        return htmlTree;
    }

    @Override
    protected void addSummaryDetailLinks(Content content) {
        try {
            HtmlTree htmlTree = HtmlTree.DIV(this.getNavSummaryLinks());
            ((Content)htmlTree).addContent(this.getNavDetailLinks());
            content.addContent(htmlTree);
        } catch (Exception exception) {
            exception.printStackTrace();
            throw new DocletAbortException(exception);
        }
    }

    protected Content getNavSummaryLinks() throws Exception {
        HtmlTree htmlTree = HtmlTree.LI(this.summaryLabel);
        ((Content)htmlTree).addContent(this.getSpace());
        HtmlTree htmlTree2 = HtmlTree.UL(HtmlStyle.subNavList, htmlTree);
        MemberSummaryBuilder memberSummaryBuilder = (MemberSummaryBuilder)this.configuration.getBuilderFactory().getMemberSummaryBuilder(this);
        HtmlTree htmlTree3 = new HtmlTree(HtmlTag.LI);
        this.addNavSummaryLink(memberSummaryBuilder, "doclet.navField", 5, htmlTree3);
        this.addNavGap(htmlTree3);
        ((Content)htmlTree2).addContent(htmlTree3);
        HtmlTree htmlTree4 = new HtmlTree(HtmlTag.LI);
        this.addNavSummaryLink(memberSummaryBuilder, "doclet.navAnnotationTypeRequiredMember", 7, htmlTree4);
        this.addNavGap(htmlTree4);
        ((Content)htmlTree2).addContent(htmlTree4);
        HtmlTree htmlTree5 = new HtmlTree(HtmlTag.LI);
        this.addNavSummaryLink(memberSummaryBuilder, "doclet.navAnnotationTypeOptionalMember", 6, htmlTree5);
        ((Content)htmlTree2).addContent(htmlTree5);
        return htmlTree2;
    }

    protected void addNavSummaryLink(MemberSummaryBuilder memberSummaryBuilder, String string, int n, Content content) {
        AbstractMemberWriter abstractMemberWriter = (AbstractMemberWriter)((Object)memberSummaryBuilder.getMemberSummaryWriter(n));
        if (abstractMemberWriter == null) {
            content.addContent(this.getResource(string));
        } else {
            content.addContent(abstractMemberWriter.getNavSummaryLink(null, !memberSummaryBuilder.getVisibleMemberMap(n).noVisibleMembers()));
        }
    }

    protected Content getNavDetailLinks() throws Exception {
        HtmlTree htmlTree = HtmlTree.LI(this.detailLabel);
        ((Content)htmlTree).addContent(this.getSpace());
        HtmlTree htmlTree2 = HtmlTree.UL(HtmlStyle.subNavList, htmlTree);
        MemberSummaryBuilder memberSummaryBuilder = (MemberSummaryBuilder)this.configuration.getBuilderFactory().getMemberSummaryBuilder(this);
        AbstractMemberWriter abstractMemberWriter = (AbstractMemberWriter)((Object)memberSummaryBuilder.getMemberSummaryWriter(5));
        AbstractMemberWriter abstractMemberWriter2 = (AbstractMemberWriter)((Object)memberSummaryBuilder.getMemberSummaryWriter(6));
        AbstractMemberWriter abstractMemberWriter3 = (AbstractMemberWriter)((Object)memberSummaryBuilder.getMemberSummaryWriter(7));
        HtmlTree htmlTree3 = new HtmlTree(HtmlTag.LI);
        if (abstractMemberWriter != null) {
            abstractMemberWriter.addNavDetailLink(this.annotationType.fields().length > 0, (Content)htmlTree3);
        } else {
            ((Content)htmlTree3).addContent(this.getResource("doclet.navField"));
        }
        this.addNavGap(htmlTree3);
        ((Content)htmlTree2).addContent(htmlTree3);
        if (abstractMemberWriter2 != null) {
            HtmlTree htmlTree4 = new HtmlTree(HtmlTag.LI);
            abstractMemberWriter2.addNavDetailLink(this.annotationType.elements().length > 0, (Content)htmlTree4);
            ((Content)htmlTree2).addContent(htmlTree4);
        } else if (abstractMemberWriter3 != null) {
            HtmlTree htmlTree5 = new HtmlTree(HtmlTag.LI);
            abstractMemberWriter3.addNavDetailLink(this.annotationType.elements().length > 0, (Content)htmlTree5);
            ((Content)htmlTree2).addContent(htmlTree5);
        } else {
            HtmlTree htmlTree6 = HtmlTree.LI(this.getResource("doclet.navAnnotationTypeMember"));
            ((Content)htmlTree2).addContent(htmlTree6);
        }
        return htmlTree2;
    }

    protected void addNavGap(Content content) {
        content.addContent(this.getSpace());
        content.addContent("|");
        content.addContent(this.getSpace());
    }

    @Override
    public AnnotationTypeDoc getAnnotationTypeDoc() {
        return this.annotationType;
    }
}

