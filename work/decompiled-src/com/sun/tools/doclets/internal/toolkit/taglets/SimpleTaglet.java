/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.taglets;

import com.sun.javadoc.Doc;
import com.sun.javadoc.Tag;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.taglets.BaseTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.InheritableTaglet;
import com.sun.tools.doclets.internal.toolkit.taglets.TagletWriter;
import com.sun.tools.doclets.internal.toolkit.util.DocFinder;
import com.sun.tools.javac.util.StringUtils;

public class SimpleTaglet
extends BaseTaglet
implements InheritableTaglet {
    public static final String EXCLUDED = "x";
    public static final String PACKAGE = "p";
    public static final String TYPE = "t";
    public static final String CONSTRUCTOR = "c";
    public static final String FIELD = "f";
    public static final String METHOD = "m";
    public static final String OVERVIEW = "o";
    public static final String ALL = "a";
    protected String tagName;
    protected String header;
    protected String locations;

    public SimpleTaglet(String string, String string2, String string3) {
        this.tagName = string;
        this.header = string2;
        string3 = StringUtils.toLowerCase(string3);
        this.locations = string3.indexOf(ALL) != -1 && string3.indexOf(EXCLUDED) == -1 ? "ptfmco" : string3;
    }

    @Override
    public String getName() {
        return this.tagName;
    }

    @Override
    public boolean inConstructor() {
        return this.locations.indexOf(CONSTRUCTOR) != -1 && this.locations.indexOf(EXCLUDED) == -1;
    }

    @Override
    public boolean inField() {
        return this.locations.indexOf(FIELD) != -1 && this.locations.indexOf(EXCLUDED) == -1;
    }

    @Override
    public boolean inMethod() {
        return this.locations.indexOf(METHOD) != -1 && this.locations.indexOf(EXCLUDED) == -1;
    }

    @Override
    public boolean inOverview() {
        return this.locations.indexOf(OVERVIEW) != -1 && this.locations.indexOf(EXCLUDED) == -1;
    }

    @Override
    public boolean inPackage() {
        return this.locations.indexOf(PACKAGE) != -1 && this.locations.indexOf(EXCLUDED) == -1;
    }

    @Override
    public boolean inType() {
        return this.locations.indexOf(TYPE) != -1 && this.locations.indexOf(EXCLUDED) == -1;
    }

    @Override
    public boolean isInlineTag() {
        return false;
    }

    @Override
    public void inherit(DocFinder.Input input, DocFinder.Output output) {
        Tag[] tagArray = input.element.tags(this.tagName);
        if (tagArray.length > 0) {
            output.holder = input.element;
            output.holderTag = tagArray[0];
            output.inlineTags = input.isFirstSentence ? tagArray[0].firstSentenceTags() : tagArray[0].inlineTags();
        }
    }

    @Override
    public Content getTagletOutput(Tag tag, TagletWriter tagletWriter) {
        return this.header == null || tag == null ? null : tagletWriter.simpleTagOutput(tag, this.header);
    }

    @Override
    public Content getTagletOutput(Doc doc, TagletWriter tagletWriter) {
        if (this.header == null || doc.tags(this.getName()).length == 0) {
            return null;
        }
        return tagletWriter.simpleTagOutput(doc.tags(this.getName()), this.header);
    }
}

