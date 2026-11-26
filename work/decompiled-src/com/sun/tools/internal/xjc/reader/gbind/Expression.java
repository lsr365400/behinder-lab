/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.gbind;

import com.sun.tools.internal.xjc.reader.gbind.ElementSet;

public abstract class Expression {
    public static final Expression EPSILON = new Expression(){

        @Override
        ElementSet lastSet() {
            return ElementSet.EMPTY_SET;
        }

        @Override
        boolean isNullable() {
            return true;
        }

        @Override
        void buildDAG(ElementSet incoming) {
        }

        public String toString() {
            return "-";
        }
    };

    abstract ElementSet lastSet();

    abstract boolean isNullable();

    abstract void buildDAG(ElementSet var1);
}

