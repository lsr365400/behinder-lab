/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.doctree;

import com.sun.source.doctree.InlineTagTree;
import com.sun.source.doctree.ReferenceTree;
import jdk.Exported;

@Exported
public interface ValueTree
extends InlineTagTree {
    public ReferenceTree getReference();
}

