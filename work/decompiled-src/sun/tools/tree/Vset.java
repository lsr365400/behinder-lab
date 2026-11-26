/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.java.Constants;

public final class Vset
implements Constants {
    long vset;
    long uset;
    long[] x;
    static final long[] emptyX = new long[0];
    static final long[] fullX = new long[0];
    static final int VBITS = 64;
    static final Vset DEAD_END = new Vset(-1L, -1L, fullX);

    public Vset() {
        this.x = emptyX;
    }

    private Vset(long l, long l2, long[] lArray) {
        this.vset = l;
        this.uset = l2;
        this.x = lArray;
    }

    public Vset copy() {
        if (this == DEAD_END) {
            return this;
        }
        Vset vset = new Vset(this.vset, this.uset, this.x);
        if (this.x.length > 0) {
            vset.growX(this.x.length);
        }
        return vset;
    }

    private void growX(int n) {
        long[] lArray = new long[n];
        long[] lArray2 = this.x;
        for (int i = 0; i < lArray2.length; ++i) {
            lArray[i] = lArray2[i];
        }
        this.x = lArray;
    }

    public boolean isDeadEnd() {
        return this == DEAD_END;
    }

    public boolean isReallyDeadEnd() {
        return this.x == fullX;
    }

    public Vset clearDeadEnd() {
        if (this == DEAD_END) {
            return new Vset(-1L, -1L, fullX);
        }
        return this;
    }

    public boolean testVar(int n) {
        long l = 1L << n;
        if (n >= 64) {
            int n2 = (n / 64 - 1) * 2;
            if (n2 >= this.x.length) {
                return this.x == fullX;
            }
            return (this.x[n2] & l) != 0L;
        }
        return (this.vset & l) != 0L;
    }

    public boolean testVarUnassigned(int n) {
        long l = 1L << n;
        if (n >= 64) {
            int n2 = (n / 64 - 1) * 2 + 1;
            if (n2 >= this.x.length) {
                return this.x == fullX;
            }
            return (this.x[n2] & l) != 0L;
        }
        return (this.uset & l) != 0L;
    }

    public Vset addVar(int n) {
        if (this.x == fullX) {
            return this;
        }
        long l = 1L << n;
        if (n >= 64) {
            int n2 = (n / 64 - 1) * 2;
            if (n2 >= this.x.length) {
                this.growX(n2 + 1);
            }
            int n3 = n2;
            this.x[n3] = this.x[n3] | l;
            if (n2 + 1 < this.x.length) {
                int n4 = n2 + 1;
                this.x[n4] = this.x[n4] & (l ^ 0xFFFFFFFFFFFFFFFFL);
            }
        } else {
            this.vset |= l;
            this.uset &= l ^ 0xFFFFFFFFFFFFFFFFL;
        }
        return this;
    }

    public Vset addVarUnassigned(int n) {
        if (this.x == fullX) {
            return this;
        }
        long l = 1L << n;
        if (n >= 64) {
            int n2 = (n / 64 - 1) * 2 + 1;
            if (n2 >= this.x.length) {
                this.growX(n2 + 1);
            }
            int n3 = n2;
            this.x[n3] = this.x[n3] | l;
            int n4 = n2 - 1;
            this.x[n4] = this.x[n4] & (l ^ 0xFFFFFFFFFFFFFFFFL);
        } else {
            this.uset |= l;
            this.vset &= l ^ 0xFFFFFFFFFFFFFFFFL;
        }
        return this;
    }

    public Vset clearVar(int n) {
        if (this.x == fullX) {
            return this;
        }
        long l = 1L << n;
        if (n >= 64) {
            int n2 = (n / 64 - 1) * 2;
            if (n2 >= this.x.length) {
                return this;
            }
            int n3 = n2;
            this.x[n3] = this.x[n3] & (l ^ 0xFFFFFFFFFFFFFFFFL);
            if (n2 + 1 < this.x.length) {
                int n4 = n2 + 1;
                this.x[n4] = this.x[n4] & (l ^ 0xFFFFFFFFFFFFFFFFL);
            }
        } else {
            this.vset &= l ^ 0xFFFFFFFFFFFFFFFFL;
            this.uset &= l ^ 0xFFFFFFFFFFFFFFFFL;
        }
        return this;
    }

    public Vset join(Vset vset) {
        if (this == DEAD_END) {
            return vset.copy();
        }
        if (vset == DEAD_END) {
            return this;
        }
        if (this.x == fullX) {
            return vset.copy();
        }
        if (vset.x == fullX) {
            return this;
        }
        this.vset &= vset.vset;
        this.uset &= vset.uset;
        if (vset.x == emptyX) {
            this.x = emptyX;
        } else {
            int n;
            long[] lArray = vset.x;
            int n2 = this.x.length;
            int n3 = lArray.length < n2 ? lArray.length : n2;
            for (n = 0; n < n3; ++n) {
                int n4 = n;
                this.x[n4] = this.x[n4] & lArray[n];
            }
            for (n = n3; n < n2; ++n) {
                this.x[n] = 0L;
            }
        }
        return this;
    }

    public Vset addDAandJoinDU(Vset vset) {
        int n;
        if (this == DEAD_END) {
            return this;
        }
        if (vset == DEAD_END) {
            return vset;
        }
        if (this.x == fullX) {
            return this;
        }
        if (vset.x == fullX) {
            return vset.copy();
        }
        this.vset |= vset.vset;
        this.uset = this.uset & vset.uset & (vset.vset ^ 0xFFFFFFFFFFFFFFFFL);
        int n2 = this.x.length;
        long[] lArray = vset.x;
        int n3 = lArray.length;
        if (lArray != emptyX) {
            if (n3 > n2) {
                this.growX(n3);
            }
            for (n = 0; n < n3; ++n) {
                int n4 = n;
                this.x[n4] = this.x[n4] | lArray[n];
                if (++n == n3) break;
                this.x[n] = this.x[n] & lArray[n] & (lArray[n - 1] ^ 0xFFFFFFFFFFFFFFFFL);
            }
        }
        for (n = n3 | 1; n < n2; n += 2) {
            this.x[n] = 0L;
        }
        return this;
    }

    public static Vset firstDAandSecondDU(Vset vset, Vset vset2) {
        if (vset.x == fullX) {
            return vset.copy();
        }
        long[] lArray = vset.x;
        int n = lArray.length;
        long[] lArray2 = vset2.x;
        int n2 = lArray2.length;
        int n3 = n > n2 ? n : n2;
        long[] lArray3 = emptyX;
        if (n3 > 0) {
            int n4;
            lArray3 = new long[n3];
            for (n4 = 0; n4 < n; n4 += 2) {
                lArray3[n4] = lArray[n4];
            }
            for (n4 = 1; n4 < n2; n4 += 2) {
                lArray3[n4] = lArray2[n4];
            }
        }
        return new Vset(vset.vset, vset2.uset, lArray3);
    }

    public Vset removeAdditionalVars(int n) {
        if (this.x == fullX) {
            return this;
        }
        long l = 1L << n;
        if (n >= 64) {
            int n2 = (n / 64 - 1) * 2;
            if (n2 < this.x.length) {
                int n3 = n2++;
                this.x[n3] = this.x[n3] & l - 1L;
                if (n2 < this.x.length) {
                    int n4 = n2;
                    this.x[n4] = this.x[n4] & l - 1L;
                }
                while (++n2 < this.x.length) {
                    this.x[n2] = 0L;
                }
            }
        } else {
            if (this.x.length > 0) {
                this.x = emptyX;
            }
            this.vset &= l - 1L;
            this.uset &= l - 1L;
        }
        return this;
    }

    public int varLimit() {
        int n;
        long l;
        block5: {
            for (int i = this.x.length / 2 * 2; i >= 0; i -= 2) {
                if (i == this.x.length) continue;
                l = this.x[i];
                if (i + 1 < this.x.length) {
                    l |= this.x[i + 1];
                }
                if (l == 0L) continue;
                n = (i / 2 + 1) * 64;
                break block5;
            }
            l = this.vset;
            if ((l |= this.uset) != 0L) {
                n = 0;
            } else {
                return 0;
            }
        }
        while (l != 0L) {
            ++n;
            l >>>= 1;
        }
        return n;
    }

    public String toString() {
        if (this == DEAD_END) {
            return "{DEAD_END}";
        }
        StringBuffer stringBuffer = new StringBuffer("{");
        int n = 64 * (1 + (this.x.length + 1) / 2);
        for (int i = 0; i < n; ++i) {
            if (this.testVarUnassigned(i)) continue;
            if (stringBuffer.length() > 1) {
                stringBuffer.append(' ');
            }
            stringBuffer.append(i);
            if (this.testVar(i)) continue;
            stringBuffer.append('?');
        }
        if (this.x == fullX) {
            stringBuffer.append("...DEAD_END");
        }
        stringBuffer.append('}');
        return stringBuffer.toString();
    }
}

