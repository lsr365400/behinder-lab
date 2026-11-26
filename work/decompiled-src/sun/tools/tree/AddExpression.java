/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import sun.tools.asm.Assembler;
import sun.tools.java.AmbiguousMember;
import sun.tools.java.ClassDeclaration;
import sun.tools.java.ClassDefinition;
import sun.tools.java.ClassNotFound;
import sun.tools.java.CompilerError;
import sun.tools.java.Environment;
import sun.tools.java.MemberDefinition;
import sun.tools.java.Type;
import sun.tools.tree.BinaryArithmeticExpression;
import sun.tools.tree.Context;
import sun.tools.tree.DoubleExpression;
import sun.tools.tree.Expression;
import sun.tools.tree.FloatExpression;
import sun.tools.tree.IntExpression;
import sun.tools.tree.LongExpression;
import sun.tools.tree.StringExpression;

public class AddExpression
extends BinaryArithmeticExpression {
    public AddExpression(long l, Expression expression, Expression expression2) {
        super(29, l, expression, expression2);
    }

    @Override
    void selectType(Environment environment, Context context, int n) {
        if (this.left.type == Type.tString && !this.right.type.isType(11)) {
            this.type = Type.tString;
            return;
        }
        if (this.right.type == Type.tString && !this.left.type.isType(11)) {
            this.type = Type.tString;
            return;
        }
        super.selectType(environment, context, n);
    }

    @Override
    public boolean isNonNull() {
        return true;
    }

    @Override
    Expression eval(int n, int n2) {
        return new IntExpression(this.where, n + n2);
    }

    @Override
    Expression eval(long l, long l2) {
        return new LongExpression(this.where, l + l2);
    }

    @Override
    Expression eval(float f, float f2) {
        return new FloatExpression(this.where, f + f2);
    }

    @Override
    Expression eval(double d, double d2) {
        return new DoubleExpression(this.where, d + d2);
    }

    @Override
    Expression eval(String string, String string2) {
        return new StringExpression(this.where, string + string2);
    }

    @Override
    public Expression inlineValue(Environment environment, Context context) {
        StringBuffer stringBuffer;
        if (this.type == Type.tString && this.isConstant() && (stringBuffer = this.inlineValueSB(environment, context, new StringBuffer())) != null) {
            return new StringExpression(this.where, stringBuffer.toString());
        }
        return super.inlineValue(environment, context);
    }

    @Override
    protected StringBuffer inlineValueSB(Environment environment, Context context, StringBuffer stringBuffer) {
        if (this.type != Type.tString) {
            return super.inlineValueSB(environment, context, stringBuffer);
        }
        if ((stringBuffer = this.left.inlineValueSB(environment, context, stringBuffer)) != null) {
            stringBuffer = this.right.inlineValueSB(environment, context, stringBuffer);
        }
        return stringBuffer;
    }

    @Override
    Expression simplify() {
        if (!this.type.isType(10)) {
            if (this.type.inMask(62)) {
                if (this.left.equals(0)) {
                    return this.right;
                }
                if (this.right.equals(0)) {
                    return this.left;
                }
            }
        } else if (this.right.type.isType(8)) {
            this.right = new StringExpression(this.right.where, "null");
        } else if (this.left.type.isType(8)) {
            this.left = new StringExpression(this.left.where, "null");
        }
        return this;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        return (this.type.isType(10) ? 12 : 1) + this.left.costInline(n, environment, context) + this.right.costInline(n, environment, context);
    }

    @Override
    void codeOperation(Environment environment, Context context, Assembler assembler) {
        assembler.add(this.where, 96 + this.type.getTypeCodeOffset());
    }

    @Override
    void codeAppend(Environment environment, Context context, Assembler assembler, ClassDeclaration classDeclaration, boolean bl) throws ClassNotFound, AmbiguousMember {
        if (this.type.isType(10)) {
            this.left.codeAppend(environment, context, assembler, classDeclaration, bl);
            this.right.codeAppend(environment, context, assembler, classDeclaration, false);
        } else {
            super.codeAppend(environment, context, assembler, classDeclaration, bl);
        }
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        if (this.type.isType(10)) {
            try {
                if (this.left.equals("")) {
                    this.right.codeValue(environment, context, assembler);
                    this.right.ensureString(environment, context, assembler);
                    return;
                }
                if (this.right.equals("")) {
                    this.left.codeValue(environment, context, assembler);
                    this.left.ensureString(environment, context, assembler);
                    return;
                }
                ClassDeclaration classDeclaration = environment.getClassDeclaration(idJavaLangStringBuffer);
                ClassDefinition classDefinition = context.field.getClassDefinition();
                this.codeAppend(environment, context, assembler, classDeclaration, true);
                MemberDefinition memberDefinition = classDeclaration.getClassDefinition(environment).matchMethod(environment, classDefinition, idToString);
                assembler.add(this.where, 182, memberDefinition);
            } catch (ClassNotFound classNotFound) {
                throw new CompilerError(classNotFound);
            } catch (AmbiguousMember ambiguousMember) {
                throw new CompilerError(ambiguousMember);
            }
        } else {
            super.codeValue(environment, context, assembler);
        }
    }
}

