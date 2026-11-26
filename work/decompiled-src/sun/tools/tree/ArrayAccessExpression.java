/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.FieldExpression;
import sun.tools.tree.FieldUpdater;
import sun.tools.tree.TypeExpression;
import sun.tools.tree.UnaryExpression;
import sun.tools.tree.Vset;

public class ArrayAccessExpression
extends UnaryExpression {
    Expression index;

    public ArrayAccessExpression(long l, Expression expression, Expression expression2) {
        super(48, l, Type.tError, expression);
        this.index = expression2;
    }

    @Override
    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        vset = this.right.checkValue(environment, context, vset, hashtable);
        if (this.index == null) {
            environment.error(this.where, "array.index.required");
            return vset;
        }
        vset = this.index.checkValue(environment, context, vset, hashtable);
        this.index = this.convert(environment, context, Type.tInt, this.index);
        if (!this.right.type.isType(9)) {
            if (!this.right.type.isType(13)) {
                environment.error(this.where, "not.array", this.right.type);
            }
            return vset;
        }
        this.type = this.right.type.getElementType();
        return vset;
    }

    @Override
    public Vset checkAmbigName(Environment environment, Context context, Vset vset, Hashtable hashtable, UnaryExpression unaryExpression) {
        if (this.index == null) {
            vset = this.right.checkAmbigName(environment, context, vset, hashtable, this);
            if (this.right.type == Type.tPackage) {
                FieldExpression.reportFailedPackagePrefix(environment, this.right);
                return vset;
            }
            if (this.right instanceof TypeExpression) {
                Type type = Type.tArray(this.right.type);
                unaryExpression.right = new TypeExpression(this.where, type);
                return vset;
            }
            environment.error(this.where, "array.index.required");
            return vset;
        }
        return super.checkAmbigName(environment, context, vset, hashtable, unaryExpression);
    }

    @Override
    public Vset checkLHS(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        return this.checkValue(environment, context, vset, hashtable);
    }

    @Override
    public Vset checkAssignOp(Environment environment, Context context, Vset vset, Hashtable hashtable, Expression expression) {
        return this.checkValue(environment, context, vset, hashtable);
    }

    @Override
    public FieldUpdater getAssigner(Environment environment, Context context) {
        return null;
    }

    @Override
    public FieldUpdater getUpdater(Environment environment, Context context) {
        return null;
    }

    @Override
    Type toType(Environment environment, Context context) {
        return this.toType(environment, this.right.toType(environment, context));
    }

    Type toType(Environment environment, Type type) {
        if (this.index != null) {
            environment.error(this.index.where, "array.dim.in.type");
        }
        return Type.tArray(type);
    }

    @Override
    public Expression inline(Environment environment, Context context) {
        this.right = this.right.inlineValue(environment, context);
        this.index = this.index.inlineValue(environment, context);
        return this;
    }

    @Override
    public Expression inlineValue(Environment environment, Context context) {
        this.right = this.right.inlineValue(environment, context);
        this.index = this.index.inlineValue(environment, context);
        return this;
    }

    @Override
    public Expression inlineLHS(Environment environment, Context context) {
        return this.inlineValue(environment, context);
    }

    @Override
    public Expression copyInline(Context context) {
        ArrayAccessExpression arrayAccessExpression = (ArrayAccessExpression)this.clone();
        arrayAccessExpression.right = this.right.copyInline(context);
        arrayAccessExpression.index = this.index == null ? null : this.index.copyInline(context);
        return arrayAccessExpression;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        return 1 + this.right.costInline(n, environment, context) + this.index.costInline(n, environment, context);
    }

    @Override
    int codeLValue(Environment environment, Context context, Assembler assembler) {
        this.right.codeValue(environment, context, assembler);
        this.index.codeValue(environment, context, assembler);
        return 2;
    }

    @Override
    void codeLoad(Environment environment, Context context, Assembler assembler) {
        switch (this.type.getTypeCode()) {
            case 0: 
            case 1: {
                assembler.add(this.where, 51);
                break;
            }
            case 2: {
                assembler.add(this.where, 52);
                break;
            }
            case 3: {
                assembler.add(this.where, 53);
                break;
            }
            default: {
                assembler.add(this.where, 46 + this.type.getTypeCodeOffset());
            }
        }
    }

    @Override
    void codeStore(Environment environment, Context context, Assembler assembler) {
        switch (this.type.getTypeCode()) {
            case 0: 
            case 1: {
                assembler.add(this.where, 84);
                break;
            }
            case 2: {
                assembler.add(this.where, 85);
                break;
            }
            case 3: {
                assembler.add(this.where, 86);
                break;
            }
            default: {
                assembler.add(this.where, 79 + this.type.getTypeCodeOffset());
            }
        }
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        this.codeLValue(environment, context, assembler);
        this.codeLoad(environment, context, assembler);
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print("(" + opNames[this.op] + " ");
        this.right.print(printStream);
        printStream.print(" ");
        if (this.index != null) {
            this.index.print(printStream);
        } else {
            printStream.print("<empty>");
        }
        printStream.print(")");
    }
}

