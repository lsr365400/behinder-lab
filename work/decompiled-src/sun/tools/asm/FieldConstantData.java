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
import sun.tools.java.MemberDefinition;

final class FieldConstantData
extends ConstantPoolData {
    MemberDefinition field;
    NameAndTypeData nt;

    FieldConstantData(ConstantPool constantPool, MemberDefinition memberDefinition) {
        this.field = memberDefinition;
        this.nt = new NameAndTypeData(memberDefinition);
        constantPool.put(memberDefinition.getClassDeclaration());
        constantPool.put(this.nt);
    }

    @Override
    void write(Environment environment, DataOutputStream dataOutputStream, ConstantPool constantPool) throws IOException {
        if (this.field.isMethod()) {
            if (this.field.getClassDefinition().isInterface()) {
                dataOutputStream.writeByte(11);
            } else {
                dataOutputStream.writeByte(10);
            }
        } else {
            dataOutputStream.writeByte(9);
        }
        dataOutputStream.writeShort(constantPool.index(this.field.getClassDeclaration()));
        dataOutputStream.writeShort(constantPool.index(this.nt));
    }

    @Override
    int order() {
        return 2;
    }
}

