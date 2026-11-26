/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.Statement;
import sun.tools.tree.Vset;

public class CaseStatement
extends Statement {
    Expression expr;

    public CaseStatement(long l, Expression expression) {
        super(96, l);
        this.expr = expression;
    }

    @Override
    Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        if (this.expr != null) {
            this.expr.checkValue(environment, context, vset, hashtable);
            this.expr = this.convert(environment, context, Type.tInt, this.expr);
            this.expr = this.expr.inlineValue(environment, context);
        }
        return vset.clearDeadEnd();
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        return 6;
    }

    @Override
    public void print(PrintStream printStream, int n) {
        super.print(printStream, n);
        if (this.expr == null) {
            printStream.print("default");
        } else {
            printStream.print("case ");
            this.expr.print(printStream);
        }
        printStream.print(":");
    }
}

