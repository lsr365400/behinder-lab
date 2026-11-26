/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.formats.html;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.MethodDoc;
import com.sun.tools.doclets.formats.html.MethodWriterImpl;
import com.sun.tools.doclets.formats.html.SubWriterHolderWriter;
import com.sun.tools.doclets.formats.html.markup.ContentBuilder;
import com.sun.tools.doclets.formats.html.markup.HtmlConstants;
import com.sun.tools.doclets.formats.html.markup.HtmlStyle;
import com.sun.tools.doclets.formats.html.markup.HtmlTag;
import com.sun.tools.doclets.formats.html.markup.HtmlTree;
import com.sun.tools.doclets.formats.html.markup.StringContent;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.SerializedFormWriter;
import com.sun.tools.doclets.internal.toolkit.taglets.TagletManager;
import com.sun.tools.doclets.internal.toolkit.taglets.TagletWriter;

public class HtmlSerialMethodWriter
extends MethodWriterImpl
implements SerializedFormWriter.SerialMethodWriter {
    public HtmlSerialMethodWriter(SubWriterHolderWriter subWriterHolderWriter, ClassDoc classDoc) {
        super(subWriterHolderWriter, classDoc);
    }

    @Override
    public Content getSerializableMethodsHeader() {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.UL);
        htmlTree.addStyle(HtmlStyle.blockList);
        return htmlTree;
    }

    @Override
    public Content getMethodsContentHeader(boolean bl) {
        HtmlTree htmlTree = new HtmlTree(HtmlTag.LI);
        if (bl) {
            htmlTree.addStyle(HtmlStyle.blockListLast);
        } else {
            htmlTree.addStyle(HtmlStyle.blockList);
        }
        return htmlTree;
    }

    @Override
    public Content getSerializableMethods(String string, Content content) {
        StringContent stringContent = new StringContent(string);
        HtmlTree htmlTree = HtmlTree.HEADING(HtmlConstants.SERIALIZED_MEMBER_HEADING, stringContent);
        HtmlTree htmlTree2 = HtmlTree.LI(HtmlStyle.blockList, htmlTree);
        ((Content)htmlTree2).addContent(content);
        return htmlTree2;
    }

    @Override
    public Content getNoCustomizationMsg(String string) {
        StringContent stringContent = new StringContent(string);
        return stringContent;
    }

    @Override
    public void addMemberHeader(MethodDoc methodDoc, Content content) {
        content.addContent(this.getHead(methodDoc));
        content.addContent(this.getSignature(methodDoc));
    }

    @Override
    public void addDeprecatedMemberInfo(MethodDoc methodDoc, Content content) {
        this.addDeprecatedInfo(methodDoc, content);
    }

    @Override
    public void addMemberDescription(MethodDoc methodDoc, Content content) {
        this.addComment(methodDoc, content);
    }

    @Override
    public void addMemberTags(MethodDoc methodDoc, Content content) {
        ContentBuilder contentBuilder = new ContentBuilder();
        TagletManager tagletManager = this.configuration.tagletManager;
        TagletWriter.genTagOuput(tagletManager, methodDoc, tagletManager.getSerializedFormTaglets(), this.writer.getTagletWriterInstance(false), contentBuilder);
        HtmlTree htmlTree = new HtmlTree(HtmlTag.DL);
        ((Content)htmlTree).addContent(contentBuilder);
        content.addContent(htmlTree);
        MethodDoc methodDoc2 = methodDoc;
        if (methodDoc2.name().compareTo("writeExternal") == 0 && methodDoc2.tags("serialData").length == 0) {
            this.serialWarning(methodDoc.position(), "doclet.MissingSerialDataTag", methodDoc2.containingClass().qualifiedName(), methodDoc2.name());
        }
    }
}

