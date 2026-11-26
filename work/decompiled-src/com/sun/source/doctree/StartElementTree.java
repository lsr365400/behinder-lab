/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.doctree;

import com.sun.source.doctree.DocTree;
import java.util.List;
import javax.lang.model.element.Name;
import jdk.Exported;

@Exported
public interface StartElementTree
extends DocTree {
    public Name getName();

    public List<? extends DocTree> getAttributes();

    public boolean isSelfClosing();
}

