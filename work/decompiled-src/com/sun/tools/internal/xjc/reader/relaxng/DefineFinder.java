/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.relaxng;

import com.sun.xml.internal.rngom.digested.DDefine;
import com.sun.xml.internal.rngom.digested.DGrammarPattern;
import com.sun.xml.internal.rngom.digested.DPatternWalker;
import com.sun.xml.internal.rngom.digested.DRefPattern;
import java.util.HashSet;
import java.util.Set;

final class DefineFinder
extends DPatternWalker {
    public final Set<DDefine> defs = new HashSet<DDefine>();

    DefineFinder() {
    }

    @Override
    public Void onGrammar(DGrammarPattern p) {
        for (DDefine def : p) {
            this.defs.add(def);
            def.getPattern().accept(this);
        }
        return p.getStart().accept(this);
    }

    @Override
    public Void onRef(DRefPattern p) {
        return null;
    }
}

