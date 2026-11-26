/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.taglets;

import com.sun.javadoc.Doc;
import com.sun.javadoc.MethodDoc;
import com.sun.javadoc.ProgramElementDoc;
import com.sun.javadoc.SeeTag;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.taglets.BaseTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.InheritableTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.TagletWriter;
import com.sun.tools.doclets.internal.toolkit.util.DocFinder;

public class SeeTaglet
extends BaseTaglet
implements InheritableTaglet {
    public SeeTaglet() {
        this.name = "see";
    }

    @Override
    public void inherit(DocFinder.Input input, DocFinder.Output output) {
        SeeTag[] seeTagArray = input.element.seeTags();
        if (seeTagArray.length > 0) {
            output.holder = input.element;
            output.holderTag = seeTagArray[0];
            output.inlineTags = input.isFirstSentence ? seeTagArray[0].firstSentenceTags() : seeTagArray[0].inlineTags();
        }
    }

    @Override
    public Content getTagletOutput(Doc doc, TagletWriter tagletWriter) {
        SeeTag[] seeTagArray = doc.seeTags();
        if (seeTagArray.length == 0 && doc instanceof MethodDoc) {
            DocFinder.Output output = DocFinder.search(new DocFinder.Input((ProgramElementDoc)((MethodDoc)doc), this));
            if (output.holder != null) {
                seeTagArray = output.holder.seeTags();
            }
        }
        return tagletWriter.seeTagOutput(doc, seeTagArray);
    }
}

