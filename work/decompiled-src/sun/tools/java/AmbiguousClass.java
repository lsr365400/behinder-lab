/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.java;

import sun.tools.java.ClassNotFound;
import sun.tools.java.Identifier;

public class AmbiguousClass
extends ClassNotFound {
    public Identifier name1;
    public Identifier name2;

    public AmbiguousClass(Identifier identifier, Identifier identifier2) {
        super(identifier.getName());
        this.name1 = identifier;
        this.name2 = identifier2;
    }
}

