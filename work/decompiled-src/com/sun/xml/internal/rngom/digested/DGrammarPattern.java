/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.digested.DDefine;
import com.sun.xml.internal.rngom.digested.DPattern;
import com.sun.xml.internal.rngom.digested.DPatternVisitor;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class DGrammarPattern
extends DPattern
implements Iterable<DDefine> {
    private final Map<String, DDefine> patterns = new HashMap<String, DDefine>();
    DPattern start;

    public DPattern getStart() {
        return this.start;
    }

    public DDefine get(String name) {
        return this.patterns.get(name);
    }

    DDefine getOrAdd(String name) {
        if (this.patterns.containsKey(name)) {
            return this.get(name);
        }
        DDefine d = new DDefine(name);
        this.patterns.put(name, d);
        return d;
    }

    @Override
    public Iterator<DDefine> iterator() {
        return this.patterns.values().iterator();
    }

    @Override
    public boolean isNullable() {
        return this.start.isNullable();
    }

    @Override
    public <V> V accept(DPatternVisitor<V> visitor) {
        return visitor.onGrammar(this);
    }
}

