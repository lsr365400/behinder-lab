/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.taglets;

import com.sun.tools.doclets.internal.toolkit.taglets.Taglet;
import com.sun.tools.doclets.internal.toolkit.util.DocFinder;

public interface InheritableTaglet
extends Taglet {
    public void inherit(DocFinder.Input var1, DocFinder.Output var2);
}

