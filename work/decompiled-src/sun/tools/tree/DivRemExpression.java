/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.java.Environment;
import sun.tools.tree.BinaryArithmeticExpression;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;

public abstract class DivRemExpression
extends BinaryArithmeticExpression {
    public DivRemExpression(int n, long l, Expression expression, Expression expression2) {
        super(n, l, expression, expression2);
    }

    @Override
    public Expression inline(Environment environment, Context context) {
        if (this.type.inMask(62)) {
            this.right = this.right.inlineValue(environment, context);
            if (this.right.isConstant() && !this.right.equals(0)) {
                this.left = this.left.inline(environment, context);
                return this.left;
            }
            this.left = this.left.inlineValue(environment, context);
            try {
                return this.eval().simplify();
            } catch (ArithmeticException arithmeticException) {
                environment.error(this.where, "arithmetic.exception");
                return this;
            }
        }
        return super.inline(environment, context);
    }
}

