/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.asm.Assembler;
import sun.tools.java.Environment;
import sun.tools.tree.BinaryArithmeticExpression;
import sun.tools.tree.Context;
import sun.tools.tree.DoubleExpression;
import sun.tools.tree.Expression;
import sun.tools.tree.FloatExpression;
import sun.tools.tree.IntExpression;
import sun.tools.tree.LongExpression;
import sun.tools.tree.NegativeExpression;

public class SubtractExpression
extends BinaryArithmeticExpression {
    public SubtractExpression(long l, Expression expression, Expression expression2) {
        super(30, l, expression, expression2);
    }

    @Override
    Expression eval(int n, int n2) {
        return new IntExpression(this.where, n - n2);
    }

    @Override
    Expression eval(long l, long l2) {
        return new LongExpression(this.where, l - l2);
    }

    @Override
    Expression eval(float f, float f2) {
        return new FloatExpression(this.where, f - f2);
    }

    @Override
    Expression eval(double d, double d2) {
        return new DoubleExpression(this.where, d - d2);
    }

    @Override
    Expression simplify() {
        if (this.type.inMask(62)) {
            if (this.left.equals(0)) {
                return new NegativeExpression(this.where, this.right);
            }
            if (this.right.equals(0)) {
                return this.left;
            }
        }
        return this;
    }

    @Override
    void codeOperation(Environment environment, Context context, Assembler assembler) {
        assembler.add(this.where, 100 + this.type.getTypeCodeOffset());
    }
}

