/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.util.Hashtable;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.BinaryExpression;
import sun.tools.tree.ConditionVars;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.Vset;

public abstract class BinaryLogicalExpression
extends BinaryExpression {
    public BinaryLogicalExpression(int n, long l, Expression expression, Expression expression2) {
        super(n, l, Type.tBoolean, expression, expression2);
    }

    @Override
    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        ConditionVars conditionVars = new ConditionVars();
        this.checkCondition(environment, context, vset, hashtable, conditionVars);
        return conditionVars.vsTrue.join(conditionVars.vsFalse);
    }

    @Override
    public abstract void checkCondition(Environment var1, Context var2, Vset var3, Hashtable var4, ConditionVars var5);

    @Override
    public Expression inline(Environment environment, Context context) {
        this.left = this.left.inlineValue(environment, context);
        this.right = this.right.inlineValue(environment, context);
        return this;
    }
}

