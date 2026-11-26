/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.digested.DPattern;
import java.util.Iterator;

public abstract class DContainerPattern
extends DPattern
implements Iterable<DPattern> {
    private DPattern head;
    private DPattern tail;

    public DPattern firstChild() {
        return this.head;
    }

    public DPattern lastChild() {
        return this.tail;
    }

    public int countChildren() {
        int i = 0;
        DPattern p = this.firstChild();
        while (p != null) {
            ++i;
            p = p.next;
        }
        return i;
    }

    @Override
    public Iterator<DPattern> iterator() {
        return new Iterator<DPattern>(){
            DPattern next;
            {
                this.next = DContainerPattern.this.head;
            }

            @Override
            public boolean hasNext() {
                return this.next != null;
            }

            @Override
            public DPattern next() {
                DPattern r = this.next;
                this.next = this.next.next;
                return r;
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
        };
    }

    void add(DPattern child) {
        if (this.tail == null) {
            child.next = null;
            child.prev = null;
            this.head = this.tail = child;
        } else {
            child.prev = this.tail;
            this.tail.next = child;
            child.next = null;
            this.tail = child;
        }
    }
}

