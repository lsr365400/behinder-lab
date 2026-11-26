/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import sun.tools.asm.Assembler;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.ConstantExpression;
import sun.tools.tree.Context;

public class NullExpression
extends ConstantExpression {
    public NullExpression(long l) {
        super(84, l, Type.tNull);
    }

    @Override
    public boolean equals(int n) {
        return n == 0;
    }

    @Override
    public boolean isNull() {
        return true;
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        assembler.add(this.where, 1);
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print("null");
    }
}

