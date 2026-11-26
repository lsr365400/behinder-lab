/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.taglets;

import com.sun.javadoc.Doc;
import com.sun.javadoc.Tag;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.taglets.Taglet;
import com.sun.tools.doclets.internal.toolkit.taglets.TagletWriter;

public abstract class BaseTaglet
implements Taglet {
    protected String name = "Default";

    @Override
    public boolean inConstructor() {
        return true;
    }

    @Override
    public boolean inField() {
        return true;
    }

    @Override
    public boolean inMethod() {
        return true;
    }

    @Override
    public boolean inOverview() {
        return true;
    }

    @Override
    public boolean inPackage() {
        return true;
    }

    @Override
    public boolean inType() {
        return true;
    }

    @Override
    public boolean isInlineTag() {
        return false;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public Content getTagletOutput(Tag tag, TagletWriter tagletWriter) {
        throw new IllegalArgumentException("Method not supported in taglet " + this.getName() + ".");
    }

    @Override
    public Content getTagletOutput(Doc doc, TagletWriter tagletWriter) {
        throw new IllegalArgumentException("Method not supported in taglet " + this.getName() + ".");
    }
}

