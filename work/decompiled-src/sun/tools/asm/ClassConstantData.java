/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.asm;

import java.io.DataOutputStream;
import java.io.IOException;
import sun.tools.asm.ConstantPool;
import sun.tools.asm.ConstantPoolData;
import sun.tools.java.ClassDeclaration;
import sun.tools.java.Environment;
import sun.tools.java.Type;

final class ClassConstantData
extends ConstantPoolData {
    String name;

    ClassConstantData(ConstantPool constantPool, ClassDeclaration classDeclaration) {
        String string = classDeclaration.getType().getTypeSignature();
        this.name = string.substring(1, string.length() - 1);
        constantPool.put(this.name);
    }

    ClassConstantData(ConstantPool constantPool, Type type) {
        this.name = type.getTypeSignature();
        constantPool.put(this.name);
    }

    @Override
    void write(Environment environment, DataOutputStream dataOutputStream, ConstantPool constantPool) throws IOException {
        dataOutputStream.writeByte(7);
        dataOutputStream.writeShort(constantPool.index(this.name));
    }

    @Override
    int order() {
        return 1;
    }

    public String toString() {
        return "ClassConstantData[" + this.name + "]";
    }
}

