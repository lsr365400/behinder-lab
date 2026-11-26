/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.UnaryExpression;

public class NaryExpression
extends UnaryExpression {
    Expression[] args;

    NaryExpression(int n, long l, Type type, Expression expression, Expression[] expressionArray) {
        super(n, l, type, expression);
        this.args = expressionArray;
    }

    @Override
    public Expression copyInline(Context context) {
        NaryExpression naryExpression = (NaryExpression)this.clone();
        if (this.right != null) {
            naryExpression.right = this.right.copyInline(context);
        }
        naryExpression.args = new Expression[this.args.length];
        for (int i = 0; i < this.args.length; ++i) {
            if (this.args[i] == null) continue;
            naryExpression.args[i] = this.args[i].copyInline(context);
        }
        return naryExpression;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        int n2 = 3;
        if (this.right != null) {
            n2 += this.right.costInline(n, environment, context);
        }
        for (int i = 0; i < this.args.length && n2 < n; ++i) {
            if (this.args[i] == null) continue;
            n2 += this.args[i].costInline(n, environment, context);
        }
        return n2;
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print("(" + opNames[this.op] + "#" + this.hashCode());
        if (this.right != null) {
            printStream.print(" ");
            this.right.print(printStream);
        }
        for (int i = 0; i < this.args.length; ++i) {
            printStream.print(" ");
            if (this.args[i] != null) {
                this.args[i].print(printStream);
                continue;
            }
            printStream.print("<null>");
        }
        printStream.print(")");
    }
}

