/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.gbind;

import com.sun.tools.internal.xjc.reader.gbind.ElementSet;
import com.sun.tools.internal.xjc.reader.gbind.ElementSets;
import com.sun.tools.internal.xjc.reader.gbind.Expression;

public final class OneOrMore
extends Expression {
    private final Expression child;

    public OneOrMore(Expression child) {
        this.child = child;
    }

    @Override
    ElementSet lastSet() {
        return this.child.lastSet();
    }

    @Override
    boolean isNullable() {
        return this.child.isNullable();
    }

    @Override
    void buildDAG(ElementSet incoming) {
        this.child.buildDAG(ElementSets.union(incoming, this.child.lastSet()));
    }

    public String toString() {
        return this.child.toString() + '+';
    }
}

