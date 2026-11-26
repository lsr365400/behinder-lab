/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.ConstructorDoc;
import com.sun.javadoc.ProgramElementDoc;
import com.sun.tools.doclets.formats.html.AbstractExecutableMemberWriter;
import com.sun.tools.doclets.formats.html.SectionName;
import com.sun.tools.doclets.formats.html.SubWriterHolderWriter;
import com.sun.tools.doclets.formats.html.markup.HtmlConstants;
import com.sun.tools.doclets.formats.html.markup.HtmlStyle;
import com.sun.tools.doclets.formats.html.markup.HtmlTag;
import com.sun.tools.doclets.formats.html.markup.HtmlTree;
import com.sun.tools.doclets.formats.html.markup.StringContent;
import com.sun.tools.doclets.internal.toolkit.ConstructorWriter;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.MemberSummaryWriter;
import com.sun.tools.doclets.internal.toolkit.util.VisibleMemberMap;
import java.io.IOException;
import java.util.ArrayList;

public class ConstructorWriterImpl
extends AbstractExecutableMemberWriter
implements ConstructorWriter,
MemberSummaryWriter {
    private boolean foundNonPubConstructor = false;

    public ConstructorWriterImpl(SubWriterHolderWriter subWriterHolderWriter, ClassDoc classDoc) {
        super(subWriterHolderWriter, classDoc);
        VisibleMemberMap visibleMemberMap = new VisibleMemberMap(classDoc, 3, this.configuration);
        ArrayList<ProgramElementDoc> arrayList = new ArrayList<ProgramElementDoc>(visibleMemberMap.getMembersFor(classDoc));
        for (int i = 0; i < arrayList.size(); ++i) {
            if (!((ProgramElementDoc)arrayList.get(i)).isProtected() && !((ProgramElementDoc)arrayList.get(i)).isPrivate()) continue;
            this.setFoundNonPubConstructor(true);
        }
    }

    public ConstructorWriterImpl(SubWriterHolderWriter subWriterHolderWriter) {
        super(subWriterHolderWriter);
    }

    @Override
    public Content getMemberSummaryHeader(ClassDoc classDoc, Content content) {
        content.addContent(HtmlConstants.START_OF_CONSTRUCTOR_SUMMARY);
        Content content2 = this.writer.getMemberTreeHeader();
        this.writer.addSummaryHeader(this, classDoc, content2);
        return content2;
    }

    @Override
    public Content getConstructorDetailsTreeHeader(ClassDoc classDoc, Content content) {
        content.addContent(HtmlConstants.START_OF_CONSTRUCTOR_DETAILS);
        Content content2 = this.writer.getMemberTreeHeader();
        content2.addContent(this.writer.getMarkerAnchor(SectionName.CONSTRUCTOR_DETAIL));
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.DETAILS_HEADING, this.writer.constructorDetailsLabel);
        content2.addContent(htmlTree);
        return content2;
    }

    @Override
    public Content getConstructorDocTreeHeader(ConstructorDoc constructorDoc, Content content) {
        String string = this.getErasureAnchor(constructorDoc);
        if (string != null) {
            content.addContent(this.writer.getMarkerAnchor(string));
        }
        content.addContent(this.writer.getMarkerAnchor(this.writer.getAnchor(constructorDoc)));
        Content content2 = this.writer.getMemberTreeHeader();
        HtmlTree htmlTree = new HtmlTree(HtmlConstants.MEMBER_HEADING);
        ((Content)htmlTree).addContent(constructorDoc.name());
        content2.addContent(htmlTree);
        return content2;
    }

    @Override
    public Content getSignature(ConstructorDoc constructorDoc) {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.PRE);
        this.writer.addAnnotationInfo(constructorDoc, (Content)htmlTree);
        this.addModifiers(constructorDoc, htmlTree);
        if (this.configuration.linksource) {
            StringContent stringContent = new StringContent(constructorDoc.name());
            this.writer.addSrcLink(constructorDoc, stringContent, htmlTree);
        } else {
            this.addName(constructorDoc.name(), htmlTree);
        }
        int n = ((Content)htmlTree).charCount();
        this.addParameters(constructorDoc, htmlTree, n);
        this.addExceptions(constructorDoc, htmlTree, n);
        return htmlTree;
    }

    @Override
    public void setSummaryColumnStyle(HtmlTree htmlTree) {
        if (this.foundNonPubConstructor) {
            htmlTree.addStyle(HtmlStyle.colLast);
        } else {
            htmlTree.addStyle(HtmlStyle.colOne);
        }
    }

    @Override
    public void addDeprecated(ConstructorDoc constructorDoc, Content content) {
        this.addDeprecatedInfo(constructorDoc, content);
    }

    @Override
    public void addComments(ConstructorDoc constructorDoc, Content content) {
        this.addComment(constructorDoc, content);
    }

    @Override
    public void addTags(ConstructorDoc constructorDoc, Content content) {
        this.writer.addTagsInfo(constructorDoc, content);
    }

    @Override
    public Content getConstructorDetails(Content content) {
        return this.getMemberTree(content);
    }

    @Override
    public Content getConstructorDoc(Content content, boolean bl) {
        return this.getMemberTree(content, bl);
    }

    @Override
    public void close() throws IOException {
        this.writer.close();
    }

    @Override
    public void setFoundNonPubConstructor(boolean bl) {
        this.foundNonPubConstructor = bl;
    }

    @Override
    public void addSummaryLabel(Content content) {
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.SUMMARY_HEADING, this.writer.getResource("doclet.Constructor_Summary"));
        content.addContent(htmlTree);
    }

    @Override
    public String getTableSummary() {
        return this.configuration.getText("doclet.Member_Table_Summary", this.configuration.getText("doclet.Constructor_Summary"), this.configuration.getText("doclet.constructors"));
    }

    @Override
    public Content getCaption() {
        return this.configuration.getResource("doclet.Constructors");
    }

    @Override
    public String[] getSummaryTableHeader(ProgramElementDoc programElementDoc) {
        String[] stringArray = this.foundNonPubConstructor ? new String[]{this.configuration.getText("doclet.Modifier"), this.configuration.getText("doclet.0_and_1", this.configuration.getText("doclet.Constructor"), this.configuration.getText("doclet.Description"))} : new String[]{this.configuration.getText("doclet.0_and_1", this.configuration.getText("doclet.Constructor"), this.configuration.getText("doclet.Description"))};
        return stringArray;
    }

    @Override
    public void addSummaryAnchor(ClassDoc classDoc, Content content) {
        content.addContent(this.writer.getMarkerAnchor(SectionName.CONSTRUCTOR_SUMMARY));
    }

    @Override
    public void addInheritedSummaryAnchor(ClassDoc classDoc, Content content) {
    }

    @Override
    public void addInheritedSummaryLabel(ClassDoc classDoc, Content content) {
    }

    public int getMemberKind() {
        return 3;
    }

    @Override
    protected Content getNavSummaryLink(ClassDoc classDoc, boolean bl) {
        if (bl) {
            return this.writer.getHyperLink(SectionName.CONSTRUCTOR_SUMMARY, this.writer.getResource("doclet.navConstructor"));
        }
        return this.writer.getResource("doclet.navConstructor");
    }

    @Override
    protected void addNavDetailLink(boolean bl, Content content) {
        if (bl) {
            content.addContent(this.writer.getHyperLink(SectionName.CONSTRUCTOR_DETAIL, this.writer.getResource("doclet.navConstructor")));
        } else {
            content.addContent(this.writer.getResource("doclet.navConstructor"));
        }
    }

    @Override
    protected void addSummaryType(ProgramElementDoc programElementDoc, Content content) {
        if (this.foundNonPubConstructor) {
            HtmlTree htmlTree = new HtmlTree(HtmlTag.CODE);
            if (programElementDoc.isProtected()) {
                ((Content)htmlTree).addContent("protected ");
            } else if (programElementDoc.isPrivate()) {
                ((Content)htmlTree).addContent("private ");
            } else if (programElementDoc.isPublic()) {
                ((Content)htmlTree).addContent(this.writer.getSpace());
            } else {
                ((Content)htmlTree).addContent(this.configuration.getText("doclet.Package_private"));
            }
            content.addContent(htmlTree);
        }
    }
}

