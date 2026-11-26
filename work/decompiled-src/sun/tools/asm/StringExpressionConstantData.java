/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.asm;

import java.io.DataOutputStream;
import java.io.IOException;
import sun.tools.asm.ConstantPool;
import sun.tools.asm.ConstantPoolData;
import sun.tools.java.Environment;
import sun.tools.tree.StringExpression;

final class StringExpressionConstantData
extends ConstantPoolData {
    StringExpression str;

    StringExpressionConstantData(ConstantPool constantPool, StringExpression stringExpression) {
        this.str = stringExpression;
        constantPool.put(stringExpression.getValue());
    }

    @Override
    void write(Environment environment, DataOutputStream dataOutputStream, ConstantPool constantPool) throws IOException {
        dataOutputStream.writeByte(8);
        dataOutputStream.writeShort(constantPool.index(this.str.getValue()));
    }

    @Override
    int order() {
        return 0;
    }

    public String toString() {
        return "StringExpressionConstantData[" + this.str.getValue() + "]=" + this.str.getValue().hashCode();
    }
}

