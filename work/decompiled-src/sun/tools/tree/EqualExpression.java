/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.asm.Assembler;
import sun.tools.asm.Label;
import sun.tools.java.CompilerError;
import sun.tools.java.Environment;
import sun.tools.tree.BinaryEqualityExpression;
import sun.tools.tree.BooleanExpression;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;

public class EqualExpression
extends BinaryEqualityExpression {
    public EqualExpression(long l, Expression expression, Expression expression2) {
        super(20, l, expression, expression2);
    }

    @Override
    Expression eval(int n, int n2) {
        return new BooleanExpression(this.where, n == n2);
    }

    @Override
    Expression eval(long l, long l2) {
        return new BooleanExpression(this.where, l == l2);
    }

    @Override
    Expression eval(float f, float f2) {
        return new BooleanExpression(this.where, f == f2);
    }

    @Override
    Expression eval(double d, double d2) {
        return new BooleanExpression(this.where, d == d2);
    }

    @Override
    Expression eval(boolean bl, boolean bl2) {
        return new BooleanExpression(this.where, bl == bl2);
    }

    @Override
    Expression simplify() {
        if (this.left.isConstant() && !this.right.isConstant()) {
            return new EqualExpression(this.where, this.right, this.left);
        }
        return this;
    }

    @Override
    void codeBranch(Environment environment, Context context, Assembler assembler, Label label, boolean bl) {
        this.left.codeValue(environment, context, assembler);
        switch (this.left.type.getTypeCode()) {
            case 0: 
            case 4: {
                if (this.right.equals(0)) break;
                this.right.codeValue(environment, context, assembler);
                assembler.add(this.where, bl ? 159 : 160, label, bl);
                return;
            }
            case 5: {
                this.right.codeValue(environment, context, assembler);
                assembler.add(this.where, 148);
                break;
            }
            case 6: {
                this.right.codeValue(environment, context, assembler);
                assembler.add(this.where, 149);
                break;
            }
            case 7: {
                this.right.codeValue(environment, context, assembler);
                assembler.add(this.where, 151);
                break;
            }
            case 8: 
            case 9: 
            case 10: {
                if (this.right.equals(0)) {
                    assembler.add(this.where, bl ? 198 : 199, label, bl);
                } else {
                    this.right.codeValue(environment, context, assembler);
                    assembler.add(this.where, bl ? 165 : 166, label, bl);
                }
                return;
            }
            default: {
                throw new CompilerError("Unexpected Type");
            }
        }
        assembler.add(this.where, bl ? 153 : 154, label, bl);
    }
}

