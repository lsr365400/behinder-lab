/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Enumeration;
import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.asm.CatchData;
import sun.tools.asm.TryData;
import sun.tools.java.ClassDeclaration;
import sun.tools.java.ClassDefinition;
import sun.tools.java.ClassNotFound;
import sun.tools.java.Constants;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.CatchStatement;
import sun.tools.tree.CheckContext;
import sun.tools.tree.CodeContext;
import sun.tools.tree.Context;
import sun.tools.tree.Statement;
import sun.tools.tree.Vset;

public class TryStatement
extends Statement {
    Statement body;
    Statement[] args;
    long arrayCloneWhere;

    public TryStatement(long l, Statement statement, Statement[] statementArray) {
        super(101, l);
        this.body = statement;
        this.args = statementArray;
    }

    @Override
    Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        this.checkLabel(environment, context);
        try {
            Constants constants;
            Object object;
            Constants constants2;
            Constants constants3;
            Constants constants4;
            int n;
            vset = this.reach(environment, vset);
            Hashtable hashtable2 = new Hashtable();
            CheckContext checkContext = new CheckContext(context, this);
            Vset vset2 = this.body.check(environment, checkContext, vset.copy(), hashtable2);
            Vset vset3 = Vset.firstDAandSecondDU(vset, vset2.copy().join(checkContext.vsTryExit));
            for (n = 0; n < this.args.length; ++n) {
                vset2 = vset2.join(this.args[n].check(environment, checkContext, vset3.copy(), hashtable));
            }
            block3: for (n = 1; n < this.args.length; ++n) {
                constants4 = (CatchStatement)this.args[n];
                if (constants4.field == null) continue;
                Type type = constants4.field.getType();
                constants3 = environment.getClassDefinition(type);
                for (int i = 0; i < n; ++i) {
                    Type type2;
                    constants2 = (CatchStatement)this.args[i];
                    if (((CatchStatement)constants2).field == null || !((ClassDefinition)constants3).subClassOf(environment, (ClassDeclaration)(object = environment.getClassDeclaration(type2 = ((CatchStatement)constants2).field.getType())))) continue;
                    environment.error(this.args[n].where, "catch.not.reached");
                    continue block3;
                }
            }
            ClassDeclaration classDeclaration = environment.getClassDeclaration(idJavaLangError);
            constants4 = environment.getClassDeclaration(idJavaLangRuntimeException);
            for (int i = 0; i < this.args.length; ++i) {
                Type type;
                constants3 = (CatchStatement)this.args[i];
                if (((CatchStatement)constants3).field == null || !(type = ((CatchStatement)constants3).field.getType()).isType(10) || ((ClassDefinition)(constants2 = environment.getClassDefinition(type))).subClassOf(environment, classDeclaration) || ((ClassDefinition)constants2).superClassOf(environment, classDeclaration) || ((ClassDefinition)constants2).subClassOf(environment, (ClassDeclaration)constants4) || ((ClassDefinition)constants2).superClassOf(environment, (ClassDeclaration)constants4)) continue;
                boolean bl = false;
                object = hashtable2.keys();
                while (object.hasMoreElements()) {
                    constants = (ClassDeclaration)object.nextElement();
                    if (!((ClassDefinition)constants2).superClassOf(environment, (ClassDeclaration)constants) && !((ClassDefinition)constants2).subClassOf(environment, (ClassDeclaration)constants)) continue;
                    bl = true;
                    break;
                }
                if (!bl && this.arrayCloneWhere != 0L && ((ClassDefinition)constants2).getName().toString().equals("java.lang.CloneNotSupportedException")) {
                    environment.error(this.arrayCloneWhere, "warn.array.clone.supported", ((ClassDefinition)constants2).getName());
                }
                if (bl) continue;
                environment.error(((CatchStatement)constants3).where, "catch.not.thrown", ((ClassDefinition)constants2).getName());
            }
            Enumeration enumeration = hashtable2.keys();
            while (enumeration.hasMoreElements()) {
                constants3 = (ClassDeclaration)enumeration.nextElement();
                ClassDefinition classDefinition = ((ClassDeclaration)constants3).getClassDefinition(environment);
                boolean bl = true;
                for (int i = 0; i < this.args.length; ++i) {
                    object = (CatchStatement)this.args[i];
                    if (((CatchStatement)object).field == null || (constants = ((CatchStatement)object).field.getType()).isType(13) || !classDefinition.subClassOf(environment, environment.getClassDeclaration((Type)constants))) continue;
                    bl = false;
                    break;
                }
                if (!bl) continue;
                hashtable.put(constants3, hashtable2.get(constants3));
            }
            return context.removeAdditionalVars(vset2.join(checkContext.vsBreak));
        } catch (ClassNotFound classNotFound) {
            environment.error(this.where, "class.not.found", classNotFound.name, opNames[this.op]);
            return vset;
        }
    }

    @Override
    public Statement inline(Environment environment, Context context) {
        if (this.body != null) {
            this.body = this.body.inline(environment, new Context(context, this));
        }
        if (this.body == null) {
            return null;
        }
        for (int i = 0; i < this.args.length; ++i) {
            if (this.args[i] == null) continue;
            this.args[i] = this.args[i].inline(environment, new Context(context, this));
        }
        return this.args.length == 0 ? this.eliminate(environment, this.body) : this;
    }

    @Override
    public Statement copyInline(Context context, boolean bl) {
        TryStatement tryStatement = (TryStatement)this.clone();
        if (this.body != null) {
            tryStatement.body = this.body.copyInline(context, bl);
        }
        tryStatement.args = new Statement[this.args.length];
        for (int i = 0; i < this.args.length; ++i) {
            if (this.args[i] == null) continue;
            tryStatement.args[i] = this.args[i].copyInline(context, bl);
        }
        return tryStatement;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        return n;
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        Object object;
        int n;
        CodeContext codeContext = new CodeContext(context, this);
        TryData tryData = new TryData();
        for (n = 0; n < this.args.length; ++n) {
            object = ((CatchStatement)this.args[n]).field.getType();
            if (((Type)object).isType(10)) {
                tryData.add(environment.getClassDeclaration((Type)object));
                continue;
            }
            tryData.add(object);
        }
        assembler.add(this.where, -3, tryData);
        if (this.body != null) {
            this.body.code(environment, codeContext, assembler);
        }
        assembler.add(tryData.getEndLabel());
        assembler.add(this.where, 167, codeContext.breakLabel);
        for (n = 0; n < this.args.length; ++n) {
            object = tryData.getCatch(n);
            assembler.add(((CatchData)object).getLabel());
            this.args[n].code(environment, codeContext, assembler);
            assembler.add(this.where, 167, codeContext.breakLabel);
        }
        assembler.add(codeContext.breakLabel);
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
        for (int i = 0; i < this.args.length; ++i) {
            printStream.print(" ");
            this.args[i].print(printStream, n);
        }
    }
}

