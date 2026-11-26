/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.asm.Label;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.BinaryLogicalExpression;
import sun.tools.tree.BooleanExpression;
import sun.tools.tree.CommaExpression;
import sun.tools.tree.ConditionVars;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.Vset;

public class OrExpression
extends BinaryLogicalExpression {
    public OrExpression(long l, Expression expression, Expression expression2) {
        super(14, l, expression, expression2);
    }

    @Override
    public void checkCondition(Environment environment, Context context, Vset vset, Hashtable hashtable, ConditionVars conditionVars) {
        this.left.checkCondition(environment, context, vset, hashtable, conditionVars);
        this.left = this.convert(environment, context, Type.tBoolean, this.left);
        Vset vset2 = conditionVars.vsTrue.copy();
        Vset vset3 = conditionVars.vsFalse.copy();
        this.right.checkCondition(environment, context, vset3, hashtable, conditionVars);
        this.right = this.convert(environment, context, Type.tBoolean, this.right);
        conditionVars.vsTrue = conditionVars.vsTrue.join(vset2);
    }

    @Override
    Expression eval(boolean bl, boolean bl2) {
        return new BooleanExpression(this.where, bl || bl2);
    }

    @Override
    Expression simplify() {
        if (this.right.equals(false)) {
            return this.left;
        }
        if (this.left.equals(true)) {
            return this.left;
        }
        if (this.left.equals(false)) {
            return this.right;
        }
        if (this.right.equals(true)) {
            return new CommaExpression(this.where, this.left, this.right).simplify();
        }
        return this;
    }

    @Override
    void codeBranch(Environment environment, Context context, Assembler assembler, Label label, boolean bl) {
        if (bl) {
            this.left.codeBranch(environment, context, assembler, label, true);
            this.right.codeBranch(environment, context, assembler, label, true);
        } else {
            Label label2 = new Label();
            this.left.codeBranch(environment, context, assembler, label2, true);
            this.right.codeBranch(environment, context, assembler, label, false);
            assembler.add(label2);
        }
    }
}

