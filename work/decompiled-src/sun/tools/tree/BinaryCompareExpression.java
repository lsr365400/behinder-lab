/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.BinaryExpression;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;

public class BinaryCompareExpression
extends BinaryExpression {
    public BinaryCompareExpression(int n, long l, Expression expression, Expression expression2) {
        super(n, l, Type.tBoolean, expression, expression2);
    }

    @Override
    void selectType(Environment environment, Context context, int n) {
        Type type = Type.tInt;
        if ((n & 0x80) != 0) {
            type = Type.tDouble;
        } else if ((n & 0x40) != 0) {
            type = Type.tFloat;
        } else if ((n & 0x20) != 0) {
            type = Type.tLong;
        }
        this.left = this.convert(environment, context, type, this.left);
        this.right = this.convert(environment, context, type, this.right);
    }
}

