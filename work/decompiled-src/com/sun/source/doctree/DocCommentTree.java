/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.doctree;

import com.sun.source.doctree.DocTree;
import java.util.List;
import jdk.Exported;

@Exported
public interface DocCommentTree
extends DocTree {
    public List<? extends DocTree> getFirstSentence();

    public List<? extends DocTree> getBody();

    public List<? extends DocTree> getBlockTags();
}

