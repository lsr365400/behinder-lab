/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.asm.Label;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.BinaryExpression;
import sun.tools.tree.BooleanExpression;
import sun.tools.tree.ConditionVars;
import sun.tools.tree.Context;
import sun.tools.tree.EqualExpression;
import sun.tools.tree.Expression;
import sun.tools.tree.GreaterExpression;
import sun.tools.tree.GreaterOrEqualExpression;
import sun.tools.tree.LessExpression;
import sun.tools.tree.LessOrEqualExpression;
import sun.tools.tree.NotEqualExpression;
import sun.tools.tree.UnaryExpression;
import sun.tools.tree.Vset;

public class NotExpression
extends UnaryExpression {
    public NotExpression(long l, Expression expression) {
        super(37, l, Type.tBoolean, expression);
    }

    @Override
    void selectType(Environment environment, Context context, int n) {
        this.right = this.convert(environment, context, Type.tBoolean, this.right);
    }

    @Override
    public void checkCondition(Environment environment, Context context, Vset vset, Hashtable hashtable, ConditionVars conditionVars) {
        this.right.checkCondition(environment, context, vset, hashtable, conditionVars);
        this.right = this.convert(environment, context, Type.tBoolean, this.right);
        Vset vset2 = conditionVars.vsFalse;
        conditionVars.vsFalse = conditionVars.vsTrue;
        conditionVars.vsTrue = vset2;
    }

    @Override
    Expression eval(boolean bl) {
        return new BooleanExpression(this.where, !bl);
    }

    @Override
    Expression simplify() {
        switch (this.right.op) {
            case 37: {
                return ((NotExpression)this.right).right;
            }
            case 19: 
            case 20: 
            case 21: 
            case 22: 
            case 23: 
            case 24: {
                break;
            }
            default: {
                return this;
            }
        }
        BinaryExpression binaryExpression = (BinaryExpression)this.right;
        if (binaryExpression.left.type.inMask(192)) {
            return this;
        }
        switch (this.right.op) {
            case 20: {
                return new NotEqualExpression(this.where, binaryExpression.left, binaryExpression.right);
            }
            case 19: {
                return new EqualExpression(this.where, binaryExpression.left, binaryExpression.right);
            }
            case 24: {
                return new GreaterOrEqualExpression(this.where, binaryExpression.left, binaryExpression.right);
            }
            case 23: {
                return new GreaterExpression(this.where, binaryExpression.left, binaryExpression.right);
            }
            case 22: {
                return new LessOrEqualExpression(this.where, binaryExpression.left, binaryExpression.right);
            }
            case 21: {
                return new LessExpression(this.where, binaryExpression.left, binaryExpression.right);
            }
        }
        return this;
    }

    @Override
    void codeBranch(Environment environment, Context context, Assembler assembler, Label label, boolean bl) {
        this.right.codeBranch(environment, context, assembler, label, !bl);
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        this.right.codeValue(environment, context, assembler);
        assembler.add(this.where, 18, new Integer(1));
        assembler.add(this.where, 130);
    }
}

