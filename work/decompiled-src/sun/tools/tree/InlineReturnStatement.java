/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import sun.tools.asm.Assembler;
import sun.tools.java.Environment;
import sun.tools.tree.CodeContext;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.Statement;

public class InlineReturnStatement
extends Statement {
    Expression expr;

    public InlineReturnStatement(long l, Expression expression) {
        super(149, l);
        this.expr = expression;
    }

    Context getDestination(Context context) {
        while (context != null) {
            if (context.node != null && (context.node.op == 150 || context.node.op == 151)) {
                return context;
            }
            context = context.prev;
        }
        return null;
    }

    @Override
    public Statement inline(Environment environment, Context context) {
        if (this.expr != null) {
            this.expr = this.expr.inlineValue(environment, context);
        }
        return this;
    }

    @Override
    public Statement copyInline(Context context, boolean bl) {
        InlineReturnStatement inlineReturnStatement = (InlineReturnStatement)this.clone();
        if (this.expr != null) {
            inlineReturnStatement.expr = this.expr.copyInline(context);
        }
        return inlineReturnStatement;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        return 1 + (this.expr != null ? this.expr.costInline(n, environment, context) : 0);
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        if (this.expr != null) {
            this.expr.codeValue(environment, context, assembler);
        }
        CodeContext codeContext = (CodeContext)this.getDestination(context);
        assembler.add(this.where, 167, codeContext.breakLabel);
    }

    @Override
    public void print(PrintStream printStream, int n) {
        super.print(printStream, n);
        printStream.print("inline-return");
        if (this.expr != null) {
            printStream.print(" ");
            this.expr.print(printStream);
        }
        printStream.print(";");
    }
}

