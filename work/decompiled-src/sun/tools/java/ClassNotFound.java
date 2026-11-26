/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.java;

import sun.tools.java.Identifier;

public class ClassNotFound
extends Exception {
    public Identifier name;

    public ClassNotFound(Identifier identifier) {
        super(identifier.toString());
        this.name = identifier;
    }
}

