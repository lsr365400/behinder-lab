/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.gbind;

import com.sun.tools.internal.xjc.reader.gbind.ElementSet;
import com.sun.tools.internal.xjc.reader.gbind.ElementSets;
import com.sun.tools.internal.xjc.reader.gbind.Expression;

public final class Choice
extends Expression {
    private final Expression lhs;
    private final Expression rhs;
    private final boolean isNullable;

    public Choice(Expression lhs, Expression rhs) {
        this.lhs = lhs;
        this.rhs = rhs;
        this.isNullable = lhs.isNullable() || rhs.isNullable();
    }

    @Override
    boolean isNullable() {
        return this.isNullable;
    }

    @Override
    ElementSet lastSet() {
        return ElementSets.union(this.lhs.lastSet(), this.rhs.lastSet());
    }

    @Override
    void buildDAG(ElementSet incoming) {
        this.lhs.buildDAG(incoming);
        this.rhs.buildDAG(incoming);
    }

    public String toString() {
        return '(' + this.lhs.toString() + '|' + this.rhs.toString() + ')';
    }
}

