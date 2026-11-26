/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.model;

import com.sun.tools.javac.code.Scope;
import com.sun.tools.javac.code.Symbol;
import java.util.AbstractList;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class FilteredMemberList
extends AbstractList<Symbol> {
    private final Scope scope;

    public FilteredMemberList(Scope scope) {
        this.scope = scope;
    }

    @Override
    public int size() {
        int n = 0;
        Scope.Entry entry = this.scope.elems;
        while (entry != null) {
            if (!FilteredMemberList.unwanted(entry.sym)) {
                ++n;
            }
            entry = entry.sibling;
        }
        return n;
    }

    @Override
    public Symbol get(int n) {
        Scope.Entry entry = this.scope.elems;
        while (entry != null) {
            if (!FilteredMemberList.unwanted(entry.sym) && n-- == 0) {
                return entry.sym;
            }
            entry = entry.sibling;
        }
        throw new IndexOutOfBoundsException();
    }

    @Override
    public Iterator<Symbol> iterator() {
        return new Iterator<Symbol>(){
            private Scope.Entry nextEntry;
            private boolean hasNextForSure;
            {
                this.nextEntry = ((FilteredMemberList)FilteredMemberList.this).scope.elems;
                this.hasNextForSure = false;
            }

            @Override
            public boolean hasNext() {
                if (this.hasNextForSure) {
                    return true;
                }
                while (this.nextEntry != null && FilteredMemberList.unwanted(this.nextEntry.sym)) {
                    this.nextEntry = this.nextEntry.sibling;
                }
                this.hasNextForSure = this.nextEntry != null;
                return this.hasNextForSure;
            }

            @Override
            public Symbol next() {
                if (this.hasNext()) {
                    Symbol symbol = this.nextEntry.sym;
                    this.nextEntry = this.nextEntry.sibling;
                    this.hasNextForSure = false;
                    return symbol;
                }
                throw new NoSuchElementException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
        };
    }

    private static boolean unwanted(Symbol symbol) {
        return symbol == null || (symbol.flags() & 0x1000L) != 0L;
    }
}

