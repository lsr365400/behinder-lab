/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.util;

import java.util.Objects;

public class Pair<A, B> {
    public final A fst;
    public final B snd;

    public Pair(A a, B b) {
        this.fst = a;
        this.snd = b;
    }

    public String toString() {
        return "Pair[" + this.fst + "," + this.snd + "]";
    }

    public boolean equals(Object object) {
        return object instanceof Pair && Objects.equals(this.fst, ((Pair)object).fst) && Objects.equals(this.snd, ((Pair)object).snd);
    }

    public int hashCode() {
        if (this.fst == null) {
            return this.snd == null ? 0 : this.snd.hashCode() + 1;
        }
        if (this.snd == null) {
            return this.fst.hashCode() + 2;
        }
        return this.fst.hashCode() * 17 + this.snd.hashCode();
    }

    public static <A, B> Pair<A, B> of(A a, B b) {
        return new Pair<A, B>(a, b);
    }
}

