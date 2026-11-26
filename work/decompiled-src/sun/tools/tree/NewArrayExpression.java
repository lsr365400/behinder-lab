/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.util.Hashtable;
import sun.tools.asm.ArrayData;
import sun.tools.asm.Assembler;
import sun.tools.java.CompilerError;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.CommaExpression;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.NaryExpression;
import sun.tools.tree.Vset;

public class NewArrayExpression
extends NaryExpression {
    Expression init;

    public NewArrayExpression(long l, Expression expression, Expression[] expressionArray) {
        super(41, l, Type.tError, expression, expressionArray);
    }

    public NewArrayExpression(long l, Expression expression, Expression[] expressionArray, Expression expression2) {
        this(l, expression, expressionArray);
        this.init = expression2;
    }

    @Override
    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        this.type = this.right.toType(environment, context);
        boolean bl = this.init != null;
        for (int i = 0; i < this.args.length; ++i) {
            Expression expression = this.args[i];
            if (expression == null) {
                if (i == 0 && !bl) {
                    environment.error(this.where, "array.dim.missing");
                }
                bl = true;
            } else {
                if (bl) {
                    environment.error(expression.where, "invalid.array.dim");
                }
                vset = expression.checkValue(environment, context, vset, hashtable);
                this.args[i] = this.convert(environment, context, Type.tInt, expression);
            }
            this.type = Type.tArray(this.type);
        }
        if (this.init != null) {
            vset = this.init.checkInitializer(environment, context, vset, this.type, hashtable);
            this.init = this.convert(environment, context, this.type, this.init);
        }
        return vset;
    }

    @Override
    public Expression copyInline(Context context) {
        NewArrayExpression newArrayExpression = (NewArrayExpression)super.copyInline(context);
        if (this.init != null) {
            newArrayExpression.init = this.init.copyInline(context);
        }
        return newArrayExpression;
    }

    @Override
    public Expression inline(Environment environment, Context context) {
        Expression expression = null;
        for (int i = 0; i < this.args.length; ++i) {
            if (this.args[i] == null) continue;
            expression = expression != null ? new CommaExpression(this.where, expression, this.args[i]) : this.args[i];
        }
        if (this.init != null) {
            expression = expression != null ? new CommaExpression(this.where, expression, this.init) : this.init;
        }
        return expression != null ? expression.inline(environment, context) : null;
    }

    @Override
    public Expression inlineValue(Environment environment, Context context) {
        if (this.init != null) {
            return this.init.inlineValue(environment, context);
        }
        for (int i = 0; i < this.args.length; ++i) {
            if (this.args[i] == null) continue;
            this.args[i] = this.args[i].inlineValue(environment, context);
        }
        return this;
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        int n = 0;
        for (int i = 0; i < this.args.length; ++i) {
            if (this.args[i] == null) continue;
            this.args[i].codeValue(environment, context, assembler);
            ++n;
        }
        if (this.args.length > 1) {
            assembler.add(this.where, 197, new ArrayData(this.type, n));
            return;
        }
        switch (this.type.getElementType().getTypeCode()) {
            case 0: {
                assembler.add(this.where, 188, new Integer(4));
                break;
            }
            case 1: {
                assembler.add(this.where, 188, new Integer(8));
                break;
            }
            case 3: {
                assembler.add(this.where, 188, new Integer(9));
                break;
            }
            case 2: {
                assembler.add(this.where, 188, new Integer(5));
                break;
            }
            case 4: {
                assembler.add(this.where, 188, new Integer(10));
                break;
            }
            case 5: {
                assembler.add(this.where, 188, new Integer(11));
                break;
            }
            case 6: {
                assembler.add(this.where, 188, new Integer(6));
                break;
            }
            case 7: {
                assembler.add(this.where, 188, new Integer(7));
                break;
            }
            case 9: {
                assembler.add(this.where, 189, this.type.getElementType());
                break;
            }
            case 10: {
                assembler.add(this.where, 189, environment.getClassDeclaration(this.type.getElementType()));
                break;
            }
            default: {
                throw new CompilerError("codeValue");
            }
        }
    }
}

