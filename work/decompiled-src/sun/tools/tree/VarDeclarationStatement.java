/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.asm.LocalVariable;
import sun.tools.java.ClassDefinition;
import sun.tools.java.ClassNotFound;
import sun.tools.java.Constants;
import sun.tools.java.Environment;
import sun.tools.java.Identifier;
import sun.tools.java.Type;
import sun.tools.tree.ArrayAccessExpression;
import sun.tools.tree.AssignExpression;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.ExpressionStatement;
import sun.tools.tree.IdentifierExpression;
import sun.tools.tree.LocalMember;
import sun.tools.tree.Statement;
import sun.tools.tree.Vset;

public class VarDeclarationStatement
extends Statement {
    LocalMember field;
    Expression expr;

    public VarDeclarationStatement(long l, Expression expression) {
        super(108, l);
        this.expr = expression;
    }

    public VarDeclarationStatement(long l, LocalMember localMember, Expression expression) {
        super(108, l);
        this.field = localMember;
        this.expr = expression;
    }

    @Override
    Vset checkDeclaration(Environment environment, Context context, Vset vset, int n, Type type, Hashtable hashtable) {
        Constants constants;
        if (this.labels != null) {
            environment.error(this.where, "declaration.with.label", this.labels[0]);
        }
        if (this.field != null) {
            if (context.getLocalClass(this.field.getName()) != null && this.field.isInnerClass()) {
                environment.error(this.where, "local.class.redefined", this.field.getName());
            }
            context.declare(environment, this.field);
            if (this.field.isInnerClass()) {
                ClassDefinition classDefinition = this.field.getInnerClass();
                try {
                    vset = classDefinition.checkLocalClass(environment, context, vset, null, null, null);
                } catch (ClassNotFound classNotFound) {
                    environment.error(this.where, "class.not.found", classNotFound.name, opNames[this.op]);
                }
                return vset;
            }
            vset.addVar(this.field.number);
            return this.expr != null ? this.expr.checkValue(environment, context, vset, hashtable) : vset;
        }
        Expression expression = this.expr;
        if (expression.op == 1) {
            this.expr = ((AssignExpression)expression).right;
            expression = ((AssignExpression)expression).left;
        } else {
            this.expr = null;
        }
        boolean bl = type.isType(13);
        while (expression.op == 48) {
            constants = (ArrayAccessExpression)expression;
            if (constants.index != null) {
                environment.error(constants.index.where, "array.dim.in.type");
                bl = true;
            }
            expression = constants.right;
            type = Type.tArray(type);
        }
        if (expression.op == 60) {
            constants = ((IdentifierExpression)expression).id;
            if (context.getLocalField((Identifier)constants) != null) {
                environment.error(this.where, "local.redefined", constants);
            }
            this.field = new LocalMember(expression.where, context.field.getClassDefinition(), n, type, (Identifier)constants);
            context.declare(environment, this.field);
            if (this.expr != null) {
                vset = this.expr.checkInitializer(environment, context, vset, type, hashtable);
                this.expr = this.convert(environment, context, type, this.expr);
                this.field.setValue(this.expr);
                if (this.field.isConstant()) {
                    this.field.addModifiers(0x100000);
                }
                vset.addVar(this.field.number);
            } else if (bl) {
                vset.addVar(this.field.number);
            } else {
                vset.addVarUnassigned(this.field.number);
            }
            return vset;
        }
        environment.error(expression.where, "invalid.decl");
        return vset;
    }

    @Override
    public Statement inline(Environment environment, Context context) {
        if (this.field.isInnerClass()) {
            ClassDefinition classDefinition = this.field.getInnerClass();
            classDefinition.inlineLocalClass(environment);
            return null;
        }
        if (environment.opt() && !this.field.isUsed()) {
            return new ExpressionStatement(this.where, this.expr).inline(environment, context);
        }
        context.declare(environment, this.field);
        if (this.expr != null) {
            this.expr = this.expr.inlineValue(environment, context);
            this.field.setValue(this.expr);
            if (environment.opt() && this.field.writecount == 0) {
                if (this.expr.op == 60) {
                    IdentifierExpression identifierExpression = (IdentifierExpression)this.expr;
                    if (identifierExpression.field.isLocal() && (context = context.getInlineContext()) != null && ((LocalMember)identifierExpression.field).number < context.varNumber) {
                        this.field.setValue(this.expr);
                        this.field.addModifiers(0x100000);
                    }
                }
                if (this.expr.isConstant() || this.expr.op == 82 || this.expr.op == 83) {
                    this.field.setValue(this.expr);
                    this.field.addModifiers(0x100000);
                }
            }
        }
        return this;
    }

    @Override
    public Statement copyInline(Context context, boolean bl) {
        VarDeclarationStatement varDeclarationStatement = (VarDeclarationStatement)this.clone();
        if (this.expr != null) {
            varDeclarationStatement.expr = this.expr.copyInline(context);
        }
        return varDeclarationStatement;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        if (this.field != null && this.field.isInnerClass()) {
            return n;
        }
        return this.expr != null ? this.expr.costInline(n, environment, context) : 0;
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        if (this.expr != null && !this.expr.type.isType(11)) {
            context.declare(environment, this.field);
            this.expr.codeValue(environment, context, assembler);
            assembler.add(this.where, 54 + this.field.getType().getTypeCodeOffset(), new LocalVariable(this.field, this.field.number));
        } else {
            context.declare(environment, this.field);
            if (this.expr != null) {
                this.expr.code(environment, context, assembler);
            }
        }
    }

    @Override
    public void print(PrintStream printStream, int n) {
        printStream.print("local ");
        if (this.field != null) {
            printStream.print(this.field + "#" + this.field.hashCode());
            if (this.expr != null) {
                printStream.print(" = ");
                this.expr.print(printStream);
            }
        } else {
            this.expr.print(printStream);
            printStream.print(";");
        }
    }
}

