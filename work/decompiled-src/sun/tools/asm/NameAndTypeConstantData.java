/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.asm;

import java.io.DataOutputStream;
import java.io.IOException;
import sun.tools.asm.ConstantPool;
import sun.tools.asm.ConstantPoolData;
import sun.tools.asm.NameAndTypeData;
import sun.tools.java.Environment;

final class NameAndTypeConstantData
extends ConstantPoolData {
    String name;
    String type;

    NameAndTypeConstantData(ConstantPool constantPool, NameAndTypeData nameAndTypeData) {
        this.name = nameAndTypeData.field.getName().toString();
        this.type = nameAndTypeData.field.getType().getTypeSignature();
        constantPool.put(this.name);
        constantPool.put(this.type);
    }

    @Override
    void write(Environment environment, DataOutputStream dataOutputStream, ConstantPool constantPool) throws IOException {
        dataOutputStream.writeByte(12);
        dataOutputStream.writeShort(constantPool.index(this.name));
        dataOutputStream.writeShort(constantPool.index(this.type));
    }

    @Override
    int order() {
        return 3;
    }
}

