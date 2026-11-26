/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.example.debug.tty;

import com.sun.jdi.ThreadGroupReference;
import com.sun.jdi.ThreadReference;
import com.sun.tools.example.debug.tty.ThreadGroupIterator;
import java.util.Iterator;
import java.util.List;

class ThreadIterator
implements Iterator<ThreadReference> {
    Iterator<ThreadReference> it = null;
    ThreadGroupIterator tgi;

    ThreadIterator(ThreadGroupReference threadGroupReference) {
        this.tgi = new ThreadGroupIterator(threadGroupReference);
    }

    ThreadIterator(List<ThreadGroupReference> list) {
        this.tgi = new ThreadGroupIterator(list);
    }

    ThreadIterator() {
        this.tgi = new ThreadGroupIterator();
    }

    @Override
    public boolean hasNext() {
        while (this.it == null || !this.it.hasNext()) {
            if (!this.tgi.hasNext()) {
                return false;
            }
            this.it = this.tgi.nextThreadGroup().threads().iterator();
        }
        return true;
    }

    @Override
    public ThreadReference next() {
        return this.it.next();
    }

    public ThreadReference nextThread() {
        return this.next();
    }

    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }
}

