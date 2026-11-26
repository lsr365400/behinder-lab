/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.gbind;

import com.sun.tools.internal.xjc.reader.gbind.Element;
import java.util.Collections;
import java.util.Iterator;

interface ElementSet
extends Iterable<Element> {
    public static final ElementSet EMPTY_SET = new ElementSet(){

        @Override
        public void addNext(Element element) {
        }

        @Override
        public boolean contains(ElementSet element) {
            return this == element;
        }

        @Override
        public Iterator<Element> iterator() {
            return Collections.emptySet().iterator();
        }
    };

    public void addNext(Element var1);

    public boolean contains(ElementSet var1);
}

