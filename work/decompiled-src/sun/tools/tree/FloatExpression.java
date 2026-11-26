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

public class FloatExpression
extends ConstantExpression {
    float value;

    public FloatExpression(long l, float f) {
        super(67, l, Type.tFloat);
        this.value = f;
    }

    @Override
    public Object getValue() {
        return new Float(this.value);
    }

    @Override
    public boolean equals(int n) {
        return this.value == (float)n;
    }

    @Override
    public boolean equalsDefault() {
        return Float.floatToIntBits(this.value) == 0;
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        assembler.add(this.where, 18, new Float(this.value));
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print(this.value + "F");
    }
}

