/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.java;

import sun.tools.java.Type;

public final class MethodType
extends Type {
    Type returnType;
    Type[] argTypes;

    MethodType(String string, Type type, Type[] typeArray) {
        super(12, string);
        this.returnType = type;
        this.argTypes = typeArray;
    }

    @Override
    public Type getReturnType() {
        return this.returnType;
    }

    @Override
    public Type[] getArgumentTypes() {
        return this.argTypes;
    }

    @Override
    public boolean equalArguments(Type type) {
        if (type.typeCode != 12) {
            return false;
        }
        MethodType methodType = (MethodType)type;
        if (this.argTypes.length != methodType.argTypes.length) {
            return false;
        }
        for (int i = this.argTypes.length - 1; i >= 0; --i) {
            if (this.argTypes[i] == methodType.argTypes[i]) continue;
            return false;
        }
        return true;
    }

    @Override
    public int stackSize() {
        int n = 0;
        for (int i = 0; i < this.argTypes.length; ++i) {
            n += this.argTypes[i].stackSize();
        }
        return n;
    }

    @Override
    public String typeString(String string, boolean bl, boolean bl2) {
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append(string);
        stringBuffer.append('(');
        for (int i = 0; i < this.argTypes.length; ++i) {
            if (i > 0) {
                stringBuffer.append(", ");
            }
            stringBuffer.append(this.argTypes[i].typeString("", bl, bl2));
        }
        stringBuffer.append(')');
        return bl2 ? this.getReturnType().typeString(stringBuffer.toString(), bl, bl2) : stringBuffer.toString();
    }
}

