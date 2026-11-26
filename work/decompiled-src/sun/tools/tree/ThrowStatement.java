/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.java.ClassDeclaration;
import sun.tools.java.ClassDefinition;
import sun.tools.java.ClassNotFound;
import sun.tools.java.Constants;
import sun.tools.java.Environment;
import sun.tools.java.Type;
import sun.tools.tree.CheckContext;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.Statement;
import sun.tools.tree.Vset;

public class ThrowStatement
extends Statement {
    Expression expr;

    public ThrowStatement(long l, Expression expression) {
        super(104, l);
        this.expr = expression;
    }

    @Override
    Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        Constants constants;
        this.checkLabel(environment, context);
        try {
            vset = this.reach(environment, vset);
            this.expr.checkValue(environment, context, vset, hashtable);
            if (this.expr.type.isType(10)) {
                ClassDeclaration classDeclaration;
                ClassDefinition classDefinition;
                constants = environment.getClassDeclaration(this.expr.type);
                if (hashtable.get(constants) == null) {
                    hashtable.put(constants, this);
                }
                if (!(classDefinition = ((ClassDeclaration)constants).getClassDefinition(environment)).subClassOf(environment, classDeclaration = environment.getClassDeclaration(idJavaLangThrowable))) {
                    environment.error(this.where, "throw.not.throwable", classDefinition);
                }
                this.expr = this.convert(environment, context, Type.tObject, this.expr);
            } else if (!this.expr.type.isType(13)) {
                environment.error(this.expr.where, "throw.not.throwable", this.expr.type);
            }
        } catch (ClassNotFound classNotFound) {
            environment.error(this.where, "class.not.found", classNotFound.name, opNames[this.op]);
        }
        constants = context.getTryExitContext();
        if (constants != null) {
            ((CheckContext)constants).vsTryExit = ((CheckContext)constants).vsTryExit.join(vset);
        }
        return DEAD_END;
    }

    @Override
    public Statement inline(Environment environment, Context context) {
        this.expr = this.expr.inlineValue(environment, context);
        return this;
    }

    @Override
    public Statement copyInline(Context context, boolean bl) {
        ThrowStatement throwStatement = (ThrowStatement)this.clone();
        throwStatement.expr = this.expr.copyInline(context);
        return throwStatement;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        return 1 + this.expr.costInline(n, environment, context);
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        this.expr.codeValue(environment, context, assembler);
        assembler.add(this.where, 191);
    }

    @Override
    public void print(PrintStream printStream, int n) {
        super.print(printStream, n);
        printStream.print("throw ");
        this.expr.print(printStream);
        printStream.print(":");
    }
}

