/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.javac;

import java.io.PrintStream;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;
import sun.tools.asm.Assembler;
import sun.tools.java.ClassDeclaration;
import sun.tools.java.ClassDefinition;
import sun.tools.java.ClassNotFound;
import sun.tools.java.CompilerError;
import sun.tools.java.Constants;
import sun.tools.java.Environment;
import sun.tools.java.Identifier;
import sun.tools.java.IdentifierToken;
import sun.tools.java.MemberDefinition;
import sun.tools.java.Type;
import sun.tools.javac.SourceClass;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.ExpressionStatement;
import sun.tools.tree.LocalMember;
import sun.tools.tree.MethodExpression;
import sun.tools.tree.Node;
import sun.tools.tree.NullExpression;
import sun.tools.tree.Statement;
import sun.tools.tree.SuperExpression;
import sun.tools.tree.UplevelReference;
import sun.tools.tree.Vset;

@Deprecated
public class SourceMember
extends MemberDefinition
implements Constants {
    Vector args;
    MemberDefinition abstractSource;
    int status;
    static final int PARSED = 0;
    static final int CHECKING = 1;
    static final int CHECKED = 2;
    static final int INLINING = 3;
    static final int INLINED = 4;
    static final int ERROR = 5;
    LocalMember outerThisArg = null;
    public boolean resolved = false;

    @Override
    public Vector getArguments() {
        return this.args;
    }

    public SourceMember(long l, ClassDefinition classDefinition, String string, int n, Type type, Identifier identifier, Vector vector, IdentifierToken[] identifierTokenArray, Node node) {
        super(l, classDefinition, n, type, identifier, identifierTokenArray, node);
        this.documentation = string;
        this.args = vector;
        if (ClassDefinition.containsDeprecated(this.documentation)) {
            this.modifiers |= 0x40000;
        }
    }

    void createArgumentFields(Vector vector) {
        if (this.isMethod()) {
            this.args = new Vector();
            if (this.isConstructor() || !this.isStatic() && !this.isInitializer()) {
                this.args.addElement(((SourceClass)this.clazz).getThisArgument());
            }
            if (vector != null) {
                Enumeration enumeration = vector.elements();
                Type[] typeArray = this.getType().getArgumentTypes();
                for (int i = 0; i < typeArray.length; ++i) {
                    long l;
                    int n;
                    Identifier identifier;
                    Object e = enumeration.nextElement();
                    if (e instanceof LocalMember) {
                        this.args = vector;
                        return;
                    }
                    if (e instanceof Identifier) {
                        identifier = (Identifier)e;
                        n = 0;
                        l = this.getWhere();
                    } else {
                        IdentifierToken identifierToken = (IdentifierToken)e;
                        identifier = identifierToken.getName();
                        n = identifierToken.getModifiers();
                        l = identifierToken.getWhere();
                    }
                    this.args.addElement(new LocalMember(l, this.clazz, n, typeArray[i], identifier));
                }
            }
        }
    }

    public LocalMember getOuterThisArg() {
        return this.outerThisArg;
    }

    void addOuterThis() {
        LocalMember localMember;
        UplevelReference uplevelReference;
        for (uplevelReference = this.clazz.getReferences(); uplevelReference != null && !uplevelReference.isClientOuterField(); uplevelReference = uplevelReference.getNext()) {
        }
        if (uplevelReference == null) {
            return;
        }
        Type[] typeArray = this.type.getArgumentTypes();
        Type[] typeArray2 = new Type[typeArray.length + 1];
        this.outerThisArg = localMember = uplevelReference.getLocalArgument();
        this.args.insertElementAt(localMember, 1);
        typeArray2[0] = localMember.getType();
        for (int i = 0; i < typeArray.length; ++i) {
            typeArray2[i + 1] = typeArray[i];
        }
        this.type = Type.tMethod(this.type.getReturnType(), typeArray2);
    }

    void addUplevelArguments() {
        Type[] typeArray;
        Type[] typeArray2 = this.clazz.getReferences();
        this.clazz.getReferencesFrozen();
        int n = 0;
        for (typeArray = typeArray2; typeArray != null; typeArray = typeArray.getNext()) {
            if (typeArray.isClientOuterField()) continue;
            ++n;
        }
        if (n == 0) {
            return;
        }
        typeArray = this.type.getArgumentTypes();
        Type[] typeArray3 = new Type[typeArray.length + n];
        int n2 = 0;
        for (Object object = typeArray2; object != null; object = object.getNext()) {
            if (object.isClientOuterField()) continue;
            LocalMember localMember = object.getLocalArgument();
            this.args.insertElementAt(localMember, 1 + n2);
            typeArray3[n2] = localMember.getType();
            ++n2;
        }
        for (int i = 0; i < typeArray.length; ++i) {
            typeArray3[n2 + i] = typeArray[i];
        }
        this.type = Type.tMethod(this.type.getReturnType(), typeArray3);
    }

    public SourceMember(ClassDefinition classDefinition) {
        super(classDefinition);
    }

    public SourceMember(MemberDefinition memberDefinition, ClassDefinition classDefinition, Environment environment) {
        this(memberDefinition.getWhere(), classDefinition, memberDefinition.getDocumentation(), memberDefinition.getModifiers() | 0x400, memberDefinition.getType(), memberDefinition.getName(), null, memberDefinition.getExceptionIds(), null);
        this.args = memberDefinition.getArguments();
        this.abstractSource = memberDefinition;
        this.exp = memberDefinition.getExceptions(environment);
    }

    @Override
    public ClassDeclaration[] getExceptions(Environment environment) {
        if (!this.isMethod() || this.exp != null) {
            return this.exp;
        }
        if (this.expIds == null) {
            this.exp = new ClassDeclaration[0];
            return this.exp;
        }
        environment = ((SourceClass)this.getClassDefinition()).setupEnv(environment);
        this.exp = new ClassDeclaration[this.expIds.length];
        for (int i = 0; i < this.exp.length; ++i) {
            Identifier identifier = this.expIds[i].getName();
            Identifier identifier2 = this.getClassDefinition().resolveName(environment, identifier);
            this.exp[i] = environment.getClassDeclaration(identifier2);
        }
        return this.exp;
    }

    public void setExceptions(ClassDeclaration[] classDeclarationArray) {
        this.exp = classDeclarationArray;
    }

    @Override
    public void resolveTypeStructure(Environment environment) {
        environment.dtEnter("SourceMember.resolveTypeStructure: " + this);
        if (this.resolved) {
            environment.dtEvent("SourceMember.resolveTypeStructure: OK " + this);
            throw new CompilerError("multiple member type resolution");
        }
        environment.dtEvent("SourceMember.resolveTypeStructure: RESOLVING " + this);
        this.resolved = true;
        super.resolveTypeStructure(environment);
        if (this.isInnerClass()) {
            ClassDefinition classDefinition = this.getInnerClass();
            if (classDefinition instanceof SourceClass && !classDefinition.isLocal()) {
                ((SourceClass)classDefinition).resolveTypeStructure(environment);
            }
            this.type = this.innerClass.getType();
        } else {
            this.type = environment.resolveNames(this.getClassDefinition(), this.type, this.isSynthetic());
            this.getExceptions(environment);
            if (this.isMethod()) {
                Vector vector = this.args;
                this.args = null;
                this.createArgumentFields(vector);
                if (this.isConstructor()) {
                    this.addOuterThis();
                }
            }
        }
        environment.dtExit("SourceMember.resolveTypeStructure: " + this);
    }

    @Override
    public ClassDeclaration getDefiningClassDeclaration() {
        if (this.abstractSource == null) {
            return super.getDefiningClassDeclaration();
        }
        return this.abstractSource.getDefiningClassDeclaration();
    }

    @Override
    public boolean reportDeprecated(Environment environment) {
        return false;
    }

    @Override
    public void check(Environment environment) throws ClassNotFound {
        environment.dtEnter("SourceMember.check: " + this.getName() + ", status = " + this.status);
        if (this.status == 0) {
            if (this.isSynthetic() && this.getValue() == null) {
                this.status = 2;
                environment.dtExit("SourceMember.check: BREAKING CYCLE");
                return;
            }
            environment.dtEvent("SourceMember.check: CHECKING CLASS");
            this.clazz.check(environment);
            if (this.status == 0) {
                if (this.getClassDefinition().getError()) {
                    this.status = 5;
                } else {
                    environment.dtExit("SourceMember.check: CHECK FAILED");
                    throw new CompilerError("check failed");
                }
            }
        }
        environment.dtExit("SourceMember.check: DONE " + this.getName() + ", status = " + this.status);
    }

    @Override
    public Vset check(Environment environment, Context context, Vset vset) throws ClassNotFound {
        environment.dtEvent("SourceMember.check: MEMBER " + this.getName() + ", status = " + this.status);
        if (this.status == 0) {
            Object object;
            Object object2;
            Object object3;
            int n;
            Object object4;
            if (this.isInnerClass()) {
                ClassDefinition classDefinition = this.getInnerClass();
                if (classDefinition instanceof SourceClass && !classDefinition.isLocal() && classDefinition.isInsideLocal()) {
                    this.status = 1;
                    vset = ((SourceClass)classDefinition).checkInsideClass(environment, context, vset);
                }
                this.status = 2;
                return vset;
            }
            if (environment.dump()) {
                System.out.println("[check field " + this.getClassDeclaration().getName() + "." + this.getName() + "]");
                if (this.getValue() != null) {
                    this.getValue().print(System.out);
                    System.out.println();
                }
            }
            environment = new Environment(environment, this);
            environment.resolve(this.where, this.getClassDefinition(), this.getType());
            if (this.isMethod()) {
                ClassDeclaration classDeclaration = environment.getClassDeclaration(idJavaLangThrowable);
                object4 = this.getExceptions(environment);
                for (n = 0; n < ((ClassDeclaration[])object4).length; ++n) {
                    long l = this.getWhere();
                    if (this.expIds != null && n < this.expIds.length) {
                        l = IdentifierToken.getWhere(this.expIds[n], l);
                    }
                    try {
                        object3 = object4[n].getClassDefinition(environment);
                        environment.resolveByName(l, this.getClassDefinition(), ((ClassDefinition)object3).getName());
                    } catch (ClassNotFound classNotFound) {
                        environment.error(l, "class.not.found", classNotFound.name, "throws");
                        break;
                    }
                    ((ClassDefinition)object3).noteUsedBy(this.getClassDefinition(), l, environment);
                    if (!this.getClassDefinition().canAccess(environment, ((ClassDefinition)object3).getClassDeclaration())) {
                        environment.error(l, "cant.access.class", object3);
                        continue;
                    }
                    if (((ClassDefinition)object3).subClassOf(environment, classDeclaration)) continue;
                    environment.error(l, "throws.not.throwable", object3);
                }
            }
            this.status = 1;
            if (this.isMethod() && this.args != null) {
                int n2 = this.args.size();
                block3: for (int i = 0; i < n2; ++i) {
                    LocalMember localMember = (LocalMember)this.args.elementAt(i);
                    object3 = localMember.getName();
                    for (int j = i + 1; j < n2; ++j) {
                        object2 = (LocalMember)this.args.elementAt(j);
                        object = ((MemberDefinition)object2).getName();
                        if (!object3.equals(object)) continue;
                        environment.error(((MemberDefinition)object2).getWhere(), "duplicate.argument", object3);
                        break block3;
                    }
                }
            }
            if (this.getValue() != null) {
                context = new Context(context, this);
                if (this.isMethod()) {
                    Statement statement = (Statement)this.getValue();
                    object4 = this.args.elements();
                    while (object4.hasMoreElements()) {
                        LocalMember localMember = (LocalMember)object4.nextElement();
                        vset.addVar(context.declare(environment, localMember));
                    }
                    if (this.isConstructor()) {
                        vset.clearVar(context.getThisNumber());
                        object4 = statement.firstConstructor();
                        if (object4 == null && this.getClassDefinition().getSuperClass() != null) {
                            object4 = this.getDefaultSuperCall(environment);
                            ExpressionStatement expressionStatement = new ExpressionStatement(this.where, (Expression)object4);
                            statement = Statement.insertStatement(expressionStatement, statement);
                            this.setValue(statement);
                        }
                    }
                    n = ((Object)(object4 = this.getExceptions(environment))).length > 3 ? 17 : 7;
                    object3 = new Hashtable(n);
                    vset = statement.checkMethod(environment, context, vset, (Hashtable)object3);
                    ClassDeclaration classDeclaration = environment.getClassDeclaration(idJavaLangError);
                    object2 = environment.getClassDeclaration(idJavaLangRuntimeException);
                    object = ((Hashtable)object3).keys();
                    while (object.hasMoreElements()) {
                        ClassDeclaration classDeclaration2 = (ClassDeclaration)object.nextElement();
                        ClassDefinition classDefinition = classDeclaration2.getClassDefinition(environment);
                        if (classDefinition.subClassOf(environment, classDeclaration) || classDefinition.subClassOf(environment, (ClassDeclaration)object2)) continue;
                        boolean bl = false;
                        if (!this.isInitializer()) {
                            for (int i = 0; i < ((Object)object4).length; ++i) {
                                if (!classDefinition.subClassOf(environment, (ClassDeclaration)object4[i])) continue;
                                bl = true;
                            }
                        }
                        if (bl) continue;
                        Node node = (Node)((Hashtable)object3).get(classDeclaration2);
                        long l = node.getWhere();
                        String string = this.isConstructor() ? (l == this.getClassDefinition().getWhere() ? "def.constructor.exception" : "constructor.exception") : (this.isInitializer() ? "initializer.exception" : "uncaught.exception");
                        environment.error(l, string, classDeclaration2.getName());
                    }
                } else {
                    Hashtable hashtable = new Hashtable(3);
                    object4 = (Expression)this.getValue();
                    vset = ((Expression)object4).checkInitializer(environment, context, vset, this.getType(), hashtable);
                    this.setValue(((Node)object4).convert(environment, context, this.getType(), (Expression)object4));
                    if (this.isStatic() && this.isFinal() && !this.clazz.isTopLevel() && !((Expression)this.getValue()).isConstant()) {
                        environment.error(this.where, "static.inner.field", this.getName(), this);
                        this.setValue(null);
                    }
                    ClassDeclaration classDeclaration = environment.getClassDeclaration(idJavaLangThrowable);
                    object3 = environment.getClassDeclaration(idJavaLangError);
                    ClassDeclaration classDeclaration3 = environment.getClassDeclaration(idJavaLangRuntimeException);
                    object2 = hashtable.keys();
                    while (object2.hasMoreElements()) {
                        object = (ClassDeclaration)object2.nextElement();
                        ClassDefinition classDefinition = ((ClassDeclaration)object).getClassDefinition(environment);
                        if (classDefinition.subClassOf(environment, (ClassDeclaration)object3) || classDefinition.subClassOf(environment, classDeclaration3) || !classDefinition.subClassOf(environment, classDeclaration)) continue;
                        Node node = (Node)hashtable.get(object);
                        environment.error(node.getWhere(), "initializer.exception", ((ClassDeclaration)object).getName());
                    }
                }
                if (environment.dump()) {
                    this.getValue().print(System.out);
                    System.out.println();
                }
            }
            int n3 = this.status = this.getClassDefinition().getError() ? 5 : 2;
        }
        if (this.isInitializer() && vset.isDeadEnd()) {
            environment.error(this.where, "init.no.normal.completion");
            vset = vset.clearDeadEnd();
        }
        return vset;
    }

    private Expression getDefaultSuperCall(Environment environment) {
        SuperExpression superExpression = null;
        ClassDefinition classDefinition = this.getClassDefinition().getSuperClass().getClassDefinition();
        ClassDefinition classDefinition2 = classDefinition == null ? null : (classDefinition.isTopLevel() ? null : classDefinition.getOuterClass());
        ClassDefinition classDefinition3 = this.getClassDefinition();
        if (classDefinition2 != null && !Context.outerLinkExists(environment, classDefinition2, classDefinition3)) {
            superExpression = new SuperExpression(this.where, new NullExpression(this.where));
            environment.error(this.where, "no.default.outer.arg", classDefinition2, this.getClassDefinition());
        }
        if (superExpression == null) {
            superExpression = new SuperExpression(this.where);
        }
        return new MethodExpression(this.where, (Expression)superExpression, idInit, new Expression[0]);
    }

    void inline(Environment environment) throws ClassNotFound {
        switch (this.status) {
            case 0: {
                this.check(environment);
                this.inline(environment);
                break;
            }
            case 2: {
                if (environment.dump()) {
                    System.out.println("[inline field " + this.getClassDeclaration().getName() + "." + this.getName() + "]");
                }
                this.status = 3;
                environment = new Environment(environment, this);
                if (this.isMethod()) {
                    if (!this.isNative() && !this.isAbstract()) {
                        Statement statement = (Statement)this.getValue();
                        Context context = new Context((Context)null, this);
                        Enumeration enumeration = this.args.elements();
                        while (enumeration.hasMoreElements()) {
                            LocalMember localMember = (LocalMember)enumeration.nextElement();
                            context.declare(environment, localMember);
                        }
                        this.setValue(statement.inline(environment, context));
                    }
                } else {
                    if (this.isInnerClass()) {
                        ClassDefinition classDefinition = this.getInnerClass();
                        if (classDefinition instanceof SourceClass && !classDefinition.isLocal() && classDefinition.isInsideLocal()) {
                            this.status = 3;
                            ((SourceClass)classDefinition).inlineLocalClass(environment);
                        }
                        this.status = 4;
                        break;
                    }
                    if (this.getValue() != null) {
                        Context context = new Context((Context)null, this);
                        if (!this.isStatic()) {
                            Context context2 = new Context(context, this);
                            LocalMember localMember = ((SourceClass)this.clazz).getThisArgument();
                            context2.declare(environment, localMember);
                            this.setValue(((Expression)this.getValue()).inlineValue(environment, context2));
                        } else {
                            this.setValue(((Expression)this.getValue()).inlineValue(environment, context));
                        }
                    }
                }
                if (environment.dump()) {
                    System.out.println("[inlined field " + this.getClassDeclaration().getName() + "." + this.getName() + "]");
                    if (this.getValue() != null) {
                        this.getValue().print(System.out);
                        System.out.println();
                    } else {
                        System.out.println("<empty>");
                    }
                }
                this.status = 4;
            }
        }
    }

    @Override
    public Node getValue(Environment environment) throws ClassNotFound {
        Node node = this.getValue();
        if (node != null && this.status != 4) {
            environment = ((SourceClass)this.clazz).setupEnv(environment);
            this.inline(environment);
            node = this.status == 4 ? this.getValue() : null;
        }
        return node;
    }

    @Override
    public boolean isInlineable(Environment environment, boolean bl) throws ClassNotFound {
        if (super.isInlineable(environment, bl)) {
            this.getValue(environment);
            return this.status == 4 && !this.getClassDefinition().getError();
        }
        return false;
    }

    @Override
    public Object getInitialValue() {
        if (this.isMethod() || this.getValue() == null || !this.isFinal() || this.status != 4) {
            return null;
        }
        return ((Expression)this.getValue()).getValue();
    }

    @Override
    public void code(Environment environment, Assembler assembler) throws ClassNotFound {
        switch (this.status) {
            case 0: {
                this.check(environment);
                this.code(environment, assembler);
                return;
            }
            case 2: {
                this.inline(environment);
                this.code(environment, assembler);
                return;
            }
            case 4: {
                if (environment.dump()) {
                    System.out.println("[code field " + this.getClassDeclaration().getName() + "." + this.getName() + "]");
                }
                if (this.isMethod() && !this.isNative() && !this.isAbstract()) {
                    environment = new Environment(environment, this);
                    Context context = new Context((Context)null, this);
                    Statement statement = (Statement)this.getValue();
                    Enumeration enumeration = this.args.elements();
                    while (enumeration.hasMoreElements()) {
                        LocalMember localMember = (LocalMember)enumeration.nextElement();
                        context.declare(environment, localMember);
                    }
                    if (statement != null) {
                        statement.code(environment, context, assembler);
                    }
                    if (this.getType().getReturnType().isType(11) && !this.isInitializer()) {
                        assembler.add(this.getWhere(), 177, true);
                    }
                }
                return;
            }
        }
    }

    @Override
    public void codeInit(Environment environment, Context context, Assembler assembler) throws ClassNotFound {
        if (this.isMethod()) {
            return;
        }
        switch (this.status) {
            case 0: {
                this.check(environment);
                this.codeInit(environment, context, assembler);
                return;
            }
            case 2: {
                this.inline(environment);
                this.codeInit(environment, context, assembler);
                return;
            }
            case 4: {
                if (environment.dump()) {
                    System.out.println("[code initializer  " + this.getClassDeclaration().getName() + "." + this.getName() + "]");
                }
                if (this.getValue() != null) {
                    Expression expression = (Expression)this.getValue();
                    if (this.isStatic()) {
                        if (this.getInitialValue() == null) {
                            expression.codeValue(environment, context, assembler);
                            assembler.add(this.getWhere(), 179, this);
                        }
                    } else {
                        assembler.add(this.getWhere(), 25, new Integer(0));
                        expression.codeValue(environment, context, assembler);
                        assembler.add(this.getWhere(), 181, this);
                    }
                }
                return;
            }
        }
    }

    @Override
    public void print(PrintStream printStream) {
        super.print(printStream);
        if (this.getValue() != null) {
            this.getValue().print(printStream);
            printStream.println();
        }
    }
}

