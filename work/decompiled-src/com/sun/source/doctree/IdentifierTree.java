/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.doctree;

import com.sun.source.doctree.DocTree;
import javax.lang.model.element.Name;
import jdk.Exported;

@Exported
public interface IdentifierTree
extends DocTree {
    public Name getName();
}

