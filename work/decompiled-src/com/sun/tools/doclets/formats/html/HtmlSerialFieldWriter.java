/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.FieldDoc;
import com.sun.javadoc.ProgramElementDoc;
import com.sun.javadoc.SerialFieldTag;
import com.sun.javadoc.Tag;
import com.sun.tools.doclets.formats.html.FieldWriterImpl;
import com.sun.tools.doclets.formats.html.LinkInfoImpl;
import com.sun.tools.doclets.formats.html.SubWriterHolderWriter;
import com.sun.tools.doclets.formats.html.markup.ContentBuilder;
import com.sun.tools.doclets.formats.html.markup.HtmlConstants;
import com.sun.tools.doclets.formats.html.markup.HtmlStyle;
import com.sun.tools.doclets.formats.html.markup.HtmlTag;
import com.sun.tools.doclets.formats.html.markup.HtmlTree;
import com.sun.tools.doclets.formats.html.markup.RawHtml;
import com.sun.tools.doclets.formats.html.markup.StringContent;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.SerializedFormWriter;
import com.sun.tools.doclets.internal.toolkit.taglets.TagletWriter;
import java.util.Arrays;
import java.util.List;

public class HtmlSerialFieldWriter
extends FieldWriterImpl
implements SerializedFormWriter.SerialFieldWriter {
    ProgramElementDoc[] members = null;

    public HtmlSerialFieldWriter(SubWriterHolderWriter subWriterHolderWriter, ClassDoc classDoc) {
        super(subWriterHolderWriter, classDoc);
    }

    public List<FieldDoc> members(ClassDoc classDoc) {
        return Arrays.asList(classDoc.serializableFields());
    }

    @Override
    public Content getSerializableFieldsHeader() {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.UL);
        htmlTree.addStyle(HtmlStyle.blockList);
        return htmlTree;
    }

    @Override
    public Content getFieldsContentHeader(boolean bl) {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.LI);
        if (bl) {
            htmlTree.addStyle(HtmlStyle.blockListLast);
        } else {
            htmlTree.addStyle(HtmlStyle.blockList);
        }
        return htmlTree;
    }

    @Override
    public Content getSerializableFields(String string, Content content) {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.LI);
        htmlTree.addStyle(HtmlStyle.blockList);
        if (content.isValid()) {
            StringContent stringContent = new StringContent(string);
            HtmlTree htmlTree2 = HtmlTree.HEADING(HtmlConstants.SERIALIZED_MEMBER_HEADING, stringContent);
            htmlTree.addContent(htmlTree2);
            htmlTree.addContent(content);
        }
        return htmlTree;
    }

    @Override
    public void addMemberHeader(ClassDoc classDoc, String string, String string2, String string3, Content content) {
        RawHtml rawHtml = new RawHtml(string3);
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.MEMBER_HEADING, rawHtml);
        content.addContent(htmlTree);
        HtmlTree htmlTree2 = new HtmlTree(HtmlTag.PRE);
        if (classDoc == null) {
            ((Content)htmlTree2).addContent(string);
        } else {
            Content content2 = this.writer.getLink(new LinkInfoImpl(this.configuration, LinkInfoImpl.Kind.SERIAL_MEMBER, classDoc));
            ((Content)htmlTree2).addContent(content2);
        }
        ((Content)htmlTree2).addContent(string2 + " ");
        ((Content)htmlTree2).addContent(string3);
        content.addContent(htmlTree2);
    }

    @Override
    public void addMemberDeprecatedInfo(FieldDoc fieldDoc, Content content) {
        this.addDeprecatedInfo(fieldDoc, content);
    }

    @Override
    public void addMemberDescription(FieldDoc fieldDoc, Content content) {
        Tag[] tagArray;
        if (fieldDoc.inlineTags().length > 0) {
            this.writer.addInlineComment(fieldDoc, content);
        }
        if ((tagArray = fieldDoc.tags("serial")).length > 0) {
            this.writer.addInlineComment(fieldDoc, tagArray[0], content);
        }
    }

    @Override
    public void addMemberDescription(SerialFieldTag serialFieldTag, Content content) {
        String string = serialFieldTag.description().trim();
        if (!string.isEmpty()) {
            RawHtml rawHtml = new RawHtml(string);
            HtmlTree htmlTree = HtmlTree.DIV(HtmlStyle.block, rawHtml);
            content.addContent(htmlTree);
        }
    }

    @Override
    public void addMemberTags(FieldDoc fieldDoc, Content content) {
        ContentBuilder contentBuilder = new ContentBuilder();
        TagletWriter.genTagOuput(this.configuration.tagletManager, fieldDoc, this.configuration.tagletManager.getCustomTaglets(fieldDoc), this.writer.getTagletWriterInstance(false), contentBuilder);
        HtmlTree htmlTree = new HtmlTree(HtmlTag.DL);
        ((Content)htmlTree).addContent(contentBuilder);
        content.addContent(htmlTree);
    }

    @Override
    public boolean shouldPrintOverview(FieldDoc fieldDoc) {
        if (!(this.configuration.nocomment || fieldDoc.commentText().isEmpty() && !this.writer.hasSerializationOverviewTags(fieldDoc))) {
            return true;
        }
        return fieldDoc.tags("deprecated").length > 0;
    }
}

