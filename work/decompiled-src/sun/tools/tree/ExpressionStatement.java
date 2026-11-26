/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.java.Environment;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.Statement;
import sun.tools.tree.Vset;

public class ExpressionStatement
extends Statement {
    Expression expr;

    public ExpressionStatement(long l, Expression expression) {
        super(106, l);
        this.expr = expression;
    }

    @Override
    Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        this.checkLabel(environment, context);
        return this.expr.check(environment, context, this.reach(environment, vset), hashtable);
    }

    @Override
    public Statement inline(Environment environment, Context context) {
        if (this.expr != null) {
            this.expr = this.expr.inline(environment, context);
            return this.expr == null ? null : this;
        }
        return null;
    }

    @Override
    public Statement copyInline(Context context, boolean bl) {
        ExpressionStatement expressionStatement = (ExpressionStatement)this.clone();
        expressionStatement.expr = this.expr.copyInline(context);
        return expressionStatement;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        return this.expr.costInline(n, environment, context);
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        this.expr.code(environment, context, assembler);
    }

    @Override
    public Expression firstConstructor() {
        return this.expr.firstConstructor();
    }

    @Override
    public void print(PrintStream printStream, int n) {
        super.print(printStream, n);
        if (this.expr != null) {
            this.expr.print(printStream);
        } else {
            printStream.print("<empty>");
        }
        printStream.print(";");
    }
}

