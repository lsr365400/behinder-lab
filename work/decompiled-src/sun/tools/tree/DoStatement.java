/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.asm.Label;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.CheckContext;
import sun.tools.tree.CodeContext;
import sun.tools.tree.ConditionVars;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.Statement;
import sun.tools.tree.Vset;

public class DoStatement
extends Statement {
    Statement body;
    Expression cond;

    public DoStatement(long l, Statement statement, Expression expression) {
        super(94, l);
        this.body = statement;
        this.cond = expression;
    }

    @Override
    Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        this.checkLabel(environment, context);
        CheckContext checkContext = new CheckContext(context, this);
        Vset vset2 = vset.copy();
        vset = this.body.check(environment, checkContext, this.reach(environment, vset), hashtable);
        vset = vset.join(checkContext.vsContinue);
        ConditionVars conditionVars = this.cond.checkCondition(environment, checkContext, vset, hashtable);
        this.cond = this.convert(environment, checkContext, Type.tBoolean, this.cond);
        context.checkBackBranch(environment, this, vset2, conditionVars.vsTrue);
        vset = checkContext.vsBreak.join(conditionVars.vsFalse);
        return context.removeAdditionalVars(vset);
    }

    @Override
    public Statement inline(Environment environment, Context context) {
        context = new Context(context, this);
        if (this.body != null) {
            this.body = this.body.inline(environment, context);
        }
        this.cond = this.cond.inlineValue(environment, context);
        return this;
    }

    @Override
    public Statement copyInline(Context context, boolean bl) {
        DoStatement doStatement = (DoStatement)this.clone();
        doStatement.cond = this.cond.copyInline(context);
        if (this.body != null) {
            doStatement.body = this.body.copyInline(context, bl);
        }
        return doStatement;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        return 1 + this.cond.costInline(n, environment, context) + (this.body != null ? this.body.costInline(n, environment, context) : 0);
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        Label label = new Label();
        assembler.add(label);
        CodeContext codeContext = new CodeContext(context, this);
        if (this.body != null) {
            this.body.code(environment, codeContext, assembler);
        }
        assembler.add(codeContext.contLabel);
        this.cond.codeBranch(environment, codeContext, assembler, label, true);
        assembler.add(codeContext.breakLabel);
    }

    @Override
    public void print(PrintStream printStream, int n) {
        super.print(printStream, n);
        printStream.print("do ");
        this.body.print(printStream, n);
        printStream.print(" while ");
        this.cond.print(printStream);
        printStream.print(";");
    }
}

