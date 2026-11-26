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

public class LongExpression
extends ConstantExpression {
    long value;

    public LongExpression(long l, long l2) {
        super(66, l, Type.tLong);
        this.value = l2;
    }

    @Override
    public Object getValue() {
        return new Long(this.value);
    }

    @Override
    public boolean equals(int n) {
        return this.value == (long)n;
    }

    @Override
    public boolean equalsDefault() {
        return this.value == 0L;
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        assembler.add(this.where, 20, new Long(this.value));
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print(this.value + "L");
    }
}

