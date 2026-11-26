/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Enumeration;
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
import sun.tools.tree.LocalMember;
import sun.tools.tree.Statement;
import sun.tools.tree.Vset;

public class FinallyStatement
extends Statement {
    Statement body;
    Statement finalbody;
    boolean finallyCanFinish;
    boolean needReturnSlot;
    Statement init;
    LocalMember tryTemp;

    public FinallyStatement(long l, Statement statement, Statement statement2) {
        super(103, l);
        this.body = statement;
        this.finalbody = statement2;
    }

    @Override
    Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        vset = this.reach(environment, vset);
        Hashtable hashtable2 = new Hashtable();
        CheckContext checkContext = new CheckContext(context, this);
        Vset vset2 = this.body.check(environment, checkContext, vset.copy(), hashtable2).join(checkContext.vsBreak);
        CheckContext checkContext2 = new CheckContext(context, this);
        checkContext2.vsContinue = null;
        Vset vset3 = this.finalbody.check(environment, checkContext2, vset, hashtable);
        this.finallyCanFinish = !vset3.isDeadEnd();
        vset3 = vset3.join(checkContext2.vsBreak);
        if (this.finallyCanFinish) {
            Enumeration enumeration = hashtable2.keys();
            while (enumeration.hasMoreElements()) {
                Object k = enumeration.nextElement();
                hashtable.put(k, hashtable2.get(k));
            }
        }
        return context.removeAdditionalVars(vset2.addDAandJoinDU(vset3));
    }

    @Override
    public Statement inline(Environment environment, Context context) {
        if (this.tryTemp != null) {
            context = new Context(context, this);
            context.declare(environment, this.tryTemp);
        }
        if (this.init != null) {
            this.init = this.init.inline(environment, context);
        }
        if (this.body != null) {
            this.body = this.body.inline(environment, context);
        }
        if (this.finalbody != null) {
            this.finalbody = this.finalbody.inline(environment, context);
        }
        if (this.body == null) {
            return this.eliminate(environment, this.finalbody);
        }
        if (this.finalbody == null) {
            return this.eliminate(environment, this.body);
        }
        return this;
    }

    @Override
    public Statement copyInline(Context context, boolean bl) {
        FinallyStatement finallyStatement = (FinallyStatement)this.clone();
        if (this.tryTemp != null) {
            finallyStatement.tryTemp = this.tryTemp.copyInline(context);
        }
        if (this.init != null) {
            finallyStatement.init = this.init.copyInline(context, bl);
        }
        if (this.body != null) {
            finallyStatement.body = this.body.copyInline(context, bl);
        }
        if (this.finalbody != null) {
            finallyStatement.finalbody = this.finalbody.copyInline(context, bl);
        }
        return finallyStatement;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        int n2 = 4;
        if (this.init != null && (n2 += this.init.costInline(n, environment, context)) >= n) {
            return n2;
        }
        if (this.body != null && (n2 += this.body.costInline(n, environment, context)) >= n) {
            return n2;
        }
        if (this.finalbody != null) {
            n2 += this.finalbody.costInline(n, environment, context);
        }
        return n2;
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        Constants constants;
        Object object;
        Object object2;
        context = new Context(context);
        Integer n = null;
        Integer n2 = null;
        Label label = new Label();
        if (this.tryTemp != null) {
            context.declare(environment, this.tryTemp);
        }
        if (this.init != null) {
            object2 = new CodeContext(context, this);
            this.init.code(environment, (Context)object2, assembler);
        }
        if (this.finallyCanFinish) {
            object = context.field.getClassDefinition();
            if (this.needReturnSlot) {
                Type type = context.field.getType().getReturnType();
                LocalMember localMember = new LocalMember(0L, (ClassDefinition)object, 0, type, idFinallyReturnValue);
                context.declare(environment, localMember);
                Environment.debugOutput("Assigning return slot to " + localMember.number);
            }
            object2 = new LocalMember(this.where, (ClassDefinition)object, 0, Type.tObject, null);
            constants = new LocalMember(this.where, (ClassDefinition)object, 0, Type.tInt, null);
            n = new Integer(context.declare(environment, (LocalMember)object2));
            n2 = new Integer(context.declare(environment, (LocalMember)constants));
        }
        object2 = new TryData();
        ((TryData)object2).add(null);
        constants = new CodeContext(context, this);
        assembler.add(this.where, -3, object2);
        this.body.code(environment, (Context)constants, assembler);
        assembler.add(constants.breakLabel);
        assembler.add(((TryData)object2).getEndLabel());
        if (this.finallyCanFinish) {
            assembler.add(this.where, 168, constants.contLabel);
            assembler.add(this.where, 167, label);
        } else {
            assembler.add(this.where, 167, constants.contLabel);
        }
        object = ((TryData)object2).getCatch(0);
        assembler.add(((CatchData)object).getLabel());
        if (this.finallyCanFinish) {
            assembler.add(this.where, 58, n);
            assembler.add(this.where, 168, constants.contLabel);
            assembler.add(this.where, 25, n);
            assembler.add(this.where, 191);
        } else {
            assembler.add(this.where, 87);
        }
        assembler.add(constants.contLabel);
        constants.contLabel = null;
        constants.breakLabel = label;
        if (this.finallyCanFinish) {
            assembler.add(this.where, 58, n2);
            this.finalbody.code(environment, (Context)constants, assembler);
            assembler.add(this.where, 169, n2);
        } else {
            this.finalbody.code(environment, (Context)constants, assembler);
        }
        assembler.add(label);
    }

    @Override
    public void print(PrintStream printStream, int n) {
        super.print(printStream, n);
        printStream.print("try ");
        if (this.body != null) {
            this.body.print(printStream, n);
        } else {
            printStream.print("<empty>");
        }
        printStream.print(" finally ");
        if (this.finalbody != null) {
            this.finalbody.print(printStream, n);
        } else {
            printStream.print("<empty>");
        }
    }
}

