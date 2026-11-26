/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.java.CompilerError;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.CommaExpression;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.NaryExpression;
import sun.tools.tree.Vset;

public class ArrayExpression
extends NaryExpression {
    public ArrayExpression(long l, Expression[] expressionArray) {
        super(57, l, Type.tError, null, expressionArray);
    }

    @Override
    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        environment.error(this.where, "invalid.array.expr");
        return vset;
    }

    @Override
    public Vset checkInitializer(Environment environment, Context context, Vset vset, Type type, Hashtable hashtable) {
        if (!type.isType(9)) {
            if (!type.isType(13)) {
                environment.error(this.where, "invalid.array.init", type);
            }
            return vset;
        }
        this.type = type;
        type = type.getElementType();
        for (int i = 0; i < this.args.length; ++i) {
            vset = this.args[i].checkInitializer(environment, context, vset, type, hashtable);
            this.args[i] = this.convert(environment, context, type, this.args[i]);
        }
        return vset;
    }

    @Override
    public Expression inline(Environment environment, Context context) {
        Expression expression = null;
        for (int i = 0; i < this.args.length; ++i) {
            this.args[i] = this.args[i].inline(environment, context);
            if (this.args[i] == null) continue;
            expression = expression == null ? this.args[i] : new CommaExpression(this.where, expression, this.args[i]);
        }
        return expression;
    }

    @Override
    public Expression inlineValue(Environment environment, Context context) {
        for (int i = 0; i < this.args.length; ++i) {
            this.args[i] = this.args[i].inlineValue(environment, context);
        }
        return this;
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        boolean bl = false;
        assembler.add(this.where, 18, new Integer(this.args.length));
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
        block17: for (int i = 0; i < this.args.length; ++i) {
            if (this.args[i].equalsDefault()) continue;
            assembler.add(this.where, 89);
            assembler.add(this.where, 18, new Integer(i));
            this.args[i].codeValue(environment, context, assembler);
            switch (this.type.getElementType().getTypeCode()) {
                case 0: 
                case 1: {
                    assembler.add(this.where, 84);
                    continue block17;
                }
                case 2: {
                    assembler.add(this.where, 85);
                    continue block17;
                }
                case 3: {
                    assembler.add(this.where, 86);
                    continue block17;
                }
                default: {
                    assembler.add(this.where, 79 + this.type.getElementType().getTypeCodeOffset());
                }
            }
        }
    }
}

