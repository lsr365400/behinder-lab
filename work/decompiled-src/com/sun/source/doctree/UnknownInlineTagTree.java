/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.doctree;

import com.sun.source.doctree.DocTree;
import com.sun.source.doctree.InlineTagTree;
import java.util.List;
import jdk.Exported;

@Exported
public interface UnknownInlineTagTree
extends InlineTagTree {
    public List<? extends DocTree> getContent();
}

