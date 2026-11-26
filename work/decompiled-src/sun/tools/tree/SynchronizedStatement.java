/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.asm.CatchData;
import sun.tools.asm.Label;
import sun.tools.asm.TryData;
import sun.tools.java.ClassDefinition;
import sun.tools.java.Constants;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.CheckContext;
import sun.tools.tree.CodeContext;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.LocalMember;
import sun.tools.tree.Statement;
import sun.tools.tree.Vset;

public class SynchronizedStatement
extends Statement {
    Expression expr;
    Statement body;
    boolean needReturnSlot;

    public SynchronizedStatement(long l, Expression expression, Statement statement) {
        super(126, l);
        this.expr = expression;
        this.body = statement;
    }

    @Override
    Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        this.checkLabel(environment, context);
        CheckContext checkContext = new CheckContext(context, this);
        vset = this.reach(environment, vset);
        vset = this.expr.checkValue(environment, checkContext, vset, hashtable);
        if (this.expr.type.equals(Type.tNull)) {
            environment.error(this.expr.where, "synchronized.null");
        }
        this.expr = this.convert(environment, checkContext, Type.tClass(idJavaLangObject), this.expr);
        vset = this.body.check(environment, checkContext, vset, hashtable);
        return context.removeAdditionalVars(vset.join(checkContext.vsBreak));
    }

    @Override
    public Statement inline(Environment environment, Context context) {
        if (this.body != null) {
            this.body = this.body.inline(environment, context);
        }
        this.expr = this.expr.inlineValue(environment, context);
        return this;
    }

    @Override
    public Statement copyInline(Context context, boolean bl) {
        SynchronizedStatement synchronizedStatement = (SynchronizedStatement)this.clone();
        synchronizedStatement.expr = this.expr.copyInline(context);
        if (this.body != null) {
            synchronizedStatement.body = this.body.copyInline(context, bl);
        }
        return synchronizedStatement;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        int n2 = 1;
        if (this.expr != null && (n2 += this.expr.costInline(n, environment, context)) >= n) {
            return n2;
        }
        if (this.body != null) {
            n2 += this.body.costInline(n, environment, context);
        }
        return n2;
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        LocalMember localMember;
        Constants constants;
        ClassDefinition classDefinition = context.field.getClassDefinition();
        this.expr.codeValue(environment, context, assembler);
        context = new Context(context);
        if (this.needReturnSlot) {
            constants = context.field.getType().getReturnType();
            localMember = new LocalMember(0L, classDefinition, 0, (Type)constants, idFinallyReturnValue);
            context.declare(environment, localMember);
            Environment.debugOutput("Assigning return slot to " + localMember.number);
        }
        constants = new LocalMember(this.where, classDefinition, 0, Type.tObject, null);
        localMember = new LocalMember(this.where, classDefinition, 0, Type.tInt, null);
        Integer n = new Integer(context.declare(environment, (LocalMember)constants));
        Integer n2 = new Integer(context.declare(environment, localMember));
        Label label = new Label();
        TryData tryData = new TryData();
        tryData.add(null);
        assembler.add(this.where, 58, n);
        assembler.add(this.where, 25, n);
        assembler.add(this.where, 194);
        CodeContext codeContext = new CodeContext(context, this);
        assembler.add(this.where, -3, tryData);
        if (this.body != null) {
            this.body.code(environment, codeContext, assembler);
        } else {
            assembler.add(this.where, 0);
        }
        assembler.add(codeContext.breakLabel);
        assembler.add(tryData.getEndLabel());
        assembler.add(this.where, 25, n);
        assembler.add(this.where, 195);
        assembler.add(this.where, 167, label);
        CatchData catchData = tryData.getCatch(0);
        assembler.add(catchData.getLabel());
        assembler.add(this.where, 25, n);
        assembler.add(this.where, 195);
        assembler.add(this.where, 191);
        assembler.add(codeContext.contLabel);
        assembler.add(this.where, 58, n2);
        assembler.add(this.where, 25, n);
        assembler.add(this.where, 195);
        assembler.add(this.where, 169, n2);
        assembler.add(label);
    }

    @Override
    public void print(PrintStream printStream, int n) {
        super.print(printStream, n);
        printStream.print("synchronized ");
        this.expr.print(printStream);
        printStream.print(" ");
        if (this.body != null) {
            this.body.print(printStream, n);
        } else {
            printStream.print("{}");
        }
    }
}

