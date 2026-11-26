/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.asm.Assembler;
import sun.tools.asm.Label;
import sun.tools.java.CompilerError;
import sun.tools.java.Environment;
import sun.tools.tree.BinaryCompareExpression;
import sun.tools.tree.BooleanExpression;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.GreaterOrEqualExpression;

public class LessOrEqualExpression
extends BinaryCompareExpression {
    public LessOrEqualExpression(long l, Expression expression, Expression expression2) {
        super(23, l, expression, expression2);
    }

    @Override
    Expression eval(int n, int n2) {
        return new BooleanExpression(this.where, n <= n2);
    }

    @Override
    Expression eval(long l, long l2) {
        return new BooleanExpression(this.where, l <= l2);
    }

    @Override
    Expression eval(float f, float f2) {
        return new BooleanExpression(this.where, f <= f2);
    }

    @Override
    Expression eval(double d, double d2) {
        return new BooleanExpression(this.where, d <= d2);
    }

    @Override
    Expression simplify() {
        if (this.left.isConstant() && !this.right.isConstant()) {
            return new GreaterOrEqualExpression(this.where, this.right, this.left);
        }
        return this;
    }

    @Override
    void codeBranch(Environment environment, Context context, Assembler assembler, Label label, boolean bl) {
        this.left.codeValue(environment, context, assembler);
        switch (this.left.type.getTypeCode()) {
            case 4: {
                if (this.right.equals(0)) break;
                this.right.codeValue(environment, context, assembler);
                assembler.add(this.where, bl ? 164 : 163, label, bl);
                return;
            }
            case 5: {
                this.right.codeValue(environment, context, assembler);
                assembler.add(this.where, 148);
                break;
            }
            case 6: {
                this.right.codeValue(environment, context, assembler);
                assembler.add(this.where, 150);
                break;
            }
            case 7: {
                this.right.codeValue(environment, context, assembler);
                assembler.add(this.where, 152);
                break;
            }
            default: {
                throw new CompilerError("Unexpected Type");
            }
        }
        assembler.add(this.where, bl ? 158 : 157, label, bl);
    }
}

