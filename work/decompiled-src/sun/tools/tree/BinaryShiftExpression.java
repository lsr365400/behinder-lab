/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.BinaryExpression;
import sun.tools.tree.Context;
import sun.tools.tree.ConvertExpression;
import sun.tools.tree.Expression;
import sun.tools.tree.IntExpression;
import sun.tools.tree.LongExpression;

public class BinaryShiftExpression
extends BinaryExpression {
    public BinaryShiftExpression(int n, long l, Expression expression, Expression expression2) {
        super(n, l, expression.type, expression, expression2);
    }

    @Override
    Expression eval() {
        if (this.left.op == 66 && this.right.op == 65) {
            return this.eval(((LongExpression)this.left).value, (long)((IntExpression)this.right).value);
        }
        return super.eval();
    }

    @Override
    void selectType(Environment environment, Context context, int n) {
        if (this.left.type == Type.tLong) {
            this.type = Type.tLong;
        } else if (this.left.type.inMask(62)) {
            this.type = Type.tInt;
            this.left = this.convert(environment, context, this.type, this.left);
        } else {
            this.type = Type.tError;
        }
        this.right = this.right.type.inMask(62) ? new ConvertExpression(this.where, Type.tInt, this.right) : this.convert(environment, context, Type.tInt, this.right);
    }
}

