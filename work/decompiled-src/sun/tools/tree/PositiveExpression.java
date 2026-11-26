/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.UnaryExpression;

public class PositiveExpression
extends UnaryExpression {
    public PositiveExpression(long l, Expression expression) {
        super(35, l, expression.type, expression);
    }

    @Override
    void selectType(Environment environment, Context context, int n) {
        this.type = (n & 0x80) != 0 ? Type.tDouble : ((n & 0x40) != 0 ? Type.tFloat : ((n & 0x20) != 0 ? Type.tLong : Type.tInt));
        this.right = this.convert(environment, context, this.type, this.right);
    }

    @Override
    Expression simplify() {
        return this.right;
    }
}

