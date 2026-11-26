/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.java;

import sun.tools.java.Type;

public final class ArrayType
extends Type {
    Type elemType;

    ArrayType(String string, Type type) {
        super(9, string);
        this.elemType = type;
    }

    @Override
    public Type getElementType() {
        return this.elemType;
    }

    @Override
    public int getArrayDimension() {
        return this.elemType.getArrayDimension() + 1;
    }

    @Override
    public String typeString(String string, boolean bl, boolean bl2) {
        return this.getElementType().typeString(string, bl, bl2) + "[]";
    }
}

