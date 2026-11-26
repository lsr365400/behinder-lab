/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.util.Hashtable;
import sun.tools.asm.Assembler;
import sun.tools.java.AmbiguousClass;
import sun.tools.java.AmbiguousMember;
import sun.tools.java.ClassDeclaration;
import sun.tools.java.ClassDefinition;
import sun.tools.java.ClassNotFound;
import sun.tools.java.CompilerError;
import sun.tools.java.Constants;
import sun.tools.java.Environment;
import sun.tools.java.Identifier;
import sun.tools.java.MemberDefinition;
import sun.tools.java.Type;
import sun.tools.tree.CommaExpression;
import sun.tools.tree.CompoundStatement;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.ExpressionStatement;
import sun.tools.tree.FieldExpression;
import sun.tools.tree.InlineNewInstanceExpression;
import sun.tools.tree.LocalMember;
import sun.tools.tree.MethodExpression;
import sun.tools.tree.NaryExpression;
import sun.tools.tree.Statement;
import sun.tools.tree.TypeExpression;
import sun.tools.tree.UnaryExpression;
import sun.tools.tree.UplevelReference;
import sun.tools.tree.VarDeclarationStatement;
import sun.tools.tree.Vset;

public class NewInstanceExpression
extends NaryExpression {
    MemberDefinition field;
    Expression outerArg;
    ClassDefinition body;
    MemberDefinition implMethod = null;
    final int MAXINLINECOST = Statement.MAXINLINECOST;

    public NewInstanceExpression(long l, Expression expression, Expression[] expressionArray) {
        super(42, l, Type.tError, expression, expressionArray);
    }

    public NewInstanceExpression(long l, Expression expression, Expression[] expressionArray, Expression expression2, ClassDefinition classDefinition) {
        this(l, expression, expressionArray);
        this.outerArg = expression2;
        this.body = classDefinition;
    }

    public Expression getOuterArg() {
        return this.outerArg;
    }

    @Override
    int precedence() {
        return 100;
    }

    @Override
    public Expression order() {
        if (this.outerArg != null && opPrecedence[46] > this.outerArg.precedence()) {
            UnaryExpression unaryExpression = (UnaryExpression)this.outerArg;
            this.outerArg = unaryExpression.right;
            unaryExpression.right = this.order();
            return unaryExpression;
        }
        return this;
    }

    @Override
    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        int n;
        Expression[] expressionArray;
        Constants constants;
        ClassDefinition classDefinition = null;
        Expression expression = null;
        try {
            if (this.outerArg != null) {
                vset = this.outerArg.checkValue(environment, context, vset, hashtable);
                expression = this.outerArg;
                constants = FieldExpression.toIdentifier(this.right);
                if (constants != null && ((Identifier)constants).isQualified()) {
                    environment.error(this.where, "unqualified.name.required", constants);
                }
                if (constants == null || !this.outerArg.type.isType(10)) {
                    if (!this.outerArg.type.isType(13)) {
                        environment.error(this.where, "invalid.field.reference", idNew, this.outerArg.type);
                    }
                    this.outerArg = null;
                } else {
                    ClassDefinition classDefinition2 = environment.getClassDefinition(this.outerArg.type);
                    expressionArray = classDefinition2.resolveInnerClass(environment, (Identifier)constants);
                    this.right = new TypeExpression(this.right.where, Type.tClass((Identifier)expressionArray));
                    environment.resolve(this.right.where, context.field.getClassDefinition(), this.right.type);
                }
            }
            if (!(this.right instanceof TypeExpression)) {
                this.right = new TypeExpression(this.right.where, this.right.toType(environment, context));
            }
            if (this.right.type.isType(10)) {
                classDefinition = environment.getClassDefinition(this.right.type);
            }
        } catch (AmbiguousClass ambiguousClass) {
            environment.error(this.where, "ambig.class", ambiguousClass.name1, ambiguousClass.name2);
        } catch (ClassNotFound classNotFound) {
            environment.error(this.where, "class.not.found", classNotFound.name, context.field);
        }
        constants = this.right.type;
        boolean bl = ((Type)constants).isType(13);
        if (!((Type)constants).isType(10) && !bl) {
            environment.error(this.where, "invalid.arg.type", constants, opNames[this.op]);
            bl = true;
        }
        if (classDefinition == null) {
            this.type = Type.tError;
            return vset;
        }
        expressionArray = this.args;
        if ((expressionArray = NewInstanceExpression.insertOuterLink(environment, context, this.where, classDefinition, this.outerArg, expressionArray)).length > this.args.length) {
            this.outerArg = expressionArray[0];
        } else if (this.outerArg != null) {
            this.outerArg = new CommaExpression(this.outerArg.where, this.outerArg, null);
        }
        Type[] typeArray = new Type[expressionArray.length];
        for (int i = 0; i < expressionArray.length; ++i) {
            if (expressionArray[i] != expression) {
                vset = expressionArray[i].checkValue(environment, context, vset, hashtable);
            }
            typeArray[i] = expressionArray[i].type;
            bl = bl || typeArray[i].isType(13);
        }
        try {
            Object object;
            Constants constants2;
            if (bl) {
                this.type = Type.tError;
                return vset;
            }
            ClassDefinition classDefinition3 = context.field.getClassDefinition();
            ClassDeclaration classDeclaration = environment.getClassDeclaration((Type)constants);
            if (this.body != null) {
                constants2 = classDefinition3.getName().getQualifier();
                object = null;
                object = classDefinition.isInterface() ? environment.getClassDefinition(idJavaLangObject) : classDefinition;
                MemberDefinition memberDefinition = ((ClassDefinition)object).matchAnonConstructor(environment, (Identifier)constants2, typeArray);
                if (memberDefinition != null) {
                    environment.dtEvent("NewInstanceExpression.checkValue: ANON CLASS " + this.body + " SUPER " + classDefinition);
                    vset = this.body.checkLocalClass(environment, context, vset, classDefinition, expressionArray, memberDefinition.getType().getArgumentTypes());
                    constants = this.body.getClassDeclaration().getType();
                    classDefinition = this.body;
                }
            } else {
                if (classDefinition.isInterface()) {
                    environment.error(this.where, "new.intf", classDeclaration);
                    return vset;
                }
                if (classDefinition.mustBeAbstract(environment)) {
                    environment.error(this.where, "new.abstract", classDeclaration);
                    return vset;
                }
            }
            this.field = classDefinition.matchMethod(environment, classDefinition3, idInit, typeArray);
            if (this.field == null) {
                constants2 = classDefinition.findAnyMethod(environment, idInit);
                if (constants2 != null && new MethodExpression(this.where, this.right, (MemberDefinition)constants2, expressionArray).diagnoseMismatch(environment, expressionArray, typeArray)) {
                    return vset;
                }
                object = classDeclaration.getName().getName().toString();
                object = Type.tMethod(Type.tError, typeArray).typeString((String)object, false, false);
                environment.error(this.where, "unmatched.constr", object, classDeclaration);
                return vset;
            }
            if (this.field.isPrivate() && (constants2 = this.field.getClassDefinition()) != classDefinition3) {
                this.implMethod = ((ClassDefinition)constants2).getAccessMember(environment, context, this.field, false);
            }
            if (classDefinition.mustBeAbstract(environment)) {
                environment.error(this.where, "new.abstract", classDeclaration);
                return vset;
            }
            if (this.field.reportDeprecated(environment)) {
                environment.error(this.where, "warn.constr.is.deprecated", this.field, this.field.getClassDefinition());
            }
            if (this.field.isProtected() && !classDefinition3.getName().getQualifier().equals(this.field.getClassDeclaration().getName().getQualifier())) {
                environment.error(this.where, "invalid.protected.constructor.use", classDefinition3);
            }
        } catch (ClassNotFound classNotFound) {
            environment.error(this.where, "class.not.found", classNotFound.name, opNames[this.op]);
            return vset;
        } catch (AmbiguousMember ambiguousMember) {
            environment.error(this.where, "ambig.constr", ambiguousMember.field1, ambiguousMember.field2);
            return vset;
        }
        typeArray = this.field.getType().getArgumentTypes();
        for (n = 0; n < expressionArray.length; ++n) {
            expressionArray[n] = this.convert(environment, context, typeArray[n], expressionArray[n]);
        }
        if (expressionArray.length > this.args.length) {
            this.outerArg = expressionArray[0];
            for (n = 1; n < expressionArray.length; ++n) {
                this.args[n - 1] = expressionArray[n];
            }
        }
        ClassDeclaration[] classDeclarationArray = this.field.getExceptions(environment);
        for (int i = 0; i < classDeclarationArray.length; ++i) {
            if (hashtable.get(classDeclarationArray[i]) != null) continue;
            hashtable.put(classDeclarationArray[i], this);
        }
        this.type = constants;
        return vset;
    }

    public static Expression[] insertOuterLink(Environment environment, Context context, long l, ClassDefinition classDefinition, Expression expression, Expression[] expressionArray) {
        if (!classDefinition.isTopLevel() && !classDefinition.isLocal()) {
            Expression[] expressionArray2 = new Expression[1 + expressionArray.length];
            System.arraycopy(expressionArray, 0, expressionArray2, 1, expressionArray.length);
            try {
                if (expression == null) {
                    expression = context.findOuterLink(environment, l, classDefinition.findAnyMethod(environment, idInit));
                }
            } catch (ClassNotFound classNotFound) {
                // empty catch block
            }
            expressionArray2[0] = expression;
            expressionArray = expressionArray2;
        }
        return expressionArray;
    }

    @Override
    public Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        return this.checkValue(environment, context, vset, hashtable);
    }

    @Override
    public Expression copyInline(Context context) {
        NewInstanceExpression newInstanceExpression = (NewInstanceExpression)super.copyInline(context);
        if (this.outerArg != null) {
            newInstanceExpression.outerArg = this.outerArg.copyInline(context);
        }
        return newInstanceExpression;
    }

    Expression inlineNewInstance(Environment environment, Context context, Statement statement) {
        if (environment.dump()) {
            System.out.println("INLINE NEW INSTANCE " + this.field + " in " + context.field);
        }
        LocalMember[] localMemberArray = LocalMember.copyArguments(context, this.field);
        Statement[] statementArray = new Statement[localMemberArray.length + 2];
        int n = 1;
        if (this.outerArg != null && !this.outerArg.type.isType(11)) {
            n = 2;
            statementArray[1] = new VarDeclarationStatement(this.where, localMemberArray[1], this.outerArg);
        } else if (this.outerArg != null) {
            statementArray[0] = new ExpressionStatement(this.where, this.outerArg);
        }
        for (int i = 0; i < this.args.length; ++i) {
            statementArray[i + n] = new VarDeclarationStatement(this.where, localMemberArray[i + n], this.args[i]);
        }
        statementArray[statementArray.length - 1] = statement != null ? statement.copyInline(context, false) : null;
        LocalMember.doneWithArguments(context, localMemberArray);
        return new InlineNewInstanceExpression(this.where, this.type, this.field, new CompoundStatement(this.where, statementArray)).inline(environment, context);
    }

    @Override
    public Expression inline(Environment environment, Context context) {
        return this.inlineValue(environment, context);
    }

    @Override
    public Expression inlineValue(Environment environment, Context context) {
        ClassDefinition classDefinition;
        UplevelReference uplevelReference;
        if (this.body != null) {
            this.body.inlineLocalClass(environment);
        }
        if ((uplevelReference = (classDefinition = this.field.getClassDefinition()).getReferencesFrozen()) != null) {
            uplevelReference.willCodeArguments(environment, context);
        }
        try {
            if (this.outerArg != null) {
                this.outerArg = this.outerArg.type.isType(11) ? this.outerArg.inline(environment, context) : this.outerArg.inlineValue(environment, context);
            }
            for (int i = 0; i < this.args.length; ++i) {
                this.args[i] = this.args[i].inlineValue(environment, context);
            }
        } catch (ClassNotFound classNotFound) {
            throw new CompilerError(classNotFound);
        }
        if (this.outerArg != null && this.outerArg.type.isType(11)) {
            Expression expression = this.outerArg;
            this.outerArg = null;
            return new CommaExpression(this.where, expression, this);
        }
        return this;
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        if (this.body != null) {
            return n;
        }
        if (context == null) {
            return 2 + super.costInline(n, environment, context);
        }
        ClassDefinition classDefinition = context.field.getClassDefinition();
        try {
            if (classDefinition.permitInlinedAccess(environment, this.field.getClassDeclaration()) && classDefinition.permitInlinedAccess(environment, this.field)) {
                return 2 + super.costInline(n, environment, context);
            }
        } catch (ClassNotFound classNotFound) {
            // empty catch block
        }
        return n;
    }

    @Override
    public void code(Environment environment, Context context, Assembler assembler) {
        this.codeCommon(environment, context, assembler, false);
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        this.codeCommon(environment, context, assembler, true);
    }

    private void codeCommon(Environment environment, Context context, Assembler assembler, boolean bl) {
        ClassDefinition classDefinition;
        UplevelReference uplevelReference;
        assembler.add(this.where, 187, this.field.getClassDeclaration());
        if (bl) {
            assembler.add(this.where, 89);
        }
        if ((uplevelReference = (classDefinition = this.field.getClassDefinition()).getReferencesFrozen()) != null) {
            uplevelReference.codeArguments(environment, context, assembler, this.where, this.field);
        }
        if (this.outerArg != null) {
            this.outerArg.codeValue(environment, context, assembler);
            switch (this.outerArg.op) {
                case 49: 
                case 82: 
                case 83: {
                    break;
                }
                case 46: {
                    Constants constants = ((FieldExpression)this.outerArg).field;
                    if (constants != null && ((MemberDefinition)constants).isNeverNull()) break;
                }
                default: {
                    Constants constants;
                    try {
                        constants = environment.getClassDefinition(idJavaLangObject);
                        MemberDefinition memberDefinition = ((ClassDefinition)constants).getFirstMatch(idGetClass);
                        assembler.add(this.where, 89);
                        assembler.add(this.where, 182, memberDefinition);
                        assembler.add(this.where, 87);
                        break;
                    } catch (ClassNotFound classNotFound) {
                        // empty catch block
                    }
                }
            }
        }
        if (this.implMethod != null) {
            assembler.add(this.where, 1);
        }
        for (int i = 0; i < this.args.length; ++i) {
            this.args[i].codeValue(environment, context, assembler);
        }
        assembler.add(this.where, 183, this.implMethod != null ? this.implMethod : this.field);
    }
}

