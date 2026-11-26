/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.java.Environment;
import sun.tools.tree.CheckContext;
import sun.tools.tree.CompoundStatement;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.ExpressionStatement;
import sun.tools.tree.FinallyStatement;
import sun.tools.tree.InlineReturnStatement;
import sun.tools.tree.Node;
import sun.tools.tree.Statement;
import sun.tools.tree.SynchronizedStatement;
import sun.tools.tree.Vset;

public class ReturnStatement
extends Statement {
    Expression expr;

    public ReturnStatement(long l, Expression expression) {
        super(100, l);
        this.expr = expression;
    }

    @Override
    Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        CheckContext checkContext;
        CheckContext checkContext2;
        this.checkLabel(environment, context);
        vset = this.reach(environment, vset);
        if (this.expr != null) {
            vset = this.expr.checkValue(environment, context, vset, hashtable);
        }
        if (context.field.isInitializer()) {
            environment.error(this.where, "return.inside.static.initializer");
            return DEAD_END;
        }
        if (context.field.getType().getReturnType().isType(11)) {
            if (this.expr != null) {
                if (context.field.isConstructor()) {
                    environment.error(this.where, "return.with.value.constr", context.field);
                } else {
                    environment.error(this.where, "return.with.value", context.field);
                }
                this.expr = null;
            }
        } else if (this.expr == null) {
            environment.error(this.where, "return.without.value", context.field);
        } else {
            this.expr = this.convert(environment, context, context.field.getType().getReturnType(), this.expr);
        }
        if ((checkContext2 = context.getReturnContext()) != null) {
            checkContext2.vsBreak = checkContext2.vsBreak.join(vset);
        }
        if ((checkContext = context.getTryExitContext()) != null) {
            checkContext.vsTryExit = checkContext.vsTryExit.join(vset);
        }
        if (this.expr != null) {
            Node node = null;
            Context context2 = context;
            while (context2 != null) {
                if (context2.node != null) {
                    if (context2.node.op == 47) break;
                    if (context2.node.op == 126) {
                        node = context2.node;
                        break;
                    }
                    if (context2.node.op == 103 && ((CheckContext)context2).vsContinue != null) {
                        node = context2.node;
                    }
                }
                context2 = context2.prev;
            }
            if (node != null) {
                if (node.op == 103) {
                    ((FinallyStatement)node).needReturnSlot = true;
                } else {
                    ((SynchronizedStatement)node).needReturnSlot = true;
                }
            }
        }
        return DEAD_END;
    }

    @Override
    public Statement inline(Environment environment, Context context) {
        if (this.expr != null) {
            this.expr = this.expr.inlineValue(environment, context);
        }
        return this;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        return 1 + (this.expr != null ? this.expr.costInline(n, environment, context) : 0);
    }

    @Override
    public Statement copyInline(Context context, boolean bl) {
        Expression expression;
        Expression expression2 = expression = this.expr != null ? this.expr.copyInline(context) : null;
        if (!bl && expression != null) {
            Statement[] statementArray = new Statement[]{new ExpressionStatement(this.where, expression), new InlineReturnStatement(this.where, null)};
            return new CompoundStatement(this.where, statementArray);
        }
        return new InlineReturnStatement(this.where, expression);
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        if (this.expr == null) {
            this.codeFinally(environment, context, assembler, null, null);
            assembler.add(this.where, 177);
        } else {
            this.expr.codeValue(environment, context, assembler);
            this.codeFinally(environment, context, assembler, null, this.expr.type);
            assembler.add(this.where, 172 + this.expr.type.getTypeCodeOffset());
        }
    }

    @Override
    public void print(PrintStream printStream, int n) {
        super.print(printStream, n);
        printStream.print("return");
        if (this.expr != null) {
            printStream.print(" ");
            this.expr.print(printStream);
        }
        printStream.print(";");
    }
}

