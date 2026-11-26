/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.asm;

import java.io.DataOutputStream;
import java.io.IOException;
import sun.tools.asm.ConstantPool;
import sun.tools.asm.ConstantPoolData;
import sun.tools.java.Environment;

final class StringConstantData
extends ConstantPoolData {
    String str;

    StringConstantData(ConstantPool constantPool, String string) {
        this.str = string;
    }

    @Override
    void write(Environment environment, DataOutputStream dataOutputStream, ConstantPool constantPool) throws IOException {
        dataOutputStream.writeByte(1);
        dataOutputStream.writeUTF(this.str);
    }

    @Override
    int order() {
        return 4;
    }

    public String toString() {
        return "StringConstantData[" + this.str + "]=" + this.str.hashCode();
    }
}

