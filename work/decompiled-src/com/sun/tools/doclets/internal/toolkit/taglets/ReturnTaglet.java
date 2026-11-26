/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.taglets;

import com.sun.javadoc.Doc;
import com.sun.javadoc.MethodDoc;
import com.sun.javadoc.ProgramElementDoc;
import com.sun.javadoc.Tag;
import com.sun.javadoc.Type;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.taglets.BaseExecutableMemberTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.InheritableTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.TagletWriter;
import com.sun.tools.doclets.internal.toolkit.util.DocFinder;

public class ReturnTaglet
extends BaseExecutableMemberTaglet
implements InheritableTaglet {
    public ReturnTaglet() {
        this.name = "return";
    }

    @Override
    public void inherit(DocFinder.Input input, DocFinder.Output output) {
        Tag[] tagArray = input.element.tags("return");
        if (tagArray.length > 0) {
            output.holder = input.element;
            output.holderTag = tagArray[0];
            output.inlineTags = input.isFirstSentence ? tagArray[0].firstSentenceTags() : tagArray[0].inlineTags();
        }
    }

    @Override
    public boolean inConstructor() {
        return false;
    }

    @Override
    public Content getTagletOutput(Doc doc, TagletWriter tagletWriter) {
        Type type = ((MethodDoc)doc).returnType();
        Tag[] tagArray = doc.tags(this.name);
        if (type.isPrimitive() && type.typeName().equals("void")) {
            if (tagArray.length > 0) {
                tagletWriter.getMsgRetriever().warning(doc.position(), "doclet.Return_tag_on_void_method", new Object[0]);
            }
            return null;
        }
        if (tagArray.length == 0) {
            Tag[] tagArray2;
            DocFinder.Output output = DocFinder.search(new DocFinder.Input((ProgramElementDoc)((MethodDoc)doc), this));
            if (output.holderTag == null) {
                tagArray2 = tagArray;
            } else {
                Tag[] tagArray3 = new Tag[1];
                tagArray2 = tagArray3;
                tagArray3[0] = output.holderTag;
            }
            tagArray = tagArray2;
        }
        return tagArray.length > 0 ? tagletWriter.returnTagOutput(tagArray[0]) : null;
    }
}

