/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.asm.Assembler;
import sun.tools.java.Environment;
import sun.tools.tree.BinaryBitExpression;
import sun.tools.tree.BooleanExpression;
import sun.tools.tree.CommaExpression;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.IntExpression;
import sun.tools.tree.LongExpression;

public class BitAndExpression
extends BinaryBitExpression {
    public BitAndExpression(long l, Expression expression, Expression expression2) {
        super(18, l, expression, expression2);
    }

    @Override
    Expression eval(boolean bl, boolean bl2) {
        return new BooleanExpression(this.where, bl & bl2);
    }

    @Override
    Expression eval(int n, int n2) {
        return new IntExpression(this.where, n & n2);
    }

    @Override
    Expression eval(long l, long l2) {
        return new LongExpression(this.where, l & l2);
    }

    @Override
    Expression simplify() {
        if (this.left.equals(true)) {
            return this.right;
        }
        if (this.right.equals(true)) {
            return this.left;
        }
        if (this.left.equals(false) || this.left.equals(0)) {
            return new CommaExpression(this.where, this.right, this.left).simplify();
        }
        if (this.right.equals(false) || this.right.equals(0)) {
            return new CommaExpression(this.where, this.left, this.right).simplify();
        }
        return this;
    }

    @Override
    void codeOperation(Environment environment, Context context, Assembler assembler) {
        assembler.add(this.where, 126 + this.type.getTypeCodeOffset());
    }
}

