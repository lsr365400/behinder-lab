/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.scd;

import com.sun.xml.internal.xsom.SCD;
import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.impl.scd.Axis;
import com.sun.xml.internal.xsom.impl.scd.Iterators;
import com.sun.xml.internal.xsom.impl.scd.Step;
import java.util.Iterator;

public final class SCDImpl
extends SCD {
    private final Step[] steps;
    private final String text;

    public SCDImpl(String text, Step[] steps) {
        this.text = text;
        this.steps = steps;
    }

    @Override
    public Iterator<XSComponent> select(Iterator<? extends XSComponent> contextNode) {
        Iterator<XSComponent> nodeSet = contextNode;
        int len = this.steps.length;
        for (int i = 0; i < len; ++i) {
            if (i != 0 && i != len - 1 && !this.steps[i - 1].axis.isModelGroup() && this.steps[i].axis.isModelGroup()) {
                nodeSet = new Iterators.Unique<XSComponent>(new Iterators.Map<XSComponent, XSComponent>(nodeSet){

                    @Override
                    protected Iterator<XSComponent> apply(XSComponent u) {
                        return new Iterators.Union<XSComponent>(Iterators.singleton(u), Axis.INTERMEDIATE_SKIP.iterator(u));
                    }
                });
            }
            nodeSet = this.steps[i].evaluate(nodeSet);
        }
        return nodeSet;
    }

    @Override
    public String toString() {
        return this.text;
    }
}

