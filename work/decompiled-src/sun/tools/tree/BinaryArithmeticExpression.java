/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.BinaryExpression;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;

public class BinaryArithmeticExpression
extends BinaryExpression {
    public BinaryArithmeticExpression(int n, long l, Expression expression, Expression expression2) {
        super(n, l, expression.type, expression, expression2);
    }

    @Override
    void selectType(Environment environment, Context context, int n) {
        this.type = (n & 0x80) != 0 ? Type.tDouble : ((n & 0x40) != 0 ? Type.tFloat : ((n & 0x20) != 0 ? Type.tLong : Type.tInt));
        this.left = this.convert(environment, context, this.type, this.left);
        this.right = this.convert(environment, context, this.type, this.right);
    }
}

