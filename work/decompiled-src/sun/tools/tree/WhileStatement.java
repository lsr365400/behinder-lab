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

public class WhileStatement
extends Statement {
    Expression cond;
    Statement body;

    public WhileStatement(long l, Expression expression, Statement statement) {
        super(93, l);
        this.cond = expression;
        this.body = statement;
    }

    @Override
    Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        this.checkLabel(environment, context);
        CheckContext checkContext = new CheckContext(context, this);
        Vset vset2 = vset.copy();
        ConditionVars conditionVars = this.cond.checkCondition(environment, checkContext, this.reach(environment, vset), hashtable);
        this.cond = this.convert(environment, checkContext, Type.tBoolean, this.cond);
        vset = this.body.check(environment, checkContext, conditionVars.vsTrue, hashtable);
        vset = vset.join(checkContext.vsContinue);
        context.checkBackBranch(environment, this, vset2, vset);
        vset = checkContext.vsBreak.join(conditionVars.vsFalse);
        return context.removeAdditionalVars(vset);
    }

    @Override
    public Statement inline(Environment environment, Context context) {
        context = new Context(context, this);
        this.cond = this.cond.inlineValue(environment, context);
        if (this.body != null) {
            this.body = this.body.inline(environment, context);
        }
        return this;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        return 1 + this.cond.costInline(n, environment, context) + (this.body != null ? this.body.costInline(n, environment, context) : 0);
    }

    @Override
    public Statement copyInline(Context context, boolean bl) {
        WhileStatement whileStatement = (WhileStatement)this.clone();
        whileStatement.cond = this.cond.copyInline(context);
        if (this.body != null) {
            whileStatement.body = this.body.copyInline(context, bl);
        }
        return whileStatement;
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        CodeContext codeContext = new CodeContext(context, this);
        assembler.add(this.where, 167, codeContext.contLabel);
        Label label = new Label();
        assembler.add(label);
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
        printStream.print("while ");
        this.cond.print(printStream);
        if (this.body != null) {
            printStream.print(" ");
            this.body.print(printStream, n);
        } else {
            printStream.print(";");
        }
    }
}

