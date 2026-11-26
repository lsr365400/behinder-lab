/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javadoc;

import com.sun.javadoc.MemberDoc;
import com.sun.source.util.TreePath;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javadoc.DocEnv;
import com.sun.tools.javadoc.ProgramElementDocImpl;

public abstract class MemberDocImpl
extends ProgramElementDocImpl
implements MemberDoc {
    public MemberDocImpl(DocEnv docEnv, Symbol symbol, TreePath treePath) {
        super(docEnv, symbol, treePath);
    }

    @Override
    public abstract boolean isSynthetic();
}

