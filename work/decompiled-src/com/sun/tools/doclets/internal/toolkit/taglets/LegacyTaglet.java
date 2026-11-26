/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.taglets;

import com.sun.javadoc.Doc;
import com.sun.javadoc.Tag;
import com.sun.tools.doclets.formats.html.markup.RawHtml;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.taglets.Taglet;
import com.sun.tools.doclets.internal.toolkit.taglets.TagletWriter;

public class LegacyTaglet
implements Taglet {
    private com.sun.tools.doclets.Taglet legacyTaglet;

    public LegacyTaglet(com.sun.tools.doclets.Taglet taglet) {
        this.legacyTaglet = taglet;
    }

    @Override
    public boolean inField() {
        return this.legacyTaglet.isInlineTag() || this.legacyTaglet.inField();
    }

    @Override
    public boolean inConstructor() {
        return this.legacyTaglet.isInlineTag() || this.legacyTaglet.inConstructor();
    }

    @Override
    public boolean inMethod() {
        return this.legacyTaglet.isInlineTag() || this.legacyTaglet.inMethod();
    }

    @Override
    public boolean inOverview() {
        return this.legacyTaglet.isInlineTag() || this.legacyTaglet.inOverview();
    }

    @Override
    public boolean inPackage() {
        return this.legacyTaglet.isInlineTag() || this.legacyTaglet.inPackage();
    }

    @Override
    public boolean inType() {
        return this.legacyTaglet.isInlineTag() || this.legacyTaglet.inType();
    }

    @Override
    public boolean isInlineTag() {
        return this.legacyTaglet.isInlineTag();
    }

    @Override
    public String getName() {
        return this.legacyTaglet.getName();
    }

    @Override
    public Content getTagletOutput(Tag tag, TagletWriter tagletWriter) throws IllegalArgumentException {
        Content content = tagletWriter.getOutputInstance();
        content.addContent(new RawHtml(this.legacyTaglet.toString(tag)));
        return content;
    }

    @Override
    public Content getTagletOutput(Doc doc, TagletWriter tagletWriter) throws IllegalArgumentException {
        String string;
        Content content = tagletWriter.getOutputInstance();
        Tag[] tagArray = doc.tags(this.getName());
        if (tagArray.length > 0 && (string = this.legacyTaglet.toString(tagArray)) != null) {
            content.addContent(new RawHtml(string));
        }
        return content;
    }
}

