/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets;

import com.sun.javadoc.Tag;

public interface Taglet {
    public boolean inField();

    public boolean inConstructor();

    public boolean inMethod();

    public boolean inOverview();

    public boolean inPackage();

    public boolean inType();

    public boolean isInlineTag();

    public String getName();

    public String toString(Tag var1);

    public String toString(Tag[] var1);
}

