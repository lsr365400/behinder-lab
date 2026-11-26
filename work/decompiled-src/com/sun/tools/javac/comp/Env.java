/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.comp;

import com.sun.tools.javac.tree.JCTree;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class Env<A>
implements Iterable<Env<A>> {
    public Env<A> next = null;
    public Env<A> outer = null;
    public JCTree tree;
    public JCTree.JCCompilationUnit toplevel;
    public JCTree.JCClassDecl enclClass;
    public JCTree.JCMethodDecl enclMethod;
    public A info;
    public boolean baseClause = false;

    public Env(JCTree jCTree, A a) {
        this.tree = jCTree;
        this.toplevel = null;
        this.enclClass = null;
        this.enclMethod = null;
        this.info = a;
    }

    public Env<A> dup(JCTree jCTree, A a) {
        return this.dupto(new Env<A>(jCTree, a));
    }

    public Env<A> dupto(Env<A> env) {
        env.next = this;
        env.outer = this.outer;
        env.toplevel = this.toplevel;
        env.enclClass = this.enclClass;
        env.enclMethod = this.enclMethod;
        return env;
    }

    public Env<A> dup(JCTree jCTree) {
        return this.dup(jCTree, this.info);
    }

    public Env<A> enclosing(JCTree.Tag tag) {
        Env<A> env = this;
        while (env != null && !env.tree.hasTag(tag)) {
            env = env.next;
        }
        return env;
    }

    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("Env[").append(this.info);
        if (this.outer != null) {
            stringBuilder.append(",outer=").append(this.outer);
        }
        stringBuilder.append("]");
        return stringBuilder.toString();
    }

    @Override
    public Iterator<Env<A>> iterator() {
        return new Iterator<Env<A>>(){
            Env<A> next;
            {
                this.next = Env.this;
            }

            @Override
            public boolean hasNext() {
                return this.next.outer != null;
            }

            @Override
            public Env<A> next() {
                if (this.hasNext()) {
                    Env env = this.next;
                    this.next = env.outer;
                    return env;
                }
                throw new NoSuchElementException();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
        };
    }
}

