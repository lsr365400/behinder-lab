/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.asm;

import sun.tools.java.MemberDefinition;

public final class LocalVariable {
    MemberDefinition field;
    int slot;
    int from;
    int to;

    public LocalVariable(MemberDefinition memberDefinition, int n) {
        if (memberDefinition == null) {
            new Exception().printStackTrace();
        }
        this.field = memberDefinition;
        this.slot = n;
        this.to = -1;
    }

    LocalVariable(MemberDefinition memberDefinition, int n, int n2, int n3) {
        this.field = memberDefinition;
        this.slot = n;
        this.from = n2;
        this.to = n3;
    }

    public String toString() {
        return this.field + "/" + this.slot;
    }
}

