/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.comp;

import com.sun.tools.javac.comp.AttrContext;
import com.sun.tools.javac.comp.Env;
import com.sun.tools.javac.tree.JCTree;

public class AttrContextEnv
extends Env<AttrContext> {
    public AttrContextEnv(JCTree jCTree, AttrContext attrContext) {
        super(jCTree, attrContext);
    }
}

