/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.doctree;

import com.sun.source.doctree.InlineTagTree;
import com.sun.source.doctree.TextTree;
import jdk.Exported;

@Exported
public interface LiteralTree
extends InlineTagTree {
    public TextTree getBody();
}

