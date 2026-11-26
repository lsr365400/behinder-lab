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
import sun.tools.tree.FieldUpdater;
import sun.tools.tree.LocalMember;
import sun.tools.tree.Vset;

public class ThisExpression
extends Expression {
    LocalMember field;
    Expression implementation;
    Expression outerArg;

    public ThisExpression(long l) {
        super(82, l, Type.tObject);
    }

    protected ThisExpression(int n, long l) {
        super(n, l, Type.tObject);
    }

    public ThisExpression(long l, LocalMember localMember) {
        super(82, l, Type.tObject);
        this.field = localMember;
        ++localMember.readcount;
    }

    public ThisExpression(long l, Context context) {
        super(82, l, Type.tObject);
        this.field = context.getLocalField(idThis);
        ++this.field.readcount;
    }

    public ThisExpression(long l, Expression expression) {
        this(l);
        this.outerArg = expression;
    }

    @Override
    public Expression getImplementation() {
        if (this.implementation != null) {
            return this.implementation;
        }
        return this;
    }

    public Expression getOuterArg() {
        return this.outerArg;
    }

    @Override
    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        if (context.field.isStatic()) {
            environment.error(this.where, "undef.var", opNames[this.op]);
            this.type = Type.tError;
            return vset;
        }
        if (this.field == null) {
            this.field = context.getLocalField(idThis);
            ++this.field.readcount;
        }
        if (this.field.scopeNumber < context.frameNumber) {
            this.implementation = context.makeReference(environment, this.field);
        }
        if (!vset.testVar(this.field.number)) {
            environment.error(this.where, "access.inst.before.super", opNames[this.op]);
        }
        this.type = this.field == null ? context.field.getClassDeclaration().getType() : this.field.getType();
        return vset;
    }

    @Override
    public boolean isNonNull() {
        return true;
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
    public Expression inlineValue(Environment environment, Context context) {
        Expression expression;
        if (this.implementation != null) {
            return this.implementation.inlineValue(environment, context);
        }
        if (this.field != null && this.field.isInlineable(environment, false) && (expression = (Expression)this.field.getValue(environment)) != null) {
            expression = expression.copyInline(context);
            expression.type = this.type;
            return expression;
        }
        return this;
    }

    @Override
    public Expression copyInline(Context context) {
        if (this.implementation != null) {
            return this.implementation.copyInline(context);
        }
        ThisExpression thisExpression = (ThisExpression)this.clone();
        if (this.field == null) {
            thisExpression.field = context.getLocalField(idThis);
            ++thisExpression.field.readcount;
        } else {
            thisExpression.field = this.field.getCurrentInlineCopy(context);
        }
        if (this.outerArg != null) {
            thisExpression.outerArg = this.outerArg.copyInline(context);
        }
        return thisExpression;
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        assembler.add(this.where, 25, new Integer(this.field.number));
    }

    @Override
    public void print(PrintStream printStream) {
        if (this.outerArg != null) {
            printStream.print("(outer=");
            this.outerArg.print(printStream);
            printStream.print(" ");
        }
        String string = this.field == null ? "" : this.field.getClassDefinition().getName().getFlatName().getName() + ".";
        string = string + opNames[this.op];
        printStream.print(string + "#" + (this.field != null ? this.field.hashCode() : 0));
        if (this.outerArg != null) {
            printStream.print(")");
        }
    }
}

