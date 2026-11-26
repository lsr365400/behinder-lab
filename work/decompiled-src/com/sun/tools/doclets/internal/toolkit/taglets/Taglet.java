/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.taglets;

import com.sun.javadoc.Doc;
import com.sun.javadoc.Tag;
import com.sun.tools.doclets.internal.toolkit.Content;
import com.sun.tools.doclets.internal.toolkit.taglets.TagletWriter;

public interface Taglet {
    public boolean inField();

    public boolean inConstructor();

    public boolean inMethod();

    public boolean inOverview();

    public boolean inPackage();

    public boolean inType();

    public boolean isInlineTag();

    public String getName();

    public Content getTagletOutput(Tag var1, TagletWriter var2) throws IllegalArgumentException;

    public Content getTagletOutput(Doc var1, TagletWriter var2) throws IllegalArgumentException;

    public String toString();
}

