/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.gbind;

import com.sun.tools.internal.xjc.reader.gbind.Element;
import com.sun.tools.internal.xjc.reader.gbind.ElementSet;
import java.util.LinkedHashSet;

public final class ElementSets {
    public static ElementSet union(ElementSet lhs, ElementSet rhs) {
        if (lhs.contains(rhs)) {
            return lhs;
        }
        if (lhs == ElementSet.EMPTY_SET) {
            return rhs;
        }
        if (rhs == ElementSet.EMPTY_SET) {
            return lhs;
        }
        return new MultiValueSet(lhs, rhs);
    }

    private static final class MultiValueSet
    extends LinkedHashSet<Element>
    implements ElementSet {
        public MultiValueSet(ElementSet lhs, ElementSet rhs) {
            this.addAll(lhs);
            this.addAll(rhs);
            assert (this.size() > 1);
        }

        private void addAll(ElementSet lhs) {
            if (lhs instanceof MultiValueSet) {
                super.addAll((MultiValueSet)lhs);
            } else {
                for (Element e : lhs) {
                    this.add(e);
                }
            }
        }

        @Override
        public boolean contains(ElementSet rhs) {
            return super.contains(rhs) || rhs == ElementSet.EMPTY_SET;
        }

        @Override
        public void addNext(Element element) {
            for (Element e : this) {
                e.addNext(element);
            }
        }
    }
}

