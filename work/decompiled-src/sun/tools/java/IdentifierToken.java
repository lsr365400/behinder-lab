/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.java;

import sun.tools.java.Identifier;

public class IdentifierToken {
    long where;
    int modifiers;
    Identifier id;

    public IdentifierToken(long l, Identifier identifier) {
        this.where = l;
        this.id = identifier;
    }

    public IdentifierToken(Identifier identifier) {
        this.where = 0L;
        this.id = identifier;
    }

    public IdentifierToken(long l, Identifier identifier, int n) {
        this.where = l;
        this.id = identifier;
        this.modifiers = n;
    }

    public long getWhere() {
        return this.where;
    }

    public Identifier getName() {
        return this.id;
    }

    public int getModifiers() {
        return this.modifiers;
    }

    public String toString() {
        return this.id.toString();
    }

    public static long getWhere(IdentifierToken identifierToken, long l) {
        return identifierToken != null && identifierToken.where != 0L ? identifierToken.where : l;
    }
}

