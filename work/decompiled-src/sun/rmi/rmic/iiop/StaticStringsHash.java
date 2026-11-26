/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.rmi.rmic.iiop;

public class StaticStringsHash {
    public String[] strings = null;
    public int[] keys = null;
    public int[][] buckets = null;
    public String method = null;
    private int length;
    private int[] tempKeys;
    private int[] bucketSizes;
    private int bucketCount;
    private int maxDepth;
    private int minStringLength = Integer.MAX_VALUE;
    private int keyKind;
    private int charAt;
    private static final int LENGTH = 0;
    private static final int CHAR_AT = 1;
    private static final int HASH_CODE = 2;
    private static final int CHAR_AT_MAX_LINES = 50;
    private static final int CHAR_AT_MAX_CHARS = 1000;

    public int getKey(String string) {
        switch (this.keyKind) {
            case 0: {
                return string.length();
            }
            case 1: {
                return string.charAt(this.charAt);
            }
            case 2: {
                return string.hashCode();
            }
        }
        throw new Error("Bad keyKind");
    }

    public StaticStringsHash(String[] stringArray) {
        int n;
        int n2;
        int n3;
        int n4;
        this.strings = stringArray;
        this.length = stringArray.length;
        this.tempKeys = new int[this.length];
        this.bucketSizes = new int[this.length];
        this.setMinStringLength();
        int n5 = this.getKeys(0);
        int n6 = -1;
        boolean bl = false;
        if (n5 > 1) {
            n4 = this.minStringLength;
            if (this.length > 50 && this.length * n4 > 1000) {
                n4 = this.length / 1000;
            }
            this.charAt = 0;
            for (n3 = 0; n3 < n4; ++n3) {
                n2 = this.getKeys(1);
                if (n2 < n5) {
                    n5 = n2;
                    n6 = n3;
                    if (n5 == 1) break;
                }
                ++this.charAt;
            }
            this.charAt = n6;
            if (n5 > 1 && (n3 = this.getKeys(2)) < n5 - 3) {
                bl = true;
            }
            if (!bl) {
                if (n6 >= 0) {
                    this.getKeys(1);
                } else {
                    this.getKeys(0);
                }
            }
        }
        this.keys = new int[this.bucketCount];
        System.arraycopy(this.tempKeys, 0, this.keys, 0, this.bucketCount);
        do {
            n4 = 0;
            for (n3 = 0; n3 < this.bucketCount - 1; ++n3) {
                if (this.keys[n3] <= this.keys[n3 + 1]) continue;
                n2 = this.keys[n3];
                this.keys[n3] = this.keys[n3 + 1];
                this.keys[n3 + 1] = n2;
                n2 = this.bucketSizes[n3];
                this.bucketSizes[n3] = this.bucketSizes[n3 + 1];
                this.bucketSizes[n3 + 1] = n2;
                n4 = 1;
            }
        } while (n4 == 1);
        n3 = this.findUnusedKey();
        this.buckets = new int[this.bucketCount][];
        for (n2 = 0; n2 < this.bucketCount; ++n2) {
            this.buckets[n2] = new int[this.bucketSizes[n2]];
            for (n = 0; n < this.bucketSizes[n2]; ++n) {
                this.buckets[n2][n] = n3;
            }
        }
        block5: for (n2 = 0; n2 < stringArray.length; ++n2) {
            n = this.getKey(stringArray[n2]);
            for (int i = 0; i < this.bucketCount; ++i) {
                if (this.keys[i] != n) continue;
                int n7 = 0;
                while (this.buckets[i][n7] != n3) {
                    ++n7;
                }
                this.buckets[i][n7] = n2;
                continue block5;
            }
        }
    }

    public static void main(String[] stringArray) {
        StaticStringsHash staticStringsHash = new StaticStringsHash(stringArray);
        System.out.println();
        System.out.println("    public boolean contains(String key) {");
        System.out.println("        switch (key." + staticStringsHash.method + ") {");
        for (int i = 0; i < staticStringsHash.buckets.length; ++i) {
            System.out.println("            case " + staticStringsHash.keys[i] + ": ");
            for (int j = 0; j < staticStringsHash.buckets[i].length; ++j) {
                if (j > 0) {
                    System.out.print("                } else ");
                } else {
                    System.out.print("                ");
                }
                System.out.println("if (key.equals(\"" + staticStringsHash.strings[staticStringsHash.buckets[i][j]] + "\")) {");
                System.out.println("                    return true;");
            }
            System.out.println("                }");
        }
        System.out.println("        }");
        System.out.println("        return false;");
        System.out.println("    }");
    }

    private void resetKeys(int n) {
        this.keyKind = n;
        switch (n) {
            case 0: {
                this.method = "length()";
                break;
            }
            case 1: {
                this.method = "charAt(" + this.charAt + ")";
                break;
            }
            case 2: {
                this.method = "hashCode()";
            }
        }
        this.maxDepth = 1;
        this.bucketCount = 0;
        for (int i = 0; i < this.length; ++i) {
            this.tempKeys[i] = 0;
            this.bucketSizes[i] = 0;
        }
    }

    private void setMinStringLength() {
        for (int i = 0; i < this.length; ++i) {
            if (this.strings[i].length() >= this.minStringLength) continue;
            this.minStringLength = this.strings[i].length();
        }
    }

    private int findUnusedKey() {
        int n = 0;
        int n2 = this.keys.length;
        while (true) {
            boolean bl = false;
            for (int i = 0; i < n2; ++i) {
                if (this.keys[i] != n) continue;
                bl = true;
                break;
            }
            if (!bl) break;
            --n;
        }
        return n;
    }

    private int getKeys(int n) {
        this.resetKeys(n);
        for (int i = 0; i < this.strings.length; ++i) {
            this.addKey(this.getKey(this.strings[i]));
        }
        return this.maxDepth;
    }

    private void addKey(int n) {
        boolean bl = true;
        for (int i = 0; i < this.bucketCount; ++i) {
            if (this.tempKeys[i] != n) continue;
            bl = false;
            int n2 = i;
            this.bucketSizes[n2] = this.bucketSizes[n2] + 1;
            if (this.bucketSizes[i] <= this.maxDepth) break;
            this.maxDepth = this.bucketSizes[i];
            break;
        }
        if (bl) {
            this.tempKeys[this.bucketCount] = n;
            this.bucketSizes[this.bucketCount] = 1;
            ++this.bucketCount;
        }
    }
}

