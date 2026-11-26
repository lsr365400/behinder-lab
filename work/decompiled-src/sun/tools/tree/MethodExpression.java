/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.tree;

import java.io.PrintStream;
import java.util.Hashtable;
import sun.tools.asm.Assembler;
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
import sun.tools.tree.AssignExpression;
import sun.tools.tree.CommaExpression;
import sun.tools.tree.CompoundStatement;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.ExpressionStatement;
import sun.tools.tree.FieldExpression;
import sun.tools.tree.IdentifierExpression;
import sun.tools.tree.InlineMethodExpression;
import sun.tools.tree.LocalMember;
import sun.tools.tree.NaryExpression;
import sun.tools.tree.NewInstanceExpression;
import sun.tools.tree.NullExpression;
import sun.tools.tree.Statement;
import sun.tools.tree.SuperExpression;
import sun.tools.tree.ThisExpression;
import sun.tools.tree.TryStatement;
import sun.tools.tree.TypeExpression;
import sun.tools.tree.UplevelReference;
import sun.tools.tree.VarDeclarationStatement;
import sun.tools.tree.Vset;

public class MethodExpression
extends NaryExpression {
    Identifier id;
    ClassDefinition clazz;
    MemberDefinition field;
    Expression implementation;
    private boolean isSuper;
    static final int MAXINLINECOST = Statement.MAXINLINECOST;

    public MethodExpression(long l, Expression expression, Identifier identifier, Expression[] expressionArray) {
        super(47, l, Type.tError, expression, expressionArray);
        this.id = identifier;
    }

    public MethodExpression(long l, Expression expression, MemberDefinition memberDefinition, Expression[] expressionArray) {
        super(47, l, memberDefinition.getType().getReturnType(), expression, expressionArray);
        this.id = memberDefinition.getName();
        this.field = memberDefinition;
        this.clazz = memberDefinition.getClassDefinition();
    }

    public MethodExpression(long l, Expression expression, MemberDefinition memberDefinition, Expression[] expressionArray, boolean bl) {
        this(l, expression, memberDefinition, expressionArray);
        this.isSuper = bl;
    }

    @Override
    public Expression getImplementation() {
        if (this.implementation != null) {
            return this.implementation;
        }
        return this;
    }

    @Override
    public Vset checkValue(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        Expression expression;
        int n;
        Constants constants;
        Object object;
        Object object2;
        Type[] typeArray;
        ClassDeclaration classDeclaration = null;
        boolean bl = false;
        boolean bl2 = false;
        MemberDefinition memberDefinition = null;
        Type[] typeArray2 = context.field.getClassDefinition();
        Expression[] expressionArray = this.args;
        if (this.id.equals(idInit)) {
            typeArray = typeArray2;
            try {
                object2 = null;
                if (this.right instanceof SuperExpression) {
                    typeArray = typeArray.getSuperClass().getClassDefinition(environment);
                    object2 = ((SuperExpression)this.right).outerArg;
                } else if (this.right instanceof ThisExpression) {
                    object2 = ((ThisExpression)this.right).outerArg;
                }
                expressionArray = NewInstanceExpression.insertOuterLink(environment, context, this.where, (ClassDefinition)typeArray, (Expression)object2, expressionArray);
            } catch (ClassNotFound classNotFound) {
                // empty catch block
            }
        }
        typeArray = new Type[expressionArray.length];
        object2 = typeArray2;
        try {
            ClassDefinition classDefinition;
            if (this.right == null) {
                Object object3;
                bl2 = context.field.isStatic();
                MemberDefinition memberDefinition2 = null;
                for (object3 = typeArray2; object3 != null && (memberDefinition2 = ((ClassDefinition)object3).findAnyMethod(environment, this.id)) == null; object3 = ((ClassDefinition)object3).getOuterClass()) {
                }
                if (memberDefinition2 == null) {
                    classDeclaration = context.field.getClassDeclaration();
                } else {
                    classDeclaration = ((ClassDefinition)object3).getClassDeclaration();
                    if (memberDefinition2.getClassDefinition() != object3) {
                        object = object3;
                        while ((object = ((ClassDefinition)object).getOuterClass()) != null) {
                            constants = ((ClassDefinition)object).findAnyMethod(environment, this.id);
                            if (constants == null || constants.getClassDefinition() != object) continue;
                            environment.error(this.where, "inherited.hides.method", this.id, ((ClassDefinition)object3).getClassDeclaration(), ((ClassDefinition)object).getClassDeclaration());
                            break;
                        }
                    }
                }
            } else {
                if (this.id.equals(idInit)) {
                    int n2 = context.getThisNumber();
                    if (!context.field.isConstructor()) {
                        environment.error(this.where, "invalid.constr.invoke");
                        return vset.addVar(n2);
                    }
                    if (!vset.isReallyDeadEnd() && vset.testVar(n2)) {
                        environment.error(this.where, "constr.invoke.not.first");
                        return vset;
                    }
                    vset = vset.addVar(n2);
                    vset = this.right instanceof SuperExpression ? this.right.checkAmbigName(environment, context, vset, hashtable, this) : this.right.checkValue(environment, context, vset, hashtable);
                } else {
                    vset = this.right.checkAmbigName(environment, context, vset, hashtable, this);
                    if (this.right.type == Type.tPackage) {
                        FieldExpression.reportFailedPackagePrefix(environment, this.right);
                        return vset;
                    }
                    if (this.right instanceof TypeExpression) {
                        bl2 = true;
                    }
                }
                if (this.right.type.isType(10)) {
                    classDeclaration = environment.getClassDeclaration(this.right.type);
                } else if (this.right.type.isType(9)) {
                    bl = true;
                    classDeclaration = environment.getClassDeclaration(Type.tObject);
                } else {
                    if (!this.right.type.isType(13)) {
                        environment.error(this.where, "invalid.method.invoke", this.right.type);
                    }
                    return vset;
                }
                if (this.right instanceof FieldExpression) {
                    Identifier identifier = ((FieldExpression)this.right).id;
                    if (identifier == idThis) {
                        object2 = ((FieldExpression)this.right).clazz;
                    } else if (identifier == idSuper) {
                        this.isSuper = true;
                        object2 = ((FieldExpression)this.right).clazz;
                    }
                } else if (this.right instanceof SuperExpression) {
                    this.isSuper = true;
                }
                if (this.id != idInit && !FieldExpression.isTypeAccessible(this.where, environment, this.right.type, (ClassDefinition)object2)) {
                    ClassDeclaration classDeclaration2 = ((ClassDefinition)object2).getClassDeclaration();
                    if (bl2) {
                        environment.error(this.where, "no.type.access", this.id, this.right.type.toString(), classDeclaration2);
                    } else {
                        environment.error(this.where, "cant.access.member.type", this.id, this.right.type.toString(), classDeclaration2);
                    }
                }
            }
            n = 0;
            if (this.id.equals(idInit)) {
                vset = vset.clearVar(context.getThisNumber());
            }
            for (int i = 0; i < expressionArray.length; ++i) {
                vset = expressionArray[i].checkValue(environment, context, vset, hashtable);
                typeArray[i] = expressionArray[i].type;
                n = n != 0 || typeArray[i].isType(13) ? 1 : 0;
            }
            if (this.id.equals(idInit)) {
                vset = vset.addVar(context.getThisNumber());
            }
            if (n != 0) {
                return vset;
            }
            this.clazz = classDeclaration.getClassDefinition(environment);
            if (this.field == null) {
                this.field = this.clazz.matchMethod(environment, (ClassDefinition)object2, this.id, typeArray);
                if (this.field == null) {
                    if (this.id.equals(idInit)) {
                        if (this.diagnoseMismatch(environment, expressionArray, typeArray)) {
                            return vset;
                        }
                        String string = this.clazz.getName().getName().toString();
                        string = Type.tMethod(Type.tError, typeArray).typeString(string, false, false);
                        environment.error(this.where, "unmatched.constr", string, classDeclaration);
                        return vset;
                    }
                    String string = this.id.toString();
                    string = Type.tMethod(Type.tError, typeArray).typeString(string, false, false);
                    if (this.clazz.findAnyMethod(environment, this.id) == null) {
                        if (context.getField(environment, this.id) != null) {
                            environment.error(this.where, "invalid.method", this.id, classDeclaration);
                        } else {
                            environment.error(this.where, "undef.meth", string, classDeclaration);
                        }
                    } else if (!this.diagnoseMismatch(environment, expressionArray, typeArray)) {
                        environment.error(this.where, "unmatched.meth", string, classDeclaration);
                    }
                    return vset;
                }
            }
            this.type = this.field.getType().getReturnType();
            if (bl2 && !this.field.isStatic()) {
                environment.error(this.where, "no.static.meth.access", this.field, this.field.getClassDeclaration());
                return vset;
            }
            if (!(!this.field.isProtected() || this.right == null || this.right instanceof SuperExpression || this.right instanceof FieldExpression && ((FieldExpression)this.right).id == idSuper || ((ClassDefinition)object2).protectedAccess(environment, this.field, this.right.type))) {
                environment.error(this.where, "invalid.protected.method.use", this.field.getName(), this.field.getClassDeclaration(), this.right.type);
                return vset;
            }
            if (this.right instanceof FieldExpression && ((FieldExpression)this.right).id == idSuper && !this.field.isPrivate() && object2 != typeArray2) {
                memberDefinition = ((ClassDefinition)object2).getAccessMember(environment, context, this.field, true);
            }
            if (memberDefinition == null && this.field.isPrivate() && (classDefinition = this.field.getClassDefinition()) != typeArray2) {
                memberDefinition = classDefinition.getAccessMember(environment, context, this.field, false);
            }
            if (this.field.isAbstract() && this.right != null && this.right.op == 83) {
                environment.error(this.where, "invoke.abstract", this.field, this.field.getClassDeclaration());
                return vset;
            }
            if (this.field.reportDeprecated(environment)) {
                if (this.field.isConstructor()) {
                    environment.error(this.where, "warn.constr.is.deprecated", this.field);
                } else {
                    environment.error(this.where, "warn.meth.is.deprecated", this.field, this.field.getClassDefinition());
                }
            }
            if (this.field.isConstructor() && context.field.equals(this.field)) {
                environment.error(this.where, "recursive.constr", this.field);
            }
            if (object2 == typeArray2) {
                ClassDefinition classDefinition2 = this.field.getClassDefinition();
                if (!this.field.isConstructor() && classDefinition2.isPackagePrivate() && !classDefinition2.getName().getQualifier().equals(((ClassDefinition)object2).getName().getQualifier())) {
                    this.field = MemberDefinition.makeProxyMember(this.field, this.clazz, environment);
                }
            }
            ((ClassDefinition)object2).addDependency(this.field.getClassDeclaration());
            if (object2 != typeArray2) {
                typeArray2.addDependency(this.field.getClassDeclaration());
            }
        } catch (ClassNotFound classNotFound) {
            environment.error(this.where, "class.not.found", classNotFound.name, context.field);
            return vset;
        } catch (AmbiguousMember ambiguousMember) {
            environment.error(this.where, "ambig.field", this.id, ambiguousMember.field1, ambiguousMember.field2);
            return vset;
        }
        if (this.right == null && !this.field.isStatic()) {
            this.right = context.findOuterLink(environment, this.where, this.field);
            vset = this.right.checkValue(environment, context, vset, hashtable);
        }
        typeArray = this.field.getType().getArgumentTypes();
        for (n = 0; n < expressionArray.length; ++n) {
            expressionArray[n] = this.convert(environment, context, typeArray[n], expressionArray[n]);
        }
        if (this.field.isConstructor()) {
            MemberDefinition memberDefinition3 = this.field;
            if (memberDefinition != null) {
                memberDefinition3 = memberDefinition;
            }
            int n3 = expressionArray.length;
            object = expressionArray;
            if (n3 > this.args.length) {
                int n4;
                if (this.right instanceof SuperExpression) {
                    constants = new SuperExpression(this.right.where, context);
                    ((SuperExpression)this.right).outerArg = expressionArray[0];
                } else if (this.right instanceof ThisExpression) {
                    constants = new ThisExpression(this.right.where, context);
                } else {
                    throw new CompilerError("this.init");
                }
                if (memberDefinition != null) {
                    object = new Expression[n3 + 1];
                    this.args = new Expression[n3];
                    object[0] = expressionArray[0];
                    object[1] = new NullExpression(this.where);
                    this.args[0] = object[1];
                    for (n4 = 1; n4 < n3; ++n4) {
                        Expression expression2 = expressionArray[n4];
                        object[n4 + 1] = expression2;
                        this.args[n4] = expression2;
                    }
                } else {
                    for (n4 = 1; n4 < n3; ++n4) {
                        this.args[n4 - 1] = expressionArray[n4];
                    }
                }
                this.implementation = new MethodExpression(this.where, (Expression)constants, memberDefinition3, (Expression[])object);
                this.implementation.type = this.type;
            } else {
                if (memberDefinition != null) {
                    object = new Expression[n3 + 1];
                    object[0] = new NullExpression(this.where);
                    for (int i = 0; i < n3; ++i) {
                        object[i + 1] = expressionArray[i];
                    }
                }
                this.implementation = new MethodExpression(this.where, this.right, memberDefinition3, (Expression[])object);
            }
        } else {
            if (expressionArray.length > this.args.length) {
                throw new CompilerError("method arg");
            }
            if (memberDefinition != null) {
                Expression[] expressionArray2 = this.args;
                if (this.field.isStatic()) {
                    MethodExpression methodExpression = new MethodExpression(this.where, null, memberDefinition, expressionArray2);
                    this.implementation = new CommaExpression(this.where, this.right, methodExpression);
                } else {
                    int n5 = expressionArray2.length;
                    object = new Expression[n5 + 1];
                    object[0] = this.right;
                    for (int i = 0; i < n5; ++i) {
                        object[i + 1] = expressionArray2[i];
                    }
                    this.implementation = new MethodExpression(this.where, null, memberDefinition, (Expression[])object);
                }
            }
        }
        if (context.field.isConstructor() && this.field.isConstructor() && this.right != null && this.right.op == 83 && (expression = this.makeVarInits(environment, context)) != null) {
            if (this.implementation == null) {
                this.implementation = (Expression)this.clone();
            }
            this.implementation = new CommaExpression(this.where, this.implementation, expression);
        }
        ClassDeclaration[] classDeclarationArray = this.field.getExceptions(environment);
        if (bl && this.field.getName() == idClone && this.field.getType().getArgumentTypes().length == 0) {
            classDeclarationArray = new ClassDeclaration[]{};
            Context context2 = context;
            while (context2 != null) {
                if (context2.node != null && context2.node.op == 101) {
                    ((TryStatement)context2.node).arrayCloneWhere = this.where;
                }
                context2 = context2.prev;
            }
        }
        for (int i = 0; i < classDeclarationArray.length; ++i) {
            if (hashtable.get(classDeclarationArray[i]) != null) continue;
            hashtable.put(classDeclarationArray[i], this);
        }
        if (context.field.isConstructor() && this.field.isConstructor() && this.right != null && this.right.op == 82) {
            ClassDefinition classDefinition = this.field.getClassDefinition();
            for (object = classDefinition.getFirstMember(); object != null; object = ((MemberDefinition)object).getNextMember()) {
                if (!((MemberDefinition)object).isVariable() || !((MemberDefinition)object).isBlankFinal() || ((MemberDefinition)object).isStatic()) continue;
                vset = vset.addVar(context.getFieldNumber((MemberDefinition)object));
            }
        }
        return vset;
    }

    @Override
    public Vset check(Environment environment, Context context, Vset vset, Hashtable hashtable) {
        return this.checkValue(environment, context, vset, hashtable);
    }

    boolean diagnoseMismatch(Environment environment, Expression[] expressionArray, Type[] typeArray) throws ClassNotFound {
        Type[] typeArray2 = new Type[1];
        boolean bl = false;
        int n = 0;
        while (n < typeArray.length) {
            String string;
            int n2 = this.clazz.diagnoseMismatch(environment, this.id, typeArray, n, typeArray2);
            String string2 = string = this.id.equals(idInit) ? "constructor" : opNames[this.op];
            if (n2 == -2) {
                environment.error(this.where, "wrong.number.args", string);
                bl = true;
            }
            if (n2 < 0) break;
            int n3 = n2 >> 2;
            boolean bl2 = (n2 & 2) != 0;
            boolean bl3 = (n2 & 1) != 0;
            Type type = typeArray2[0];
            String string3 = "" + type;
            if (bl2) {
                environment.error(expressionArray[n3].where, "explicit.cast.needed", string, typeArray[n3], string3);
            } else {
                environment.error(expressionArray[n3].where, "incompatible.type", string, typeArray[n3], string3);
            }
            bl = true;
            n = n3 + 1;
        }
        return bl;
    }

    private Expression inlineMethod(Environment environment, Context context, Statement statement, boolean bl) {
        if (environment.dump()) {
            System.out.println("INLINE METHOD " + this.field + " in " + context.field);
        }
        LocalMember[] localMemberArray = LocalMember.copyArguments(context, this.field);
        Statement[] statementArray = new Statement[localMemberArray.length + 2];
        int n = 0;
        if (this.field.isStatic()) {
            statementArray[0] = new ExpressionStatement(this.where, this.right);
        } else {
            if (this.right != null && this.right.op == 83) {
                this.right = new ThisExpression(this.right.where, context);
            }
            statementArray[0] = new VarDeclarationStatement(this.where, localMemberArray[n++], this.right);
        }
        for (int i = 0; i < this.args.length; ++i) {
            statementArray[i + 1] = new VarDeclarationStatement(this.where, localMemberArray[n++], this.args[i]);
        }
        statementArray[statementArray.length - 1] = statement != null ? statement.copyInline(context, bl) : null;
        LocalMember.doneWithArguments(context, localMemberArray);
        Type type = bl ? this.type : Type.tVoid;
        InlineMethodExpression inlineMethodExpression = new InlineMethodExpression(this.where, type, this.field, new CompoundStatement(this.where, statementArray));
        return bl ? ((Expression)inlineMethodExpression).inlineValue(environment, context) : ((Expression)inlineMethodExpression).inline(environment, context);
    }

    @Override
    public Expression inline(Environment environment, Context context) {
        if (this.implementation != null) {
            return this.implementation.inline(environment, context);
        }
        try {
            Statement statement;
            if (this.right != null) {
                this.right = this.field.isStatic() ? this.right.inline(environment, context) : this.right.inlineValue(environment, context);
            }
            for (int i = 0; i < this.args.length; ++i) {
                this.args[i] = this.args[i].inlineValue(environment, context);
            }
            ClassDefinition classDefinition = context.field.getClassDefinition();
            Expression expression = this;
            if (!(!environment.opt() || !this.field.isInlineable(environment, this.clazz.isFinal()) || this.right != null && this.right.op != 82 && !this.field.isStatic() || !classDefinition.permitInlinedAccess(environment, this.field.getClassDeclaration()) || !classDefinition.permitInlinedAccess(environment, this.field) || this.right != null && !classDefinition.permitInlinedAccess(environment, environment.getClassDeclaration(this.right.type)) || this.id != null && this.id.equals(idInit) || context.field.isInitializer() || !context.field.isMethod() || context.getInlineMemberContext(this.field) != null || (statement = (Statement)this.field.getValue(environment)) != null && statement.costInline(MAXINLINECOST, environment, context) >= MAXINLINECOST)) {
                expression = this.inlineMethod(environment, context, statement, false);
            }
            return expression;
        } catch (ClassNotFound classNotFound) {
            throw new CompilerError(classNotFound);
        }
    }

    @Override
    public Expression inlineValue(Environment environment, Context context) {
        if (this.implementation != null) {
            return this.implementation.inlineValue(environment, context);
        }
        try {
            ClassDefinition classDefinition;
            Constants constants;
            if (this.right != null) {
                Expression expression = this.right = this.field.isStatic() ? this.right.inline(environment, context) : this.right.inlineValue(environment, context);
            }
            if (this.field.getName().equals(idInit) && (constants = (classDefinition = this.field.getClassDefinition()).getReferencesFrozen()) != null) {
                ((UplevelReference)constants).willCodeArguments(environment, context);
            }
            for (int i = 0; i < this.args.length; ++i) {
                this.args[i] = this.args[i].inlineValue(environment, context);
            }
            ClassDefinition classDefinition2 = context.field.getClassDefinition();
            if (environment.opt() && this.field.isInlineable(environment, this.clazz.isFinal()) && (this.right == null || this.right.op == 82 || this.field.isStatic()) && classDefinition2.permitInlinedAccess(environment, this.field.getClassDeclaration()) && classDefinition2.permitInlinedAccess(environment, this.field) && (this.right == null || classDefinition2.permitInlinedAccess(environment, environment.getClassDeclaration(this.right.type))) && !context.field.isInitializer() && context.field.isMethod() && context.getInlineMemberContext(this.field) == null && ((constants = (Statement)this.field.getValue(environment)) == null || ((Statement)constants).costInline(MAXINLINECOST, environment, context) < MAXINLINECOST)) {
                return this.inlineMethod(environment, context, (Statement)constants, true);
            }
            return this;
        } catch (ClassNotFound classNotFound) {
            throw new CompilerError(classNotFound);
        }
    }

    @Override
    public Expression copyInline(Context context) {
        if (this.implementation != null) {
            return this.implementation.copyInline(context);
        }
        return super.copyInline(context);
    }

    @Override
    public int costInline(int n, Environment environment, Context context) {
        if (this.implementation != null) {
            return this.implementation.costInline(n, environment, context);
        }
        if (this.right != null && this.right.op == 83) {
            return n;
        }
        return super.costInline(n, environment, context);
    }

    private Expression makeVarInits(Environment environment, Context context) {
        ClassDefinition classDefinition = context.field.getClassDefinition();
        Expression expression = null;
        for (MemberDefinition memberDefinition = classDefinition.getFirstMember(); memberDefinition != null; memberDefinition = memberDefinition.getNextMember()) {
            if (!memberDefinition.isVariable() && !memberDefinition.isInitializer() || memberDefinition.isStatic()) continue;
            try {
                memberDefinition.check(environment);
            } catch (ClassNotFound classNotFound) {
                environment.error(memberDefinition.getWhere(), "class.not.found", classNotFound.name, memberDefinition.getClassDefinition());
            }
            Expression expression2 = null;
            if (memberDefinition.isUplevelValue()) {
                if (memberDefinition != classDefinition.findOuterMember()) continue;
                IdentifierExpression identifierExpression = new IdentifierExpression(this.where, memberDefinition.getName());
                if (!identifierExpression.bind(environment, context)) {
                    throw new CompilerError("bind " + identifierExpression.id);
                }
                expression2 = identifierExpression;
            } else if (memberDefinition.isInitializer()) {
                Statement statement = (Statement)memberDefinition.getValue();
                expression2 = new InlineMethodExpression(this.where, Type.tVoid, memberDefinition, statement);
            } else {
                expression2 = (Expression)memberDefinition.getValue();
            }
            if (expression2 == null) continue;
            long l = memberDefinition.getWhere();
            Expression expression3 = expression2 = expression2.copyInline(context);
            if (memberDefinition.isVariable()) {
                Expression expression4 = new ThisExpression(l, context);
                expression4 = new FieldExpression(l, expression4, memberDefinition);
                expression3 = new AssignExpression(l, expression4, expression2);
            }
            expression = expression == null ? expression3 : new CommaExpression(l, expression, expression3);
        }
        return expression;
    }

    @Override
    public void codeValue(Environment environment, Context context, Assembler assembler) {
        ClassDefinition classDefinition;
        UplevelReference uplevelReference;
        if (this.implementation != null) {
            throw new CompilerError("codeValue");
        }
        int n = 0;
        if (this.field.isStatic()) {
            if (this.right != null) {
                this.right.code(environment, context, assembler);
            }
        } else if (this.right == null) {
            assembler.add(this.where, 25, new Integer(0));
        } else if (this.right.op == 83) {
            this.right.codeValue(environment, context, assembler);
            if (idInit.equals(this.id) && (uplevelReference = (classDefinition = this.field.getClassDefinition()).getReferencesFrozen()) != null) {
                if (uplevelReference.isClientOuterField()) {
                    this.args[n++].codeValue(environment, context, assembler);
                }
                uplevelReference.codeArguments(environment, context, assembler, this.where, this.field);
            }
        } else {
            this.right.codeValue(environment, context, assembler);
        }
        while (n < this.args.length) {
            this.args[n].codeValue(environment, context, assembler);
            ++n;
        }
        if (this.field.isStatic()) {
            assembler.add(this.where, 184, this.field);
        } else if (this.field.isConstructor() || this.field.isPrivate() || this.isSuper) {
            assembler.add(this.where, 183, this.field);
        } else if (this.field.getClassDefinition().isInterface()) {
            assembler.add(this.where, 185, this.field);
        } else {
            assembler.add(this.where, 182, this.field);
        }
        if (this.right != null && this.right.op == 83 && idInit.equals(this.id) && (uplevelReference = (classDefinition = context.field.getClassDefinition()).getReferencesFrozen()) != null) {
            uplevelReference.codeInitialization(environment, context, assembler, this.where, this.field);
        }
    }

    @Override
    public Expression firstConstructor() {
        return this.id.equals(idInit) ? this : null;
    }

    @Override
    public void print(PrintStream printStream) {
        printStream.print("(" + opNames[this.op]);
        if (this.right != null) {
            printStream.print(" ");
            this.right.print(printStream);
        }
        printStream.print(" " + (this.id == null ? idInit : this.id));
        for (int i = 0; i < this.args.length; ++i) {
            printStream.print(" ");
            if (this.args[i] != null) {
                this.args[i].print(printStream);
                continue;
            }
            printStream.print("<null>");
        }
        printStream.print(")");
        if (this.implementation != null) {
            printStream.print("/IMPL=");
            this.implementation.print(printStream);
        }
    }
}

