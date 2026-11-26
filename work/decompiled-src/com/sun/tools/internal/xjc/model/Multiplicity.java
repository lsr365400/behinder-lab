/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import java.math.BigInteger;

public final class Multiplicity {
    public final BigInteger min;
    public final BigInteger max;
    public static final Multiplicity ZERO = new Multiplicity(0, 0);
    public static final Multiplicity ONE = new Multiplicity(1, 1);
    public static final Multiplicity OPTIONAL = new Multiplicity(0, 1);
    public static final Multiplicity STAR = new Multiplicity(0, null);
    public static final Multiplicity PLUS = new Multiplicity(1, null);

    public static Multiplicity create(BigInteger min, BigInteger max) {
        if (BigInteger.ZERO.equals(min) && max == null) {
            return STAR;
        }
        if (BigInteger.ONE.equals(min) && max == null) {
            return PLUS;
        }
        if (max != null) {
            if (BigInteger.ZERO.equals(min) && BigInteger.ZERO.equals(max)) {
                return ZERO;
            }
            if (BigInteger.ZERO.equals(min) && BigInteger.ONE.equals(max)) {
                return OPTIONAL;
            }
            if (BigInteger.ONE.equals(min) && BigInteger.ONE.equals(max)) {
                return ONE;
            }
        }
        return new Multiplicity(min, max);
    }

    public static Multiplicity create(int min, Integer max) {
        return Multiplicity.create(BigInteger.valueOf(min), BigInteger.valueOf(max.intValue()));
    }

    private Multiplicity(BigInteger min, BigInteger max) {
        this.min = min;
        this.max = max;
    }

    private Multiplicity(int min, int max) {
        this(BigInteger.valueOf(min), BigInteger.valueOf(max));
    }

    private Multiplicity(int min, Integer max) {
        this(BigInteger.valueOf(min), max == null ? null : BigInteger.valueOf(max.intValue()));
    }

    public boolean equals(Object o) {
        if (!(o instanceof Multiplicity)) {
            return false;
        }
        Multiplicity that = (Multiplicity)o;
        if (!this.min.equals(that.min)) {
            return false;
        }
        return !(this.max != null ? !this.max.equals(that.max) : that.max != null);
    }

    public int hashCode() {
        return this.min.add(this.max).intValue();
    }

    public boolean isUnique() {
        if (this.max == null) {
            return false;
        }
        return BigInteger.ONE.equals(this.min) && BigInteger.ONE.equals(this.max);
    }

    public boolean isOptional() {
        if (this.max == null) {
            return false;
        }
        return BigInteger.ZERO.equals(this.min) && BigInteger.ONE.equals(this.max);
    }

    public boolean isAtMostOnce() {
        if (this.max == null) {
            return false;
        }
        return this.max.compareTo(BigInteger.ONE) <= 0;
    }

    public boolean isZero() {
        if (this.max == null) {
            return false;
        }
        return BigInteger.ZERO.equals(this.max);
    }

    public boolean includes(Multiplicity rhs) {
        if (rhs.min.compareTo(this.min) == -1) {
            return false;
        }
        if (this.max == null) {
            return true;
        }
        if (rhs.max == null) {
            return false;
        }
        return rhs.max.compareTo(this.max) <= 0;
    }

    public String getMaxString() {
        if (this.max == null) {
            return "unbounded";
        }
        return this.max.toString();
    }

    public String toString() {
        return "(" + this.min + ',' + this.getMaxString() + ')';
    }

    public static Multiplicity choice(Multiplicity lhs, Multiplicity rhs) {
        return Multiplicity.create(lhs.min.min(rhs.min), lhs.max == null || rhs.max == null ? null : lhs.max.max(rhs.max));
    }

    public static Multiplicity group(Multiplicity lhs, Multiplicity rhs) {
        return Multiplicity.create(lhs.min.add(rhs.min), lhs.max == null || rhs.max == null ? null : lhs.max.add(rhs.max));
    }

    public static Multiplicity multiply(Multiplicity lhs, Multiplicity rhs) {
        BigInteger min = lhs.min.multiply(rhs.min);
        Object max = Multiplicity.isZero(lhs.max) || Multiplicity.isZero(rhs.max) ? BigInteger.ZERO : (lhs.max == null || rhs.max == null ? null : lhs.max.multiply(rhs.max));
        return Multiplicity.create(min, (BigInteger)max);
    }

    private static boolean isZero(BigInteger i) {
        return i != null && BigInteger.ZERO.equals(i);
    }

    public static Multiplicity oneOrMore(Multiplicity c) {
        if (c.max == null) {
            return c;
        }
        if (BigInteger.ZERO.equals(c.max)) {
            return c;
        }
        return Multiplicity.create(c.min, null);
    }

    public Multiplicity makeOptional() {
        if (BigInteger.ZERO.equals(this.min)) {
            return this;
        }
        return Multiplicity.create(BigInteger.ZERO, this.max);
    }

    public Multiplicity makeRepeated() {
        if (this.max == null || BigInteger.ZERO.equals(this.max)) {
            return this;
        }
        return Multiplicity.create(this.min, null);
    }
}

