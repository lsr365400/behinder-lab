/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.asm.Assembler;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.IntExpression;
import sun.tools.tree.LongExpression;
import sun.tools.tree.UnaryExpression;

public class BitNotExpression
extends UnaryExpression {
    public BitNotExpression(long l, Expression expression) {
        super(38, l, expression.type, expression);
    }

    @Override
    void selectType(Environment environment, Context context, int n) {
        this.type = (n & 0x20) != 0 ? Type.tLong : Type.tInt;
        this.right = this.convert(environment, context, this.type, this.right);
    }

    @Override
    Expression eval(int n) {
        return new IntExpression(this.where, ~n);
    }

    @Override
    Expression eval(long l) {
        return new LongExpression(this.where, l ^ 0xFFFFFFFFFFFFFFFFL);
    }

    @Override
    Expression simplify() {
        if (this.right.op == 38) {
            return ((BitNotExpression)this.right).right;
        }
        return this;
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        this.right.codeValue(environment, context, assembler);
        if (this.type.isType(4)) {
            assembler.add(this.where, 18, new Integer(-1));
            assembler.add(this.where, 130);
        } else {
            assembler.add(this.where, 20, new Long(-1L));
            assembler.add(this.where, 131);
        }
    }
}

