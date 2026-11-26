/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.taglets;

import com.sun.javadoc.ExecutableMemberDoc;
import com.sun.javadoc.ProgramElementDoc;
import com.sun.javadoc.Tag;
import com.sun.tools.doclets.internal.toolkit.Configuration;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.taglets.BaseInlineTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.InheritableTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.Taglet;
import com.sun.tools.doclets.internal.toolkit.taglets.TagletWriter;
import com.sun.tools.doclets.internal.toolkit.util.DocFinder;

public class InheritDocTaglet
extends BaseInlineTaglet {
    public static final String INHERIT_DOC_INLINE_TAG = "{@inheritDoc}";

    public InheritDocTaglet() {
        this.name = "inheritDoc";
    }

    @Override
    public boolean inField() {
        return false;
    }

    @Override
    public boolean inConstructor() {
        return false;
    }

    @Override
    public boolean inOverview() {
        return false;
    }

    @Override
    public boolean inPackage() {
        return false;
    }

    @Override
    public boolean inType() {
        return true;
    }

    private Content retrieveInheritedDocumentation(TagletWriter tagletWriter, ProgramElementDoc programElementDoc, Tag tag, boolean bl) {
        Object object;
        Taglet taglet;
        Content content = tagletWriter.getOutputInstance();
        Configuration configuration = tagletWriter.configuration();
        Taglet taglet2 = taglet = tag == null ? null : configuration.tagletManager.getTaglet(tag.name());
        if (taglet != null && !(taglet instanceof InheritableTaglet)) {
            object = programElementDoc.name() + (programElementDoc instanceof ExecutableMemberDoc ? ((ExecutableMemberDoc)programElementDoc).flatSignature() : "");
            configuration.message.warning(programElementDoc.position(), "doclet.noInheritedDoc", object);
        }
        object = DocFinder.search(new DocFinder.Input(programElementDoc, (InheritableTaglet)taglet, tag, bl, true));
        if (((DocFinder.Output)object).isValidInheritDocTag) {
            if (((DocFinder.Output)object).inlineTags.length > 0) {
                content = tagletWriter.commentTagsToOutput(((DocFinder.Output)object).holderTag, ((DocFinder.Output)object).holder, ((DocFinder.Output)object).inlineTags, bl);
            }
        } else {
            String string = programElementDoc.name() + (programElementDoc instanceof ExecutableMemberDoc ? ((ExecutableMemberDoc)programElementDoc).flatSignature() : "");
            configuration.message.warning(programElementDoc.position(), "doclet.noInheritedDoc", string);
        }
        return content;
    }

    @Override
    public Content getTagletOutput(Tag tag, TagletWriter tagletWriter) {
        if (!(tag.holder() instanceof ProgramElementDoc)) {
            return tagletWriter.getOutputInstance();
        }
        return tag.name().equals("@inheritDoc") ? this.retrieveInheritedDocumentation(tagletWriter, (ProgramElementDoc)tag.holder(), null, tagletWriter.isFirstSentence) : this.retrieveInheritedDocumentation(tagletWriter, (ProgramElementDoc)tag.holder(), tag, tagletWriter.isFirstSentence);
    }
}

