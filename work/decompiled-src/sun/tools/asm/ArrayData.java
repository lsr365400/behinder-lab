/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.asm;

import sun.tools.java.Type;

public final class ArrayData {
    Type type;
    int nargs;

    public ArrayData(Type type, int n) {
        this.type = type;
        this.nargs = n;
    }
}

