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
import sun.tools.tree.CompoundStatement;
import sun.tools.tree.ConditionVars;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.Statement;
import sun.tools.tree.Vset;

public class ForStatement
extends Statement {
    Statement init;
    Expression cond;
    Expression inc;
    Statement body;

    public ForStatement(long l, Statement statement, Expression expression, Expression expression2, Statement statement2) {
        super(92, l);
        this.init = statement;
        this.cond = expression;
        this.inc = expression2;
        this.body = statement2;
    }

    @Override
    Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        ConditionVars conditionVars;
        this.checkLabel(environment, context);
        vset = this.reach(environment, vset);
        Context context2 = new Context(context, this);
        if (this.init != null) {
            vset = this.init.checkBlockStatement(environment, context2, vset, hashtable);
        }
        CheckContext checkContext = new CheckContext(context2, this);
        Vset vset2 = vset.copy();
        if (this.cond != null) {
            conditionVars = this.cond.checkCondition(environment, checkContext, vset, hashtable);
            this.cond = this.convert(environment, checkContext, Type.tBoolean, this.cond);
        } else {
            conditionVars = new ConditionVars();
            conditionVars.vsFalse = Vset.DEAD_END;
            conditionVars.vsTrue = vset;
        }
        vset = this.body.check(environment, checkContext, conditionVars.vsTrue, hashtable);
        vset = vset.join(checkContext.vsContinue);
        if (this.inc != null) {
            vset = this.inc.check(environment, checkContext, vset, hashtable);
        }
        context2.checkBackBranch(environment, this, vset2, vset);
        vset = checkContext.vsBreak.join(conditionVars.vsFalse);
        return context.removeAdditionalVars(vset);
    }

    @Override
    public Statement inline(Environment environment, Context context) {
        context = new Context(context, this);
        if (this.init != null) {
            Statement[] statementArray = new Statement[]{this.init, this};
            this.init = null;
            return new CompoundStatement(this.where, statementArray).inline(environment, context);
        }
        if (this.cond != null) {
            this.cond = this.cond.inlineValue(environment, context);
        }
        if (this.body != null) {
            this.body = this.body.inline(environment, context);
        }
        if (this.inc != null) {
            this.inc = this.inc.inline(environment, context);
        }
        return this;
    }

    @Override
    public Statement copyInline(Context context, boolean bl) {
        ForStatement forStatement = (ForStatement)this.clone();
        if (this.init != null) {
            forStatement.init = this.init.copyInline(context, bl);
        }
        if (this.cond != null) {
            forStatement.cond = this.cond.copyInline(context);
        }
        if (this.body != null) {
            forStatement.body = this.body.copyInline(context, bl);
        }
        if (this.inc != null) {
            forStatement.inc = this.inc.copyInline(context);
        }
        return forStatement;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        int n2 = 2;
        if (this.init != null) {
            n2 += this.init.costInline(n, environment, context);
        }
        if (this.cond != null) {
            n2 += this.cond.costInline(n, environment, context);
        }
        if (this.body != null) {
            n2 += this.body.costInline(n, environment, context);
        }
        if (this.inc != null) {
            n2 += this.inc.costInline(n, environment, context);
        }
        return n2;
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        CodeContext codeContext = new CodeContext(context, this);
        if (this.init != null) {
            this.init.code(environment, codeContext, assembler);
        }
        Label label = new Label();
        Label label2 = new Label();
        assembler.add(this.where, 167, label2);
        assembler.add(label);
        if (this.body != null) {
            this.body.code(environment, codeContext, assembler);
        }
        assembler.add(codeContext.contLabel);
        if (this.inc != null) {
            this.inc.code(environment, codeContext, assembler);
        }
        assembler.add(label2);
        if (this.cond != null) {
            this.cond.codeBranch(environment, codeContext, assembler, label, true);
        } else {
            assembler.add(this.where, 167, label);
        }
        assembler.add(codeContext.breakLabel);
    }

    @Override
    public void print(PrintStream printStream, int n) {
        super.print(printStream, n);
        printStream.print("for (");
        if (this.init != null) {
            this.init.print(printStream, n);
            printStream.print(" ");
        } else {
            printStream.print("; ");
        }
        if (this.cond != null) {
            this.cond.print(printStream);
            printStream.print(" ");
        }
        printStream.print("; ");
        if (this.inc != null) {
            this.inc.print(printStream);
        }
        printStream.print(") ");
        if (this.body != null) {
            this.body.print(printStream, n);
        } else {
            printStream.print(";");
        }
    }
}

