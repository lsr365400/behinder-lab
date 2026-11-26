/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.java.CompilerError;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.BooleanExpression;
import sun.tools.tree.Context;
import sun.tools.tree.DoubleExpression;
import sun.tools.tree.Expression;
import sun.tools.tree.FloatExpression;
import sun.tools.tree.IntegerExpression;
import sun.tools.tree.LongExpression;
import sun.tools.tree.StringExpression;
import sun.tools.tree.Vset;

public class UnaryExpression
extends Expression {
    Expression right;

    UnaryExpression(int n, long l, Type type, Expression expression) {
        super(n, l, type);
        this.right = expression;
    }

    @Override
    public Expression order() {
        if (this.precedence() > this.right.precedence()) {
            UnaryExpression unaryExpression = (UnaryExpression)this.right;
            this.right = unaryExpression.right;
            unaryExpression.right = this.order();
            return unaryExpression;
        }
        return this;
    }

    void selectType(Environment environment, Context context, int n) {
        throw new CompilerError("selectType: " + opNames[this.op]);
    }

    @Override
    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        vset = this.right.checkValue(environment, context, vset, hashtable);
        int n = this.right.type.getTypeMask();
        this.selectType(environment, context, n);
        if ((n & 0x2000) == 0 && this.type.isType(13)) {
            environment.error(this.where, "invalid.arg", opNames[this.op]);
        }
        return vset;
    }

    @Override
    public boolean isConstant() {
        switch (this.op) {
            case 35: 
            case 36: 
            case 37: 
            case 38: 
            case 55: 
            case 56: {
                return this.right.isConstant();
            }
        }
        return false;
    }

    Expression eval(int n) {
        return this;
    }

    Expression eval(long l) {
        return this;
    }

    Expression eval(float f) {
        return this;
    }

    Expression eval(double d) {
        return this;
    }

    Expression eval(boolean bl) {
        return this;
    }

    Expression eval(String string) {
        return this;
    }

    @Override
    Expression eval() {
        switch (this.right.op) {
            case 62: 
            case 63: 
            case 64: 
            case 65: {
                return this.eval(((IntegerExpression)this.right).value);
            }
            case 66: {
                return this.eval(((LongExpression)this.right).value);
            }
            case 67: {
                return this.eval(((FloatExpression)this.right).value);
            }
            case 68: {
                return this.eval(((DoubleExpression)this.right).value);
            }
            case 61: {
                return this.eval(((BooleanExpression)this.right).value);
            }
            case 69: {
                return this.eval(((StringExpression)this.right).value);
            }
        }
        return this;
    }

    @Override
    public Expression inline(Environment environment, Context context) {
        return this.right.inline(environment, context);
    }

    @Override
    public Expression inlineValue(Environment environment, Context context) {
        this.right = this.right.inlineValue(environment, context);
        try {
            return this.eval().simplify();
        } catch (ArithmeticException arithmeticException) {
            return this;
        }
    }

    @Override
    public Expression copyInline(Context context) {
        UnaryExpression unaryExpression = (UnaryExpression)this.clone();
        if (this.right != null) {
            unaryExpression.right = this.right.copyInline(context);
        }
        return unaryExpression;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        return 1 + this.right.costInline(n, environment, context);
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print("(" + opNames[this.op] + " ");
        this.right.print(printStream);
        printStream.print(")");
    }
}

