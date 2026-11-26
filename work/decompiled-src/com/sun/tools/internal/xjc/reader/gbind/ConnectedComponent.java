/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.gbind;

import com.sun.tools.internal.xjc.reader.gbind.Element;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class ConnectedComponent
implements Iterable<Element> {
    private final List<Element> elements = new ArrayList<Element>();
    boolean isRequired;

    public final boolean isCollection() {
        assert (!this.elements.isEmpty());
        if (this.elements.size() > 1) {
            return true;
        }
        Element n = this.elements.get(0);
        return n.hasSelfLoop();
    }

    public final boolean isRequired() {
        return this.isRequired;
    }

    void add(Element e) {
        assert (!this.elements.contains(e));
        this.elements.add(e);
    }

    @Override
    public Iterator<Element> iterator() {
        return this.elements.iterator();
    }

    public String toString() {
        String s = this.elements.toString();
        if (this.isRequired()) {
            s = s + '!';
        }
        if (this.isCollection()) {
            s = s + '*';
        }
        return s;
    }
}

