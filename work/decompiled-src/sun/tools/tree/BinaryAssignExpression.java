/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.util.Hashtable;
import sun.tools.java.Environment;
import sun.tools.tree.BinaryExpression;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.UnaryExpression;
import sun.tools.tree.Vset;

public class BinaryAssignExpression
extends BinaryExpression {
    Expression implementation;

    BinaryAssignExpression(int n, long l, Expression expression, Expression expression2) {
        super(n, l, expression.type, expression, expression2);
    }

    @Override
    public Expression getImplementation() {
        if (this.implementation != null) {
            return this.implementation;
        }
        return this;
    }

    @Override
    public Expression order() {
        if (this.precedence() >= this.left.precedence()) {
            UnaryExpression unaryExpression = (UnaryExpression)this.left;
            this.left = unaryExpression.right;
            unaryExpression.right = this.order();
            return unaryExpression;
        }
        return this;
    }

    @Override
    public Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        return this.checkValue(environment, context, vset, hashtable);
    }

    @Override
    public Expression inline(Environment environment, Context context) {
        if (this.implementation != null) {
            return this.implementation.inline(environment, context);
        }
        return this.inlineValue(environment, context);
    }

    @Override
    public Expression inlineValue(Environment environment, Context context) {
        if (this.implementation != null) {
            return this.implementation.inlineValue(environment, context);
        }
        this.left = this.left.inlineLHS(environment, context);
        this.right = this.right.inlineValue(environment, context);
        return this;
    }

    @Override
    public Expression copyInline(Context context) {
        if (this.implementation != null) {
            return this.implementation.copyInline(context);
        }
        return super.copyInline(context);
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        if (this.implementation != null) {
            return this.implementation.costInline(n, environment, context);
        }
        return super.costInline(n, environment, context);
    }
}

