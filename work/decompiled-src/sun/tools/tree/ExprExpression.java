/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.util.Hashtable;
import sun.tools.java.Environment;
import sun.tools.tree.ConditionVars;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.FieldUpdater;
import sun.tools.tree.UnaryExpression;
import sun.tools.tree.Vset;

public class ExprExpression
extends UnaryExpression {
    public ExprExpression(long l, Expression expression) {
        super(56, l, expression.type, expression);
    }

    @Override
    public void checkCondition(Environment environment, Context context, Vset vset, Hashtable hashtable, ConditionVars conditionVars) {
        this.right.checkCondition(environment, context, vset, hashtable, conditionVars);
        this.type = this.right.type;
    }

    @Override
    public Vset checkAssignOp(Environment environment, Context context, Vset vset, Hashtable hashtable, Expression expression) {
        vset = this.right.checkAssignOp(environment, context, vset, hashtable, expression);
        this.type = this.right.type;
        return vset;
    }

    @Override
    public FieldUpdater getUpdater(Environment environment, Context context) {
        return this.right.getUpdater(environment, context);
    }

    @Override
    public boolean isNull() {
        return this.right.isNull();
    }

    @Override
    public boolean isNonNull() {
        return this.right.isNonNull();
    }

    @Override
    public Object getValue() {
        return this.right.getValue();
    }

    @Override
    protected StringBuffer inlineValueSB(Environment environment, Context context, StringBuffer stringBuffer) {
        return this.right.inlineValueSB(environment, context, stringBuffer);
    }

    @Override
    void selectType(Environment environment, Context context, int n) {
        this.type = this.right.type;
    }

    @Override
    Expression simplify() {
        return this.right;
    }
}

