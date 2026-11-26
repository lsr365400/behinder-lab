/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.asm.Assembler;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.Context;
import sun.tools.tree.DoubleExpression;
import sun.tools.tree.Expression;
import sun.tools.tree.FloatExpression;
import sun.tools.tree.IntExpression;
import sun.tools.tree.LongExpression;
import sun.tools.tree.UnaryExpression;

public class NegativeExpression
extends UnaryExpression {
    public NegativeExpression(long l, Expression expression) {
        super(36, l, expression.type, expression);
    }

    @Override
    void selectType(Environment environment, Context context, int n) {
        this.type = (n & 0x80) != 0 ? Type.tDouble : ((n & 0x40) != 0 ? Type.tFloat : ((n & 0x20) != 0 ? Type.tLong : Type.tInt));
        this.right = this.convert(environment, context, this.type, this.right);
    }

    @Override
    Expression eval(int n) {
        return new IntExpression(this.where, -n);
    }

    @Override
    Expression eval(long l) {
        return new LongExpression(this.where, -l);
    }

    @Override
    Expression eval(float f) {
        return new FloatExpression(this.where, -f);
    }

    @Override
    Expression eval(double d) {
        return new DoubleExpression(this.where, -d);
    }

    @Override
    Expression simplify() {
        if (this.right.op == 36) {
            return ((NegativeExpression)this.right).right;
        }
        return this;
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        this.right.codeValue(environment, context, assembler);
        assembler.add(this.where, 116 + this.type.getTypeCodeOffset());
    }
}

