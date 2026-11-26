/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.java;

import sun.tools.java.Identifier;
import sun.tools.java.Type;

public final class ClassType
extends Type {
    Identifier className;

    ClassType(String string, Identifier identifier) {
        super(10, string);
        this.className = identifier;
    }

    @Override
    public Identifier getClassName() {
        return this.className;
    }

    @Override
    public String typeString(String string, boolean bl, boolean bl2) {
        String string2 = (bl ? this.getClassName().getFlatName() : Identifier.lookup(this.getClassName().getQualifier(), this.getClassName().getFlatName())).toString();
        return string.length() > 0 ? string2 + " " + string : string2;
    }
}

