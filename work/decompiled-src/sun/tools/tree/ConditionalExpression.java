/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.asm.Label;
import sun.tools.java.ClassNotFound;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.BinaryExpression;
import sun.tools.tree.ConditionVars;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.NotExpression;
import sun.tools.tree.UnaryExpression;
import sun.tools.tree.Vset;

public class ConditionalExpression
extends BinaryExpression {
    Expression cond;

    public ConditionalExpression(long l, Expression expression, Expression expression2, Expression expression3) {
        super(13, l, Type.tError, expression2, expression3);
        this.cond = expression;
    }

    @Override
    public Expression order() {
        if (this.precedence() > this.cond.precedence()) {
            UnaryExpression unaryExpression = (UnaryExpression)this.cond;
            this.cond = unaryExpression.right;
            unaryExpression.right = this.order();
            return unaryExpression;
        }
        return this;
    }

    @Override
    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        ConditionVars conditionVars = this.cond.checkCondition(environment, context, vset, hashtable);
        vset = this.left.checkValue(environment, context, conditionVars.vsTrue, hashtable).join(this.right.checkValue(environment, context, conditionVars.vsFalse, hashtable));
        this.cond = this.convert(environment, context, Type.tBoolean, this.cond);
        int n = this.left.type.getTypeMask() | this.right.type.getTypeMask();
        if ((n & 0x2000) != 0) {
            this.type = Type.tError;
            return vset;
        }
        if (this.left.type.equals(this.right.type)) {
            this.type = this.left.type;
        } else if ((n & 0x80) != 0) {
            this.type = Type.tDouble;
        } else if ((n & 0x40) != 0) {
            this.type = Type.tFloat;
        } else if ((n & 0x20) != 0) {
            this.type = Type.tLong;
        } else if ((n & 0x700) != 0) {
            try {
                this.type = environment.implicitCast(this.right.type, this.left.type) ? this.left.type : this.right.type;
            } catch (ClassNotFound classNotFound) {
                this.type = Type.tError;
            }
        } else {
            this.type = (n & 4) != 0 && this.left.fitsType(environment, context, Type.tChar) && this.right.fitsType(environment, context, Type.tChar) ? Type.tChar : ((n & 8) != 0 && this.left.fitsType(environment, context, Type.tShort) && this.right.fitsType(environment, context, Type.tShort) ? Type.tShort : ((n & 2) != 0 && this.left.fitsType(environment, context, Type.tByte) && this.right.fitsType(environment, context, Type.tByte) ? Type.tByte : Type.tInt));
        }
        this.left = this.convert(environment, context, this.type, this.left);
        this.right = this.convert(environment, context, this.type, this.right);
        return vset;
    }

    @Override
    public Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        vset = this.cond.checkValue(environment, context, vset, hashtable);
        this.cond = this.convert(environment, context, Type.tBoolean, this.cond);
        return this.left.check(environment, context, vset.copy(), hashtable).join(this.right.check(environment, context, vset, hashtable));
    }

    @Override
    public boolean isConstant() {
        return this.cond.isConstant() && this.left.isConstant() && this.right.isConstant();
    }

    @Override
    Expression simplify() {
        if (this.cond.equals(true)) {
            return this.left;
        }
        if (this.cond.equals(false)) {
            return this.right;
        }
        return this;
    }

    @Override
    public Expression inline(Environment environment, Context context) {
        this.left = this.left.inline(environment, context);
        this.right = this.right.inline(environment, context);
        if (this.left == null && this.right == null) {
            return this.cond.inline(environment, context);
        }
        if (this.left == null) {
            this.left = this.right;
            this.right = null;
            this.cond = new NotExpression(this.where, this.cond);
        }
        this.cond = this.cond.inlineValue(environment, context);
        return this.simplify();
    }

    @Override
    public Expression inlineValue(Environment environment, Context context) {
        this.cond = this.cond.inlineValue(environment, context);
        this.left = this.left.inlineValue(environment, context);
        this.right = this.right.inlineValue(environment, context);
        return this.simplify();
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        return 1 + this.cond.costInline(n, environment, context) + this.left.costInline(n, environment, context) + (this.right == null ? 0 : this.right.costInline(n, environment, context));
    }

    @Override
    public Expression copyInline(Context context) {
        ConditionalExpression conditionalExpression = (ConditionalExpression)this.clone();
        conditionalExpression.cond = this.cond.copyInline(context);
        conditionalExpression.left = this.left.copyInline(context);
        conditionalExpression.right = this.right == null ? null : this.right.copyInline(context);
        return conditionalExpression;
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        Label label = new Label();
        Label label2 = new Label();
        this.cond.codeBranch(environment, context, assembler, label, false);
        this.left.codeValue(environment, context, assembler);
        assembler.add(this.where, 167, label2);
        assembler.add(label);
        this.right.codeValue(environment, context, assembler);
        assembler.add(label2);
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        Label label = new Label();
        this.cond.codeBranch(environment, context, assembler, label, false);
        this.left.code(environment, context, assembler);
        if (this.right != null) {
            Label label2 = new Label();
            assembler.add(this.where, 167, label2);
            assembler.add(label);
            this.right.code(environment, context, assembler);
            assembler.add(label2);
        } else {
            assembler.add(label);
        }
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print("(" + opNames[this.op] + " ");
        this.cond.print(printStream);
        printStream.print(" ");
        this.left.print(printStream);
        printStream.print(" ");
        if (this.right != null) {
            this.right.print(printStream);
        } else {
            printStream.print("<null>");
        }
        printStream.print(")");
    }
}

