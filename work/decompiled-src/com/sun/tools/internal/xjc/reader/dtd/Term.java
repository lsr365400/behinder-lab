/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.dtd;

import com.sun.tools.internal.xjc.reader.dtd.Block;
import java.util.List;

abstract class Term {
    static final Term EMPTY = new Term(){

        @Override
        void normalize(List<Block> r, boolean optional) {
        }

        @Override
        void addAllElements(Block b) {
        }

        @Override
        boolean isOptional() {
            return false;
        }

        @Override
        boolean isRepeated() {
            return false;
        }
    };

    Term() {
    }

    abstract void normalize(List<Block> var1, boolean var2);

    abstract void addAllElements(Block var1);

    abstract boolean isOptional();

    abstract boolean isRepeated();
}

