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
import sun.tools.tree.ExpressionStatement;
import sun.tools.tree.NotExpression;
import sun.tools.tree.Statement;
import sun.tools.tree.Vset;

public class IfStatement
extends Statement {
    Expression cond;
    Statement ifTrue;
    Statement ifFalse;

    public IfStatement(long l, Expression expression, Statement statement, Statement statement2) {
        super(90, l);
        this.cond = expression;
        this.ifTrue = statement;
        this.ifFalse = statement2;
    }

    @Override
    Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        this.checkLabel(environment, context);
        CheckContext checkContext = new CheckContext(context, this);
        ConditionVars conditionVars = this.cond.checkCondition(environment, checkContext, this.reach(environment, vset), hashtable);
        this.cond = this.convert(environment, checkContext, Type.tBoolean, this.cond);
        Vset vset2 = conditionVars.vsTrue.clearDeadEnd();
        Vset vset3 = conditionVars.vsFalse.clearDeadEnd();
        vset2 = this.ifTrue.check(environment, checkContext, vset2, hashtable);
        if (this.ifFalse != null) {
            vset3 = this.ifFalse.check(environment, checkContext, vset3, hashtable);
        }
        vset = vset2.join(vset3.join(checkContext.vsBreak));
        return context.removeAdditionalVars(vset);
    }

    @Override
    public Statement inline(Environment environment, Context context) {
        context = new Context(context, this);
        this.cond = this.cond.inlineValue(environment, context);
        if (this.ifTrue != null) {
            this.ifTrue = this.ifTrue.inline(environment, context);
        }
        if (this.ifFalse != null) {
            this.ifFalse = this.ifFalse.inline(environment, context);
        }
        if (this.cond.equals(true)) {
            return this.eliminate(environment, this.ifTrue);
        }
        if (this.cond.equals(false)) {
            return this.eliminate(environment, this.ifFalse);
        }
        if (this.ifTrue == null && this.ifFalse == null) {
            return this.eliminate(environment, new ExpressionStatement(this.where, this.cond).inline(environment, context));
        }
        if (this.ifTrue == null) {
            this.cond = new NotExpression(this.cond.where, this.cond).inlineValue(environment, context);
            return this.eliminate(environment, new IfStatement(this.where, this.cond, this.ifFalse, null));
        }
        return this;
    }

    @Override
    public Statement copyInline(Context context, boolean bl) {
        IfStatement ifStatement = (IfStatement)this.clone();
        ifStatement.cond = this.cond.copyInline(context);
        if (this.ifTrue != null) {
            ifStatement.ifTrue = this.ifTrue.copyInline(context, bl);
        }
        if (this.ifFalse != null) {
            ifStatement.ifFalse = this.ifFalse.copyInline(context, bl);
        }
        return ifStatement;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        int n2 = 1 + this.cond.costInline(n, environment, context);
        if (this.ifTrue != null) {
            n2 += this.ifTrue.costInline(n, environment, context);
        }
        if (this.ifFalse != null) {
            n2 += this.ifFalse.costInline(n, environment, context);
        }
        return n2;
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        CodeContext codeContext = new CodeContext(context, this);
        Label label = new Label();
        this.cond.codeBranch(environment, codeContext, assembler, label, false);
        this.ifTrue.code(environment, codeContext, assembler);
        if (this.ifFalse != null) {
            Label label2 = new Label();
            assembler.add(true, this.where, 167, label2);
            assembler.add(label);
            this.ifFalse.code(environment, codeContext, assembler);
            assembler.add(label2);
        } else {
            assembler.add(label);
        }
        assembler.add(codeContext.breakLabel);
    }

    @Override
    public void print(PrintStream printStream, int n) {
        super.print(printStream, n);
        printStream.print("if ");
        this.cond.print(printStream);
        printStream.print(" ");
        this.ifTrue.print(printStream, n);
        if (this.ifFalse != null) {
            printStream.print(" else ");
            this.ifFalse.print(printStream, n);
        }
    }
}

