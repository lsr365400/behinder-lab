/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.taglets;

import com.sun.javadoc.ClassDoc;
import com.sun.javadoc.Doc;
import com.sun.javadoc.FieldDoc;
import com.sun.javadoc.ParamTag;
import com.sun.javadoc.SeeTag;
import com.sun.javadoc.Tag;
import com.sun.javadoc.ThrowsTag;
import com.sun.javadoc.Type;
import com.sun.tools.doclets.internal.toolkit.Configuration;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.taglets.DeprecatedTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.ParamTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.Taglet;
import com.sun.tools.doclets.internal.toolkit.taglets.TagletManager;
import com.sun.tools.doclets.internal.toolkit.util.MessageRetriever;

public abstract class TagletWriter {
    protected final boolean isFirstSentence;

    protected TagletWriter(boolean bl) {
        this.isFirstSentence = bl;
    }

    public abstract Content getOutputInstance();

    protected abstract Content codeTagOutput(Tag var1);

    protected abstract Content getDocRootOutput();

    protected abstract Content deprecatedTagOutput(Doc var1);

    protected abstract Content literalTagOutput(Tag var1);

    protected abstract MessageRetriever getMsgRetriever();

    protected abstract Content getParamHeader(String var1);

    protected abstract Content paramTagOutput(ParamTag var1, String var2);

    protected abstract Content propertyTagOutput(Tag var1, String var2);

    protected abstract Content returnTagOutput(Tag var1);

    protected abstract Content seeTagOutput(Doc var1, SeeTag[] var2);

    protected abstract Content simpleTagOutput(Tag[] var1, String var2);

    protected abstract Content simpleTagOutput(Tag var1, String var2);

    protected abstract Content getThrowsHeader();

    protected abstract Content throwsTagOutput(ThrowsTag var1);

    protected abstract Content throwsTagOutput(Type var1);

    protected abstract Content valueTagOutput(FieldDoc var1, String var2, boolean var3);

    public static void genTagOuput(TagletManager tagletManager, Doc doc, Taglet[] tagletArray, TagletWriter tagletWriter, Content content) {
        tagletManager.checkTags(doc, doc.tags(), false);
        tagletManager.checkTags(doc, doc.inlineTags(), true);
        Content content2 = null;
        for (int i = 0; i < tagletArray.length; ++i) {
            block3: {
                content2 = null;
                if (doc instanceof ClassDoc && tagletArray[i] instanceof ParamTaglet || tagletArray[i] instanceof DeprecatedTaglet) continue;
                try {
                    content2 = tagletArray[i].getTagletOutput(doc, tagletWriter);
                } catch (IllegalArgumentException illegalArgumentException) {
                    Tag[] tagArray = doc.tags(tagletArray[i].getName());
                    if (tagArray.length <= 0) break block3;
                    content2 = tagletArray[i].getTagletOutput(tagArray[0], tagletWriter);
                }
            }
            if (content2 == null) continue;
            tagletManager.seenCustomTag(tagletArray[i].getName());
            content.addContent(content2);
        }
    }

    public static Content getInlineTagOuput(TagletManager tagletManager, Tag tag, Tag tag2, TagletWriter tagletWriter) {
        Taglet[] tagletArray = tagletManager.getInlineCustomTaglets();
        for (int i = 0; i < tagletArray.length; ++i) {
            if (!("@" + tagletArray[i].getName()).equals(tag2.name())) continue;
            tagletManager.seenCustomTag(tagletArray[i].getName());
            Content content = tagletArray[i].getTagletOutput(tag != null && tagletArray[i].getName().equals("inheritDoc") ? tag : tag2, tagletWriter);
            return content;
        }
        return null;
    }

    public abstract Content commentTagsToOutput(Tag var1, Tag[] var2);

    public abstract Content commentTagsToOutput(Doc var1, Tag[] var2);

    public abstract Content commentTagsToOutput(Tag var1, Doc var2, Tag[] var3, boolean var4);

    public abstract Configuration configuration();
}

