/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package sun.tools.javac;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Vector;
import sun.tools.asm.Assembler;
import sun.tools.asm.ConstantPool;
import sun.tools.java.AmbiguousClass;
import sun.tools.java.ClassDeclaration;
import sun.tools.java.ClassDefinition;
import sun.tools.java.ClassFile;
import sun.tools.java.ClassNotFound;
import sun.tools.java.CompilerError;
import sun.tools.java.Constants;
import sun.tools.java.Environment;
import sun.tools.java.Identifier;
import sun.tools.java.IdentifierToken;
import sun.tools.java.Imports;
import sun.tools.java.MemberDefinition;
import sun.tools.java.Type;
import sun.tools.javac.CompilerMember;
import sun.tools.javac.SourceMember;
import sun.tools.tree.AssignExpression;
import sun.tools.tree.CatchStatement;
import sun.tools.tree.CompoundStatement;
import sun.tools.tree.Context;
import sun.tools.tree.Expression;
import sun.tools.tree.ExpressionStatement;
import sun.tools.tree.FieldExpression;
import sun.tools.tree.IdentifierExpression;
import sun.tools.tree.LocalMember;
import sun.tools.tree.MethodExpression;
import sun.tools.tree.NewInstanceExpression;
import sun.tools.tree.ReturnStatement;
import sun.tools.tree.Statement;
import sun.tools.tree.StringExpression;
import sun.tools.tree.SuperExpression;
import sun.tools.tree.ThisExpression;
import sun.tools.tree.ThrowStatement;
import sun.tools.tree.TryStatement;
import sun.tools.tree.TypeExpression;
import sun.tools.tree.UplevelReference;
import sun.tools.tree.Vset;

@Deprecated
public class SourceClass
extends ClassDefinition {
    Environment toplevelEnv;
    SourceMember defConstructor;
    ConstantPool tab = new ConstantPool();
    Hashtable deps = new Hashtable(11);
    LocalMember thisArg;
    long endPosition;
    private Type dummyArgumentType = null;
    private boolean sourceFileChecked = false;
    private boolean supersChecked = false;
    private boolean basicChecking = false;
    private boolean basicCheckDone = false;
    private boolean resolving = false;
    private boolean inlinedLocalClass = false;
    private static int[] classModifierBits = new int[]{1, 2, 4, 8, 16, 512, 1024, 32, 65536, 131072, 0x200000, 2048};
    private static String[] classModifierNames = new String[]{"PUBLIC", "PRIVATE", "PROTECTED", "STATIC", "FINAL", "INTERFACE", "ABSTRACT", "SUPER", "ANONYMOUS", "LOCAL", "STRICTFP", "STRICT"};
    private MemberDefinition lookup = null;
    private static Vector active = new Vector();

    public SourceClass(Environment environment, long l, ClassDeclaration classDeclaration, String string, int n, IdentifierToken identifierToken, IdentifierToken[] identifierTokenArray, SourceClass sourceClass, Identifier identifier) {
        super(environment.getSource(), l, classDeclaration, n, identifierToken, identifierTokenArray);
        Constants constants;
        Constants constants2;
        this.setOuterClass(sourceClass);
        this.toplevelEnv = environment;
        this.documentation = string;
        if (ClassDefinition.containsDeprecated(string)) {
            this.modifiers |= 0x40000;
        }
        if (this.isStatic() && sourceClass == null) {
            environment.error(l, "static.class", this);
            this.modifiers &= 0xFFFFFFF7;
        }
        if (this.isLocal() || sourceClass != null && !sourceClass.isTopLevel()) {
            if (this.isInterface()) {
                environment.error(l, "inner.interface");
            } else if (this.isStatic()) {
                environment.error(l, "static.inner.class", this);
                this.modifiers &= 0xFFFFFFF7;
                if (this.innerClassMember != null) {
                    this.innerClassMember.subModifiers(8);
                }
            }
        }
        if (this.isPrivate() && sourceClass == null) {
            environment.error(l, "private.class", this);
            this.modifiers &= 0xFFFFFFFD;
        }
        if (this.isProtected() && sourceClass == null) {
            environment.error(l, "protected.class", this);
            this.modifiers &= 0xFFFFFFFB;
        }
        if (!this.isTopLevel() && !this.isLocal()) {
            constants2 = sourceClass.getThisArgument();
            constants = this.getReference((LocalMember)constants2);
            this.setOuterMember(((UplevelReference)constants).getLocalField(environment));
        }
        if (identifier != null) {
            this.setLocalName(identifier);
        }
        if ((constants2 = this.getLocalName()) != idNull) {
            for (constants = sourceClass; constants != null; constants = ((ClassDefinition)constants).getOuterClass()) {
                Identifier identifier2 = ((ClassDefinition)constants).getLocalName();
                if (!constants2.equals(identifier2)) continue;
                environment.error(l, "inner.redefined", constants2);
            }
        }
    }

    public long getEndPosition() {
        return this.endPosition;
    }

    public void setEndPosition(long l) {
        this.endPosition = l;
    }

    public String getAbsoluteName() {
        String string = ((ClassFile)this.getSource()).getAbsoluteName();
        return string;
    }

    public Imports getImports() {
        return this.toplevelEnv.getImports();
    }

    public LocalMember getThisArgument() {
        if (this.thisArg == null) {
            this.thisArg = new LocalMember(this.where, this, 0, this.getType(), idThis);
        }
        return this.thisArg;
    }

    @Override
    public void addDependency(ClassDeclaration classDeclaration) {
        if (this.tab != null) {
            this.tab.put(classDeclaration);
        }
        if (this.toplevelEnv.print_dependencies() && classDeclaration != this.getClassDeclaration()) {
            this.deps.put(classDeclaration, classDeclaration);
        }
    }

    @Override
    public void addMember(Environment environment, MemberDefinition memberDefinition) {
        Object object;
        switch (memberDefinition.getModifiers() & 7) {
            case 0: 
            case 1: 
            case 2: 
            case 4: {
                break;
            }
            default: {
                environment.error(memberDefinition.getWhere(), "inconsistent.modifier", memberDefinition);
                if (memberDefinition.isPublic()) {
                    memberDefinition.subModifiers(6);
                    break;
                }
                memberDefinition.subModifiers(2);
            }
        }
        if (memberDefinition.isStatic() && !this.isTopLevel() && !memberDefinition.isSynthetic()) {
            if (memberDefinition.isMethod()) {
                environment.error(memberDefinition.getWhere(), "static.inner.method", memberDefinition, this);
                memberDefinition.subModifiers(8);
            } else if (memberDefinition.isVariable()) {
                if (!memberDefinition.isFinal() || memberDefinition.isBlankFinal()) {
                    environment.error(memberDefinition.getWhere(), "static.inner.field", memberDefinition.getName(), this);
                    memberDefinition.subModifiers(8);
                }
            } else {
                memberDefinition.subModifiers(8);
            }
        }
        if (memberDefinition.isMethod()) {
            if (memberDefinition.isConstructor()) {
                if (memberDefinition.getClassDefinition().isInterface()) {
                    environment.error(memberDefinition.getWhere(), "intf.constructor");
                    return;
                }
                if (memberDefinition.isNative() || memberDefinition.isAbstract() || memberDefinition.isStatic() || memberDefinition.isSynchronized() || memberDefinition.isFinal()) {
                    environment.error(memberDefinition.getWhere(), "constr.modifier", memberDefinition);
                    memberDefinition.subModifiers(1336);
                }
            } else if (memberDefinition.isInitializer() && memberDefinition.getClassDefinition().isInterface()) {
                environment.error(memberDefinition.getWhere(), "intf.initializer");
                return;
            }
            if (memberDefinition.getType().getReturnType().isVoidArray()) {
                environment.error(memberDefinition.getWhere(), "void.array");
            }
            if (memberDefinition.getClassDefinition().isInterface() && (memberDefinition.isStatic() || memberDefinition.isSynchronized() || memberDefinition.isNative() || memberDefinition.isFinal() || memberDefinition.isPrivate() || memberDefinition.isProtected())) {
                environment.error(memberDefinition.getWhere(), "intf.modifier.method", memberDefinition);
                memberDefinition.subModifiers(314);
            }
            if (memberDefinition.isTransient()) {
                environment.error(memberDefinition.getWhere(), "transient.meth", memberDefinition);
                memberDefinition.subModifiers(128);
            }
            if (memberDefinition.isVolatile()) {
                environment.error(memberDefinition.getWhere(), "volatile.meth", memberDefinition);
                memberDefinition.subModifiers(64);
            }
            if (memberDefinition.isAbstract()) {
                if (memberDefinition.isPrivate()) {
                    environment.error(memberDefinition.getWhere(), "abstract.private.modifier", memberDefinition);
                    memberDefinition.subModifiers(2);
                }
                if (memberDefinition.isStatic()) {
                    environment.error(memberDefinition.getWhere(), "abstract.static.modifier", memberDefinition);
                    memberDefinition.subModifiers(8);
                }
                if (memberDefinition.isFinal()) {
                    environment.error(memberDefinition.getWhere(), "abstract.final.modifier", memberDefinition);
                    memberDefinition.subModifiers(16);
                }
                if (memberDefinition.isNative()) {
                    environment.error(memberDefinition.getWhere(), "abstract.native.modifier", memberDefinition);
                    memberDefinition.subModifiers(256);
                }
                if (memberDefinition.isSynchronized()) {
                    environment.error(memberDefinition.getWhere(), "abstract.synchronized.modifier", memberDefinition);
                    memberDefinition.subModifiers(32);
                }
            }
            if (memberDefinition.isAbstract() || memberDefinition.isNative()) {
                if (memberDefinition.getValue() != null) {
                    environment.error(memberDefinition.getWhere(), "invalid.meth.body", memberDefinition);
                    memberDefinition.setValue(null);
                }
            } else if (memberDefinition.getValue() == null) {
                if (memberDefinition.isConstructor()) {
                    environment.error(memberDefinition.getWhere(), "no.constructor.body", memberDefinition);
                } else {
                    environment.error(memberDefinition.getWhere(), "no.meth.body", memberDefinition);
                }
                memberDefinition.addModifiers(1024);
            }
            if ((object = memberDefinition.getArguments()) != null) {
                int n = ((Vector)object).size();
                Type[] typeArray = memberDefinition.getType().getArgumentTypes();
                for (int i = 0; i < typeArray.length; ++i) {
                    Object object2 = ((Vector)object).elementAt(i);
                    long l = memberDefinition.getWhere();
                    if (object2 instanceof MemberDefinition) {
                        l = ((MemberDefinition)object2).getWhere();
                        object2 = ((MemberDefinition)object2).getName();
                    }
                    if (!typeArray[i].isType(11) && !typeArray[i].isVoidArray()) continue;
                    environment.error(l, "void.argument", object2);
                }
            }
        } else if (memberDefinition.isInnerClass()) {
            if (memberDefinition.isVolatile() || memberDefinition.isTransient() || memberDefinition.isNative() || memberDefinition.isSynchronized()) {
                environment.error(memberDefinition.getWhere(), "inner.modifier", memberDefinition);
                memberDefinition.subModifiers(480);
            }
            if (memberDefinition.getClassDefinition().isInterface() && (memberDefinition.isPrivate() || memberDefinition.isProtected())) {
                environment.error(memberDefinition.getWhere(), "intf.modifier.field", memberDefinition);
                memberDefinition.subModifiers(6);
                memberDefinition.addModifiers(1);
                object = memberDefinition.getInnerClass();
                ((ClassDefinition)object).subModifiers(6);
                ((ClassDefinition)object).addModifiers(1);
            }
        } else {
            if (memberDefinition.getType().isType(11) || memberDefinition.getType().isVoidArray()) {
                environment.error(memberDefinition.getWhere(), "void.inst.var", memberDefinition.getName());
                return;
            }
            if (memberDefinition.isSynchronized() || memberDefinition.isAbstract() || memberDefinition.isNative()) {
                environment.error(memberDefinition.getWhere(), "var.modifier", memberDefinition);
                memberDefinition.subModifiers(1312);
            }
            if (memberDefinition.isStrict()) {
                environment.error(memberDefinition.getWhere(), "var.floatmodifier", memberDefinition);
                memberDefinition.subModifiers(0x200000);
            }
            if (memberDefinition.isTransient() && this.isInterface()) {
                environment.error(memberDefinition.getWhere(), "transient.modifier", memberDefinition);
                memberDefinition.subModifiers(128);
            }
            if (memberDefinition.isVolatile() && (this.isInterface() || memberDefinition.isFinal())) {
                environment.error(memberDefinition.getWhere(), "volatile.modifier", memberDefinition);
                memberDefinition.subModifiers(64);
            }
            if (memberDefinition.isFinal() && memberDefinition.getValue() == null && this.isInterface()) {
                environment.error(memberDefinition.getWhere(), "initializer.needed", memberDefinition);
                memberDefinition.subModifiers(16);
            }
            if (memberDefinition.getClassDefinition().isInterface() && (memberDefinition.isPrivate() || memberDefinition.isProtected())) {
                environment.error(memberDefinition.getWhere(), "intf.modifier.field", memberDefinition);
                memberDefinition.subModifiers(6);
                memberDefinition.addModifiers(1);
            }
        }
        if (!memberDefinition.isInitializer()) {
            for (object = this.getFirstMatch(memberDefinition.getName()); object != null; object = ((MemberDefinition)object).getNextMatch()) {
                if (memberDefinition.isVariable() && ((MemberDefinition)object).isVariable()) {
                    environment.error(memberDefinition.getWhere(), "var.multidef", memberDefinition, object);
                    return;
                }
                if (!memberDefinition.isInnerClass() || !((MemberDefinition)object).isInnerClass() || memberDefinition.getInnerClass().isLocal() || ((MemberDefinition)object).getInnerClass().isLocal()) continue;
                environment.error(memberDefinition.getWhere(), "inner.class.multidef", memberDefinition);
                return;
            }
        }
        super.addMember(environment, memberDefinition);
    }

    public Environment setupEnv(Environment environment) {
        return new Environment(this.toplevelEnv, this);
    }

    @Override
    public boolean reportDeprecated(Environment environment) {
        return false;
    }

    @Override
    public void noteUsedBy(ClassDefinition classDefinition, long l, Environment environment) {
        super.noteUsedBy(classDefinition, l, environment);
        ClassDefinition classDefinition2 = this;
        while (classDefinition2.isInnerClass()) {
            classDefinition2 = classDefinition2.getOuterClass();
        }
        if (classDefinition2.isPublic()) {
            return;
        }
        while (classDefinition.isInnerClass()) {
            classDefinition = classDefinition.getOuterClass();
        }
        if (classDefinition2.getSource().equals(classDefinition.getSource())) {
            return;
        }
        ((SourceClass)classDefinition2).checkSourceFile(environment, l);
    }

    @Override
    public void check(Environment environment) throws ClassNotFound {
        environment.dtEnter("SourceClass.check: " + this.getName());
        if (this.isInsideLocal()) {
            environment.dtEvent("SourceClass.check: INSIDE LOCAL " + this.getOuterClass().getName());
            this.getOuterClass().check(environment);
        } else {
            if (this.isInnerClass()) {
                environment.dtEvent("SourceClass.check: INNER CLASS " + this.getOuterClass().getName());
                ((SourceClass)this.getOuterClass()).maybeCheck(environment);
            }
            Vset vset = new Vset();
            Context context = null;
            environment.dtEvent("SourceClass.check: CHECK INTERNAL " + this.getName());
            vset = this.checkInternal(this.setupEnv(environment), context, vset);
        }
        environment.dtExit("SourceClass.check: " + this.getName());
    }

    private void maybeCheck(Environment environment) throws ClassNotFound {
        environment.dtEvent("SourceClass.maybeCheck: " + this.getName());
        ClassDeclaration classDeclaration = this.getClassDeclaration();
        if (classDeclaration.getStatus() == 4) {
            classDeclaration.setDefinition(this, 5);
            this.check(environment);
        }
    }

    private Vset checkInternal(Environment environment, Context context, Vset vset) throws ClassNotFound {
        Constants constants;
        Identifier identifier = this.getClassDeclaration().getName();
        if (environment.verbose()) {
            environment.output("[checking class " + identifier + "]");
        }
        this.classContext = context;
        this.basicCheck(Context.newEnvironment(environment, context));
        ClassDeclaration classDeclaration = this.getSuperClass();
        if (classDeclaration != null) {
            long l = this.getWhere();
            l = IdentifierToken.getWhere(this.superClassId, l);
            environment.resolveExtendsByName(l, this, classDeclaration.getName());
        }
        for (int i = 0; i < this.interfaces.length; ++i) {
            constants = this.interfaces[i];
            long l = this.getWhere();
            if (this.interfaceIds != null && this.interfaceIds.length == this.interfaces.length) {
                l = IdentifierToken.getWhere(this.interfaceIds[i], l);
            }
            environment.resolveExtendsByName(l, this, ((ClassDeclaration)constants).getName());
        }
        if (!this.isInnerClass() && !this.isInsideLocal()) {
            Identifier identifier2 = identifier.getName();
            try {
                constants = this.toplevelEnv.getImports();
                Identifier identifier3 = ((Imports)constants).resolve(environment, identifier2);
                if (identifier3 != this.getName()) {
                    environment.error(this.where, "class.multidef.import", identifier2, identifier3);
                }
            } catch (AmbiguousClass ambiguousClass) {
                Identifier identifier4 = ambiguousClass.name1 != this.getName() ? ambiguousClass.name1 : ambiguousClass.name2;
                environment.error(this.where, "class.multidef.import", identifier2, identifier4);
            } catch (ClassNotFound classNotFound) {
                // empty catch block
            }
            if (this.isPublic()) {
                this.checkSourceFile(environment, this.getWhere());
            }
        }
        vset = this.checkMembers(environment, context, vset);
        return vset;
    }

    public void checkSourceFile(Environment environment, long l) {
        if (this.sourceFileChecked) {
            return;
        }
        this.sourceFileChecked = true;
        String string = this.getName().getName() + ".java";
        String string2 = ((ClassFile)this.getSource()).getName();
        if (!string2.equals(string)) {
            if (this.isPublic()) {
                environment.error(l, "public.class.file", this, string);
            } else {
                environment.error(l, "warn.package.class.file", this, string2, string);
            }
        }
    }

    @Override
    public ClassDeclaration getSuperClass(Environment environment) {
        environment.dtEnter("SourceClass.getSuperClass: " + this);
        if (this.superClass == null && this.superClassId != null && !this.supersChecked) {
            this.resolveTypeStructure(environment);
        }
        environment.dtExit("SourceClass.getSuperClass: " + this);
        return this.superClass;
    }

    private void checkSupers(Environment environment) throws ClassNotFound {
        Object object;
        this.supersCheckStarted = true;
        environment.dtEnter("SourceClass.checkSupers: " + this);
        if (this.isInterface()) {
            if (this.isFinal()) {
                Identifier identifier = this.getClassDeclaration().getName();
                environment.error(this.getWhere(), "final.intf", identifier);
            }
        } else if (this.getSuperClass(environment) != null) {
            long l = this.getWhere();
            l = IdentifierToken.getWhere(this.superClassId, l);
            try {
                ClassDefinition classDefinition = this.getSuperClass().getClassDefinition(environment);
                classDefinition.resolveTypeStructure(environment);
                if (!this.extendsCanAccess(environment, this.getSuperClass())) {
                    environment.error(l, "cant.access.class", this.getSuperClass());
                    this.superClass = null;
                } else if (classDefinition.isFinal()) {
                    environment.error(l, "super.is.final", this.getSuperClass());
                    this.superClass = null;
                } else if (classDefinition.isInterface()) {
                    environment.error(l, "super.is.intf", this.getSuperClass());
                    this.superClass = null;
                } else if (this.superClassOf(environment, this.getSuperClass())) {
                    environment.error(l, "cyclic.super");
                    this.superClass = null;
                } else {
                    classDefinition.noteUsedBy(this, l, environment);
                }
                if (this.superClass == null) {
                    classDefinition = null;
                }
                ClassDefinition classDefinition2 = classDefinition;
                while (true) {
                    if (this.enclosingClassOf(classDefinition2)) {
                        environment.error(l, "super.is.inner");
                        this.superClass = null;
                    }
                    object = classDefinition2.getSuperClass(environment);
                    if (object == null) break;
                    classDefinition2 = ((ClassDeclaration)object).getClassDefinition(environment);
                }
            } catch (ClassNotFound classNotFound) {
                try {
                    environment.resolve(classNotFound.name);
                } catch (AmbiguousClass ambiguousClass) {
                    environment.error(l, "ambig.class", ambiguousClass.name1, ambiguousClass.name2);
                    this.superClass = null;
                } catch (ClassNotFound classNotFound2) {
                    // empty catch block
                }
                environment.error(l, "super.not.found", classNotFound.name, this);
                this.superClass = null;
            }
        } else {
            if (this.isAnonymous()) {
                throw new CompilerError("anonymous super");
            }
            if (!this.getName().equals(idJavaLangObject)) {
                throw new CompilerError("unresolved super");
            }
        }
        this.supersChecked = true;
        for (int i = 0; i < this.interfaces.length; ++i) {
            block33: {
                ClassDeclaration classDeclaration = this.interfaces[i];
                long l = this.getWhere();
                if (this.interfaceIds != null && this.interfaceIds.length == this.interfaces.length) {
                    l = IdentifierToken.getWhere(this.interfaceIds[i], l);
                }
                try {
                    object = classDeclaration.getClassDefinition(environment);
                    ((ClassDefinition)object).resolveTypeStructure(environment);
                    if (!this.extendsCanAccess(environment, classDeclaration)) {
                        environment.error(l, "cant.access.class", classDeclaration);
                        break block33;
                    }
                    if (!classDeclaration.getClassDefinition(environment).isInterface()) {
                        environment.error(l, "not.intf", classDeclaration);
                        break block33;
                    }
                    if (this.isInterface() && this.implementedBy(environment, classDeclaration)) {
                        environment.error(l, "cyclic.intf", classDeclaration);
                        break block33;
                    }
                    ((ClassDefinition)object).noteUsedBy(this, l, environment);
                    continue;
                } catch (ClassNotFound classNotFound) {
                    try {
                        environment.resolve(classNotFound.name);
                    } catch (AmbiguousClass ambiguousClass) {
                        environment.error(l, "ambig.class", ambiguousClass.name1, ambiguousClass.name2);
                        this.superClass = null;
                        break block33;
                    } catch (ClassNotFound classNotFound3) {
                        // empty catch block
                    }
                    environment.error(l, "intf.not.found", classNotFound.name, this);
                    this.superClass = null;
                }
            }
            object = new ClassDeclaration[this.interfaces.length - 1];
            System.arraycopy(this.interfaces, 0, object, 0, i);
            System.arraycopy(this.interfaces, i + 1, object, i, ((Object)object).length - i);
            this.interfaces = object;
            --i;
        }
        environment.dtExit("SourceClass.checkSupers: " + this);
    }

    private Vset checkMembers(Environment environment, Context context, Vset vset) throws ClassNotFound {
        Constants constants;
        MemberDefinition memberDefinition;
        Constants constants2;
        Constants constants3;
        Object object;
        if (this.getError()) {
            return vset;
        }
        for (object = this.getFirstMember(); object != null; object = ((MemberDefinition)object).getNextMember()) {
            if (!((MemberDefinition)object).isInnerClass() || !((ClassDefinition)(constants3 = (SourceClass)((MemberDefinition)object).getInnerClass())).isMember()) continue;
            ((SourceClass)constants3).basicCheck(environment);
        }
        if (this.isFinal() && this.isAbstract()) {
            environment.error(this.where, "final.abstract", this.getName().getName());
        }
        if (!this.isInterface() && !this.isAbstract() && this.mustBeAbstract(environment)) {
            this.modifiers |= 0x400;
            object = this.getPermanentlyAbstractMethods();
            while (object.hasNext()) {
                constants3 = (MemberDefinition)object.next();
                environment.error(this.where, "abstract.class.cannot.override", this.getClassDeclaration(), constants3, ((MemberDefinition)constants3).getDefiningClassDeclaration());
            }
            object = this.getMethods(environment);
            while (object.hasNext()) {
                constants3 = (MemberDefinition)object.next();
                if (!((MemberDefinition)constants3).isAbstract()) continue;
                environment.error(this.where, "abstract.class", this.getClassDeclaration(), constants3, ((MemberDefinition)constants3).getDefiningClassDeclaration());
            }
        }
        object = new Context(context);
        constants3 = vset.copy();
        Vset vset2 = vset.copy();
        for (constants2 = this.getFirstMember(); constants2 != null; constants2 = ((MemberDefinition)constants2).getNextMember()) {
            if (!((MemberDefinition)constants2).isVariable() || !((MemberDefinition)constants2).isBlankFinal()) continue;
            int n = ((Context)object).declareFieldNumber((MemberDefinition)constants2);
            if (((MemberDefinition)constants2).isStatic()) {
                vset2 = vset2.addVarUnassigned(n);
                constants3 = ((Vset)constants3).addVar(n);
                continue;
            }
            constants3 = ((Vset)constants3).addVarUnassigned(n);
            vset2 = vset2.addVar(n);
        }
        constants2 = new Context((Context)object, this);
        LocalMember localMember = this.getThisArgument();
        int n = ((Context)constants2).declare(environment, localMember);
        constants3 = ((Vset)constants3).addVar(n);
        for (memberDefinition = this.getFirstMember(); memberDefinition != null; memberDefinition = memberDefinition.getNextMember()) {
            try {
                if (!memberDefinition.isVariable() && !memberDefinition.isInitializer()) continue;
                if (memberDefinition.isStatic()) {
                    vset2 = memberDefinition.check(environment, (Context)object, vset2);
                    continue;
                }
                constants3 = memberDefinition.check(environment, (Context)constants2, (Vset)constants3);
                continue;
            } catch (ClassNotFound classNotFound) {
                environment.error(memberDefinition.getWhere(), "class.not.found", classNotFound.name, this);
            }
        }
        this.checkBlankFinals(environment, (Context)object, vset2, true);
        for (memberDefinition = this.getFirstMember(); memberDefinition != null; memberDefinition = memberDefinition.getNextMember()) {
            try {
                if (memberDefinition.isConstructor()) {
                    constants = memberDefinition.check(environment, (Context)object, ((Vset)constants3).copy());
                    this.checkBlankFinals(environment, (Context)object, (Vset)constants, false);
                    continue;
                }
                constants = memberDefinition.check(environment, context, vset.copy());
                continue;
            } catch (ClassNotFound classNotFound) {
                environment.error(memberDefinition.getWhere(), "class.not.found", classNotFound.name, this);
            }
        }
        this.getClassDeclaration().setDefinition(this, 5);
        for (memberDefinition = this.getFirstMember(); memberDefinition != null; memberDefinition = memberDefinition.getNextMember()) {
            if (!memberDefinition.isInnerClass() || ((ClassDefinition)(constants = (SourceClass)memberDefinition.getInnerClass())).isInsideLocal()) continue;
            super.maybeCheck(environment);
        }
        return vset;
    }

    private void checkBlankFinals(Environment environment, Context context, Vset vset, boolean bl) {
        for (int i = 0; i < context.getVarNumber(); ++i) {
            MemberDefinition memberDefinition;
            if (vset.testVar(i) || (memberDefinition = context.getElement(i)) == null || !memberDefinition.isBlankFinal() || memberDefinition.isStatic() != bl || memberDefinition.getClassDefinition() != this) continue;
            environment.error(memberDefinition.getWhere(), "final.var.not.initialized", memberDefinition.getName());
        }
    }

    @Override
    protected void basicCheck(Environment environment) throws ClassNotFound {
        environment.dtEnter("SourceClass.basicCheck: " + this.getName());
        super.basicCheck(environment);
        if (this.basicChecking || this.basicCheckDone) {
            environment.dtExit("SourceClass.basicCheck: OK " + this.getName());
            return;
        }
        environment.dtEvent("SourceClass.basicCheck: CHECKING " + this.getName());
        this.basicChecking = true;
        environment = this.setupEnv(environment);
        Imports imports = environment.getImports();
        if (imports != null) {
            imports.resolve(environment);
        }
        this.resolveTypeStructure(environment);
        if (!this.isInterface() && !this.hasConstructor()) {
            CompoundStatement compoundStatement = new CompoundStatement(this.getWhere(), new Statement[0]);
            Type type = Type.tMethod(Type.tVoid);
            int n = this.getModifiers() & (this.isInnerClass() ? 5 : 1);
            environment.makeMemberDefinition(environment, this.getWhere(), this, null, n, type, idInit, null, null, compoundStatement);
        }
        if (doInheritanceChecks) {
            this.collectInheritedMethods(environment);
        }
        this.basicChecking = false;
        this.basicCheckDone = true;
        environment.dtExit("SourceClass.basicCheck: " + this.getName());
    }

    @Override
    protected void addMirandaMethods(Environment environment, Iterator iterator2) {
        while (iterator2.hasNext()) {
            MemberDefinition memberDefinition = (MemberDefinition)iterator2.next();
            this.addMember(memberDefinition);
        }
    }

    @Override
    public void resolveTypeStructure(Environment environment) {
        MemberDefinition memberDefinition;
        environment.dtEnter("SourceClass.resolveTypeStructure: " + this.getName());
        ClassDefinition classDefinition = this.getOuterClass();
        if (classDefinition != null && classDefinition instanceof SourceClass && !((SourceClass)classDefinition).resolved) {
            ((SourceClass)classDefinition).resolveTypeStructure(environment);
        }
        if (this.resolved || this.resolving) {
            environment.dtExit("SourceClass.resolveTypeStructure: OK " + this.getName());
            return;
        }
        this.resolving = true;
        environment.dtEvent("SourceClass.resolveTypeStructure: RESOLVING " + this.getName());
        environment = this.setupEnv(environment);
        this.resolveSupers(environment);
        try {
            this.checkSupers(environment);
        } catch (ClassNotFound classNotFound) {
            environment.error(this.where, "class.not.found", classNotFound.name, this);
        }
        for (memberDefinition = this.getFirstMember(); memberDefinition != null; memberDefinition = memberDefinition.getNextMember()) {
            if (!(memberDefinition instanceof SourceMember)) continue;
            ((SourceMember)memberDefinition).resolveTypeStructure(environment);
        }
        this.resolving = false;
        this.resolved = true;
        for (memberDefinition = this.getFirstMember(); memberDefinition != null; memberDefinition = memberDefinition.getNextMember()) {
            if (memberDefinition.isInitializer() || !memberDefinition.isMethod()) continue;
            MemberDefinition memberDefinition2 = memberDefinition;
            while ((memberDefinition2 = memberDefinition2.getNextMatch()) != null) {
                if (!memberDefinition2.isMethod()) continue;
                if (memberDefinition.getType().equals(memberDefinition2.getType())) {
                    environment.error(memberDefinition.getWhere(), "meth.multidef", memberDefinition);
                    continue;
                }
                if (!memberDefinition.getType().equalArguments(memberDefinition2.getType())) continue;
                environment.error(memberDefinition.getWhere(), "meth.redef.rettype", memberDefinition, memberDefinition2);
            }
        }
        environment.dtExit("SourceClass.resolveTypeStructure: " + this.getName());
    }

    protected void resolveSupers(Environment environment) {
        environment.dtEnter("SourceClass.resolveSupers: " + this);
        if (this.superClassId != null && this.superClass == null) {
            this.superClass = this.resolveSuper(environment, this.superClassId);
            if (this.superClass == this.getClassDeclaration() && this.getName().equals(idJavaLangObject)) {
                this.superClass = null;
                this.superClassId = null;
            }
        }
        if (this.interfaceIds != null && this.interfaces == null) {
            this.interfaces = new ClassDeclaration[this.interfaceIds.length];
            for (int i = 0; i < this.interfaces.length; ++i) {
                this.interfaces[i] = this.resolveSuper(environment, this.interfaceIds[i]);
                for (int j = 0; j < i; ++j) {
                    if (this.interfaces[i] != this.interfaces[j]) continue;
                    Identifier identifier = this.interfaceIds[i].getName();
                    long l = this.interfaceIds[j].getWhere();
                    environment.error(l, "intf.repeated", identifier);
                }
            }
        }
        environment.dtExit("SourceClass.resolveSupers: " + this);
    }

    private ClassDeclaration resolveSuper(Environment environment, IdentifierToken identifierToken) {
        Identifier identifier = identifierToken.getName();
        environment.dtEnter("SourceClass.resolveSuper: " + identifier);
        identifier = this.isInnerClass() ? this.outerClass.resolveName(environment, identifier) : environment.resolveName(identifier);
        ClassDeclaration classDeclaration = environment.getClassDeclaration(identifier);
        environment.dtExit("SourceClass.resolveSuper: " + identifier);
        return classDeclaration;
    }

    @Override
    public Vset checkLocalClass(Environment environment, Context context, Vset vset, ClassDefinition classDefinition, Expression[] expressionArray, Type[] typeArray) throws ClassNotFound {
        environment = this.setupEnv(environment);
        if (classDefinition != null != this.isAnonymous()) {
            throw new CompilerError("resolveAnonymousStructure");
        }
        if (this.isAnonymous()) {
            this.resolveAnonymousStructure(environment, classDefinition, expressionArray, typeArray);
        }
        vset = this.checkInternal(environment, context, vset);
        return vset;
    }

    @Override
    public void inlineLocalClass(Environment environment) {
        MemberDefinition memberDefinition;
        for (memberDefinition = this.getFirstMember(); memberDefinition != null; memberDefinition = memberDefinition.getNextMember()) {
            if ((memberDefinition.isVariable() || memberDefinition.isInitializer()) && !memberDefinition.isStatic()) continue;
            try {
                ((SourceMember)memberDefinition).inline(environment);
                continue;
            } catch (ClassNotFound classNotFound) {
                environment.error(memberDefinition.getWhere(), "class.not.found", classNotFound.name, this);
            }
        }
        if (this.getReferencesFrozen() != null && !this.inlinedLocalClass) {
            this.inlinedLocalClass = true;
            for (memberDefinition = this.getFirstMember(); memberDefinition != null; memberDefinition = memberDefinition.getNextMember()) {
                if (!memberDefinition.isConstructor()) continue;
                ((SourceMember)memberDefinition).addUplevelArguments();
            }
        }
    }

    public Vset checkInsideClass(Environment environment, Context context, Vset vset) throws ClassNotFound {
        if (!this.isInsideLocal() || this.isLocal()) {
            throw new CompilerError("checkInsideClass");
        }
        return this.checkInternal(environment, context, vset);
    }

    private void resolveAnonymousStructure(Environment environment, ClassDefinition classDefinition, Expression[] expressionArray, Type[] typeArray) throws ClassNotFound {
        int n;
        Object[] objectArray;
        environment.dtEvent("SourceClass.resolveAnonymousStructure: " + this + ", super " + classDefinition);
        if (classDefinition.isInterface()) {
            int n2 = this.interfaces == null ? 0 : this.interfaces.length;
            objectArray = new ClassDeclaration[1 + n2];
            if (n2 > 0) {
                System.arraycopy(this.interfaces, 0, objectArray, 1, n2);
                if (this.interfaceIds != null && this.interfaceIds.length == n2) {
                    IdentifierToken[] identifierTokenArray = new IdentifierToken[1 + n2];
                    System.arraycopy(this.interfaceIds, 0, identifierTokenArray, 1, n2);
                    identifierTokenArray[0] = new IdentifierToken(classDefinition.getName());
                }
            }
            objectArray[0] = classDefinition.getClassDeclaration();
            this.interfaces = objectArray;
            classDefinition = this.toplevelEnv.getClassDefinition(idJavaLangObject);
        }
        this.superClass = classDefinition.getClassDeclaration();
        if (this.hasConstructor()) {
            throw new CompilerError("anonymous constructor");
        }
        Type type = Type.tMethod(Type.tVoid, typeArray);
        objectArray = new IdentifierToken[typeArray.length];
        for (n = 0; n < objectArray.length; ++n) {
            objectArray[n] = new IdentifierToken(expressionArray[n].getWhere(), Identifier.lookup("$" + n));
        }
        n = classDefinition.isTopLevel() || classDefinition.isLocal() ? 0 : 1;
        Expression[] expressionArray2 = new Expression[-n + expressionArray.length];
        for (int i = n; i < expressionArray.length; ++i) {
            expressionArray2[-n + i] = new IdentifierExpression((IdentifierToken)objectArray[i]);
        }
        long l = this.getWhere();
        SuperExpression superExpression = n == 0 ? new SuperExpression(l) : new SuperExpression(l, new IdentifierExpression((IdentifierToken)objectArray[0]));
        MethodExpression methodExpression = new MethodExpression(l, (Expression)superExpression, idInit, expressionArray2);
        Statement[] statementArray = new Statement[]{new ExpressionStatement(l, methodExpression)};
        CompoundStatement compoundStatement = new CompoundStatement(l, statementArray);
        int n3 = 524288;
        environment.makeMemberDefinition(environment, l, this, null, n3, type, idInit, (IdentifierToken[])objectArray, null, compoundStatement);
    }

    static String classModifierString(int n) {
        String string = "";
        for (int i = 0; i < classModifierBits.length; ++i) {
            if ((n & classModifierBits[i]) == 0) continue;
            string = string + " " + classModifierNames[i];
            n &= ~classModifierBits[i];
        }
        if (n != 0) {
            string = string + " ILLEGAL:" + Integer.toHexString(n);
        }
        return string;
    }

    @Override
    public MemberDefinition getAccessMember(Environment environment, Context context, MemberDefinition memberDefinition, boolean bl) {
        return this.getAccessMember(environment, context, memberDefinition, false, bl);
    }

    @Override
    public MemberDefinition getUpdateMember(Environment environment, Context context, MemberDefinition memberDefinition, boolean bl) {
        if (!memberDefinition.isVariable()) {
            throw new CompilerError("method");
        }
        return this.getAccessMember(environment, context, memberDefinition, true, bl);
    }

    private MemberDefinition getAccessMember(Environment environment, Context context, MemberDefinition memberDefinition, boolean bl, boolean bl2) {
        int n;
        Expression[] expressionArray;
        Type[] typeArray;
        Constants constants;
        int n2;
        Object object;
        Object object2;
        Object object3;
        Object object4;
        Identifier identifier;
        MemberDefinition memberDefinition2;
        boolean bl3 = memberDefinition.isStatic();
        boolean bl4 = memberDefinition.isMethod();
        for (memberDefinition2 = this.getFirstMember(); memberDefinition2 != null; memberDefinition2 = memberDefinition2.getNextMember()) {
            if (memberDefinition2.getAccessMethodTarget() != memberDefinition) continue;
            if (bl4 && memberDefinition2.isSuperAccessMethod() == bl2) break;
            int n3 = memberDefinition2.getType().getArgumentTypes().length;
            if (n3 == (bl3 ? 0 : 1)) break;
        }
        if (memberDefinition2 != null) {
            if (!bl) {
                return memberDefinition2;
            }
            MemberDefinition memberDefinition3 = memberDefinition2.getAccessUpdateMember();
            if (memberDefinition3 != null) {
                return memberDefinition3;
            }
        } else if (bl) {
            memberDefinition2 = this.getAccessMember(environment, context, memberDefinition, false, bl2);
        }
        Type type = null;
        if (memberDefinition.isConstructor()) {
            identifier = idInit;
            object4 = (Type[])this.getTopClass();
            type = ((SourceClass)object4).dummyArgumentType;
            if (type == null) {
                object3 = new IdentifierToken(0L, idJavaLangObject);
                object2 = new IdentifierToken[]{};
                object = new IdentifierToken(0L, idNull);
                n2 = 589832;
                if (((ClassDefinition)object4).isInterface()) {
                    n2 |= 1;
                }
                constants = this.toplevelEnv.makeClassDefinition(this.toplevelEnv, 0L, (IdentifierToken)object, null, n2, (IdentifierToken)object3, (IdentifierToken[])object2, (ClassDefinition)object4);
                ((ClassDefinition)constants).getClassDeclaration().setDefinition((ClassDefinition)constants, 4);
                Expression[] expressionArray2 = new Expression[]{};
                typeArray = new Type[]{};
                try {
                    expressionArray = this.toplevelEnv.getClassDefinition(idJavaLangObject);
                    ((ClassDefinition)constants).checkLocalClass(this.toplevelEnv, null, new Vset(), (ClassDefinition)expressionArray, expressionArray2, typeArray);
                } catch (ClassNotFound classNotFound) {
                    // empty catch block
                }
                ((SourceClass)object4).dummyArgumentType = type = ((ClassDefinition)constants).getType();
            }
        } else {
            int n4 = 0;
            while (this.getFirstMatch(identifier = Identifier.lookup("access$" + n4)) != null) {
                ++n4;
            }
        }
        object3 = memberDefinition.getType();
        if (bl3) {
            if (!bl4) {
                if (!bl) {
                    object2 = new Type[]{};
                    object4 = object2;
                    object3 = Type.tMethod((Type)object3);
                } else {
                    object2 = new Type[]{object3};
                    object4 = object2;
                    object3 = Type.tMethod(Type.tVoid, (Type[])object4);
                }
            } else {
                object4 = ((Type)object3).getArgumentTypes();
            }
        } else {
            object2 = this.getType();
            if (!bl4) {
                if (!bl) {
                    object = new Type[]{object2};
                    object4 = object;
                    object3 = Type.tMethod((Type)object3, (Type[])object4);
                } else {
                    object = new Type[]{object2, object3};
                    object4 = object;
                    object3 = Type.tMethod(Type.tVoid, (Type[])object4);
                }
            } else {
                object = ((Type)object3).getArgumentTypes();
                n2 = ((Type[])object).length;
                if (memberDefinition.isConstructor()) {
                    int n5;
                    constants = ((SourceMember)memberDefinition).getOuterThisArg();
                    if (constants != null) {
                        if (object[0] != ((MemberDefinition)constants).getType()) {
                            throw new CompilerError("misplaced outer this");
                        }
                        object4 = new Type[n2];
                        object4[0] = type;
                        for (n5 = 1; n5 < n2; ++n5) {
                            object4[n5] = object[n5];
                        }
                    } else {
                        object4 = new Type[n2 + 1];
                        object4[0] = type;
                        for (n5 = 0; n5 < n2; ++n5) {
                            object4[n5 + 1] = object[n5];
                        }
                    }
                } else {
                    object4 = new Type[n2 + 1];
                    object4[0] = object2;
                    for (int i = 0; i < n2; ++i) {
                        object4[i + 1] = object[i];
                    }
                }
                object3 = Type.tMethod(((Type)object3).getReturnType(), (Type[])object4);
            }
        }
        int n6 = ((Type[])object4).length;
        long l = memberDefinition.getWhere();
        IdentifierToken[] identifierTokenArray = new IdentifierToken[n6];
        for (int i = 0; i < n6; ++i) {
            identifierTokenArray[i] = new IdentifierToken(l, Identifier.lookup("$" + i));
        }
        Object object5 = null;
        typeArray = null;
        expressionArray = null;
        if (bl3) {
            expressionArray = new Expression[n6];
            for (n = 0; n < n6; ++n) {
                expressionArray[n] = new IdentifierExpression(identifierTokenArray[n]);
            }
        } else {
            if (memberDefinition.isConstructor()) {
                typeArray = new ThisExpression(l);
                expressionArray = new Expression[n6 - 1];
                for (n = 1; n < n6; ++n) {
                    expressionArray[n - 1] = new IdentifierExpression(identifierTokenArray[n]);
                }
            } else {
                typeArray = new IdentifierExpression(identifierTokenArray[0]);
                expressionArray = new Expression[n6 - 1];
                for (n = 1; n < n6; ++n) {
                    expressionArray[n - 1] = new IdentifierExpression(identifierTokenArray[n]);
                }
            }
            object5 = typeArray;
        }
        if (!bl4) {
            object5 = new FieldExpression(l, (Expression)object5, memberDefinition);
            if (bl) {
                object5 = new AssignExpression(l, (Expression)object5, expressionArray[0]);
            }
        } else {
            object5 = new MethodExpression(l, (Expression)object5, memberDefinition, expressionArray, bl2);
        }
        Statement statement = ((Type)object3).getReturnType().isType(11) ? new ExpressionStatement(l, (Expression)object5) : new ReturnStatement(l, (Expression)object5);
        Statement[] statementArray = new Statement[]{statement};
        statement = new CompoundStatement(l, statementArray);
        int n7 = 524288;
        if (!memberDefinition.isConstructor()) {
            n7 |= 8;
        }
        SourceMember sourceMember = (SourceMember)environment.makeMemberDefinition(environment, l, this, null, n7, (Type)object3, identifier, identifierTokenArray, memberDefinition.getExceptionIds(), statement);
        sourceMember.setExceptions(memberDefinition.getExceptions(environment));
        sourceMember.setAccessMethodTarget(memberDefinition);
        if (bl) {
            memberDefinition2.setAccessUpdateMember(sourceMember);
        }
        sourceMember.setIsSuperAccessMethod(bl2);
        Context context2 = sourceMember.getClassDefinition().getClassContext();
        if (context2 != null) {
            try {
                sourceMember.check(environment, context2, new Vset());
            } catch (ClassNotFound classNotFound) {
                environment.error(l, "class.not.found", classNotFound.name, this);
            }
        }
        return sourceMember;
    }

    SourceClass findLookupContext() {
        SourceClass sourceClass;
        MemberDefinition memberDefinition;
        for (memberDefinition = this.getFirstMember(); memberDefinition != null; memberDefinition = memberDefinition.getNextMember()) {
            if (!memberDefinition.isInnerClass() || (sourceClass = (SourceClass)memberDefinition.getInnerClass()).isInterface()) continue;
            return sourceClass;
        }
        for (memberDefinition = this.getFirstMember(); memberDefinition != null; memberDefinition = memberDefinition.getNextMember()) {
            if (!memberDefinition.isInnerClass() || (sourceClass = ((SourceClass)memberDefinition.getInnerClass()).findLookupContext()) == null) continue;
            return sourceClass;
        }
        return null;
    }

    @Override
    public MemberDefinition getClassLiteralLookup(long l) {
        Object[] objectArray;
        Object object;
        if (this.lookup != null) {
            return this.lookup;
        }
        if (this.outerClass != null) {
            this.lookup = this.outerClass.getClassLiteralLookup(l);
            return this.lookup;
        }
        SourceClass sourceClass = this;
        boolean bl = false;
        if (this.isInterface() && (sourceClass = this.findLookupContext()) == null) {
            bl = true;
            object = new IdentifierToken(l, idJavaLangObject);
            objectArray = new IdentifierToken[]{};
            IdentifierToken identifierToken = new IdentifierToken(l, idNull);
            int n = 589833;
            sourceClass = (SourceClass)this.toplevelEnv.makeClassDefinition(this.toplevelEnv, l, identifierToken, null, n, (IdentifierToken)object, (IdentifierToken[])objectArray, this);
        }
        object = Identifier.lookup("class$");
        objectArray = new Type[]{Type.tString};
        long l2 = sourceClass.getWhere();
        IdentifierToken identifierToken = new IdentifierToken(l2, (Identifier)object);
        Expression expression = new IdentifierExpression(identifierToken);
        Expression[] expressionArray = new Expression[]{expression};
        Identifier identifier = Identifier.lookup("forName");
        expression = new MethodExpression(l2, (Expression)new TypeExpression(l2, Type.tClassDesc), identifier, expressionArray);
        Statement statement = new ReturnStatement(l2, expression);
        Identifier identifier2 = Identifier.lookup("java.lang.ClassNotFoundException");
        Identifier identifier3 = Identifier.lookup("java.lang.NoClassDefFoundError");
        Type type = Type.tClass(identifier2);
        Type type2 = Type.tClass(identifier3);
        Identifier identifier4 = Identifier.lookup("getMessage");
        expression = new IdentifierExpression(l2, identifier);
        expression = new MethodExpression(l2, expression, identifier4, new Expression[0]);
        Expression[] expressionArray2 = new Expression[]{expression};
        expression = new NewInstanceExpression(l2, new TypeExpression(l2, type2), expressionArray2);
        CatchStatement catchStatement = new CatchStatement(l2, (Expression)new TypeExpression(l2, type), new IdentifierToken(identifier), (Statement)new ThrowStatement(l2, expression));
        Statement[] statementArray = new Statement[]{catchStatement};
        statement = new TryStatement(l2, statement, statementArray);
        Type type3 = Type.tMethod(Type.tClassDesc, (Type[])objectArray);
        IdentifierToken[] identifierTokenArray = new IdentifierToken[]{identifierToken};
        this.lookup = this.toplevelEnv.makeMemberDefinition(this.toplevelEnv, l2, sourceClass, null, 524296, type3, (Identifier)object, identifierTokenArray, null, statement);
        if (bl) {
            if (sourceClass.getClassDeclaration().getStatus() == 5) {
                throw new CompilerError("duplicate check");
            }
            sourceClass.getClassDeclaration().setDefinition(sourceClass, 4);
            Expression[] expressionArray3 = new Expression[]{};
            Type[] typeArray = new Type[]{};
            try {
                ClassDefinition classDefinition = this.toplevelEnv.getClassDefinition(idJavaLangObject);
                ((ClassDefinition)sourceClass).checkLocalClass(this.toplevelEnv, null, new Vset(), classDefinition, expressionArray3, typeArray);
            } catch (ClassNotFound classNotFound) {
                // empty catch block
            }
        }
        return this.lookup;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void compile(OutputStream outputStream2) throws InterruptedException, IOException {
        Environment environment = this.toplevelEnv;
        Vector vector = active;
        synchronized (vector) {
            while (active.contains(this.getName())) {
                active.wait();
            }
            active.addElement(this.getName());
        }
        try {
            this.compileClass(environment, outputStream2);
        } catch (ClassNotFound classNotFound) {
            throw new CompilerError(classNotFound);
        } finally {
            Vector vector2 = active;
            synchronized (vector2) {
                active.removeElement(this.getName());
                active.notifyAll();
            }
        }
    }

    private static void assertModifiers(int n, int n2) {
        if ((n & n2) != n2) {
            throw new CompilerError("illegal class modifiers");
        }
    }

    protected void compileClass(Environment environment, OutputStream outputStream2) throws IOException, ClassNotFound {
        boolean identifier2;
        Object object;
        Object object2;
        Object object3;
        Object object4;
        int n2;
        Vector<Object> vector = new Vector<Object>();
        Vector<Object> vector2 = new Vector<Object>();
        Vector<ClassDefinition> vector3 = new Vector<ClassDefinition>();
        CompilerMember compilerMember = new CompilerMember(new MemberDefinition(this.getWhere(), this, 8, Type.tMethod(Type.tVoid), idClassInit, null, null), new Assembler());
        Context context = new Context((Context)null, compilerMember.field);
        ClassDefinition classDefinition = this;
        while (classDefinition.isInnerClass()) {
            vector3.addElement(classDefinition);
            classDefinition = classDefinition.getOuterClass();
        }
        int n3 = n2 = vector3.size();
        while (--n3 >= 0) {
            vector3.addElement((ClassDefinition)vector3.elementAt(n3));
        }
        n3 = n2;
        while (--n3 >= 0) {
            vector3.removeElementAt(n3);
        }
        n3 = this.isDeprecated() ? 1 : 0;
        boolean bl2 = this.isSynthetic();
        boolean bl3 = false;
        boolean bl4 = false;
        for (SourceMember sourceMember = (SourceMember)this.getFirstMember(); sourceMember != null; sourceMember = (SourceMember)sourceMember.getNextMember()) {
            n3 |= sourceMember.isDeprecated();
            bl2 |= sourceMember.isSynthetic();
            try {
                if (sourceMember.isMethod()) {
                    bl4 |= sourceMember.getExceptions(environment).length > 0;
                    if (sourceMember.isInitializer()) {
                        if (!sourceMember.isStatic()) continue;
                        sourceMember.code(environment, compilerMember.asm);
                        continue;
                    }
                    object4 = new CompilerMember(sourceMember, new Assembler());
                    sourceMember.code(environment, ((CompilerMember)object4).asm);
                    vector2.addElement(object4);
                    continue;
                }
                if (sourceMember.isInnerClass()) {
                    vector3.addElement(sourceMember.getInnerClass());
                    continue;
                }
                if (!sourceMember.isVariable()) continue;
                sourceMember.inline(environment);
                object4 = new CompilerMember(sourceMember, null);
                vector.addElement(object4);
                if (sourceMember.isStatic()) {
                    sourceMember.codeInit(environment, context, compilerMember.asm);
                }
                bl3 |= sourceMember.getInitialValue() != null;
                continue;
            } catch (CompilerError compilerError) {
                compilerError.printStackTrace();
                environment.error(sourceMember, 0L, "generic", sourceMember.getClassDeclaration() + ":" + sourceMember + "@" + compilerError.toString(), null, null);
            }
        }
        if (!compilerMember.asm.empty()) {
            compilerMember.asm.add(this.getWhere(), 177, true);
            vector2.addElement(compilerMember);
        }
        if (this.getNestError()) {
            return;
        }
        int n4 = 0;
        if (vector2.size() > 0) {
            this.tab.put("Code");
        }
        if (bl3) {
            this.tab.put("ConstantValue");
        }
        object4 = null;
        if (environment.debug_source()) {
            object4 = ((ClassFile)this.getSource()).getName();
            this.tab.put("SourceFile");
            this.tab.put(object4);
            ++n4;
        }
        if (bl4) {
            this.tab.put("Exceptions");
        }
        if (environment.debug_lines()) {
            this.tab.put("LineNumberTable");
        }
        if (n3 != 0) {
            this.tab.put("Deprecated");
            if (this.isDeprecated()) {
                ++n4;
            }
        }
        if (bl2) {
            this.tab.put("Synthetic");
            if (this.isSynthetic()) {
                ++n4;
            }
        }
        if (environment.coverage()) {
            n4 += 2;
            this.tab.put("AbsoluteSourcePath");
            this.tab.put("TimeStamp");
            this.tab.put("CoverageTable");
        }
        if (environment.debug_vars()) {
            this.tab.put("LocalVariableTable");
        }
        if (vector3.size() > 0) {
            this.tab.put("InnerClasses");
            ++n4;
        }
        String string = "";
        long l = 0L;
        if (environment.coverage()) {
            string = this.getAbsoluteName();
            l = System.currentTimeMillis();
            this.tab.put(string);
        }
        this.tab.put(this.getClassDeclaration());
        if (this.getSuperClass() != null) {
            this.tab.put(this.getSuperClass());
        }
        for (int i = 0; i < this.interfaces.length; ++i) {
            this.tab.put(this.interfaces[i]);
        }
        Object[] objectArray = new CompilerMember[vector2.size()];
        vector2.copyInto(objectArray);
        Arrays.sort(objectArray);
        for (int i = 0; i < vector2.size(); ++i) {
            vector2.setElementAt(objectArray[i], i);
        }
        Object object5 = vector2.elements();
        while (object5.hasMoreElements()) {
            object3 = (CompilerMember)object5.nextElement();
            try {
                ((CompilerMember)object3).asm.optimize(environment);
                ((CompilerMember)object3).asm.collect(environment, ((CompilerMember)object3).field, this.tab);
                this.tab.put(((CompilerMember)object3).name);
                this.tab.put(((CompilerMember)object3).sig);
                object2 = ((CompilerMember)object3).field.getExceptions(environment);
                for (int i = 0; i < ((ClassDeclaration[])object2).length; ++i) {
                    this.tab.put(object2[i]);
                }
            } catch (Exception exception) {
                exception.printStackTrace();
                environment.error(((CompilerMember)object3).field, -1L, "generic", ((CompilerMember)object3).field.getName() + "@" + exception.toString(), null, null);
                ((CompilerMember)object3).asm.listing(System.out);
            }
        }
        object5 = vector.elements();
        while (object5.hasMoreElements()) {
            object3 = (CompilerMember)object5.nextElement();
            this.tab.put(((CompilerMember)object3).name);
            this.tab.put(((CompilerMember)object3).sig);
            object2 = ((CompilerMember)object3).field.getInitialValue();
            if (object2 == null) continue;
            this.tab.put(object2 instanceof String ? new StringExpression(((CompilerMember)object3).field.getWhere(), (String)object2) : object2);
        }
        object5 = vector3.elements();
        while (object5.hasMoreElements()) {
            object3 = (ClassDefinition)object5.nextElement();
            this.tab.put(((ClassDefinition)object3).getClassDeclaration());
            if (!((ClassDefinition)object3).isLocal()) {
                object2 = ((ClassDefinition)object3).getOuterClass();
                this.tab.put(((ClassDefinition)object2).getClassDeclaration());
            }
            if ((object2 = ((ClassDefinition)object3).getLocalName()) == idNull) continue;
            this.tab.put(((Identifier)object2).toString());
        }
        object5 = new DataOutputStream(outputStream2);
        ((DataOutputStream)object5).writeInt(-889275714);
        ((DataOutputStream)object5).writeShort(this.toplevelEnv.getMinorVersion());
        ((DataOutputStream)object5).writeShort(this.toplevelEnv.getMajorVersion());
        this.tab.write(environment, (DataOutputStream)object5);
        int n5 = this.getModifiers() & 0x200611;
        if (this.isInterface()) {
            SourceClass.assertModifiers(n5, 1024);
        } else {
            n5 |= 0x20;
        }
        if (this.outerClass != null) {
            if (this.isProtected()) {
                n5 |= 1;
            }
            if (this.outerClass.isInterface()) {
                SourceClass.assertModifiers(n5, 1);
            }
        }
        ((DataOutputStream)object5).writeShort(n5);
        if (environment.dumpModifiers()) {
            object2 = this.getName();
            Identifier identifier = Identifier.lookup(((Identifier)object2).getQualifier(), ((Identifier)object2).getFlatName());
            System.out.println();
            System.out.println("CLASSFILE  " + identifier);
            System.out.println("---" + SourceClass.classModifierString(n5));
        }
        ((DataOutputStream)object5).writeShort(this.tab.index(this.getClassDeclaration()));
        ((DataOutputStream)object5).writeShort(this.getSuperClass() != null ? this.tab.index(this.getSuperClass()) : 0);
        ((DataOutputStream)object5).writeShort(this.interfaces.length);
        for (int i = 0; i < this.interfaces.length; ++i) {
            ((DataOutputStream)object5).writeShort(this.tab.index(this.interfaces[i]));
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(256);
        ByteArrayOutputStream byteArrayOutputStream2 = new ByteArrayOutputStream(256);
        DataOutputStream dataOutputStream = new DataOutputStream(byteArrayOutputStream);
        ((DataOutputStream)object5).writeShort(vector.size());
        Enumeration enumeration = vector.elements();
        while (enumeration.hasMoreElements()) {
            object = (CompilerMember)enumeration.nextElement();
            Object object6 = ((CompilerMember)object).field.getInitialValue();
            ((DataOutputStream)object5).writeShort(((CompilerMember)object).field.getModifiers() & 0xDF);
            ((DataOutputStream)object5).writeShort(this.tab.index(((CompilerMember)object).name));
            ((DataOutputStream)object5).writeShort(this.tab.index(((CompilerMember)object).sig));
            int n6 = object6 != null ? 1 : 0;
            boolean n = ((CompilerMember)object).field.isDeprecated();
            identifier2 = ((CompilerMember)object).field.isSynthetic();
            ((DataOutputStream)object5).writeShort(n6 += (n ? 1 : 0) + (identifier2 ? 1 : 0));
            if (object6 != null) {
                ((DataOutputStream)object5).writeShort(this.tab.index("ConstantValue"));
                ((DataOutputStream)object5).writeInt(2);
                ((DataOutputStream)object5).writeShort(this.tab.index(object6 instanceof String ? new StringExpression(((CompilerMember)object).field.getWhere(), (String)object6) : object6));
            }
            if (n) {
                ((DataOutputStream)object5).writeShort(this.tab.index("Deprecated"));
                ((DataOutputStream)object5).writeInt(0);
            }
            if (!identifier2) continue;
            ((DataOutputStream)object5).writeShort(this.tab.index("Synthetic"));
            ((DataOutputStream)object5).writeInt(0);
        }
        ((DataOutputStream)object5).writeShort(vector2.size());
        enumeration = vector2.elements();
        while (enumeration.hasMoreElements()) {
            int n;
            object = (CompilerMember)enumeration.nextElement();
            int n8 = ((CompilerMember)object).field.getModifiers() & 0x20053F;
            if ((n8 & 0x200000) != 0 || (n5 & 0x200000) != 0) {
                n8 |= 0x800;
            } else if (environment.strictdefault()) {
                n8 |= 0x800;
            }
            ((DataOutputStream)object5).writeShort(n8);
            ((DataOutputStream)object5).writeShort(this.tab.index(((CompilerMember)object).name));
            ((DataOutputStream)object5).writeShort(this.tab.index(((CompilerMember)object).sig));
            ClassDeclaration[] classDeclarationArray = ((CompilerMember)object).field.getExceptions(environment);
            int identifier = classDeclarationArray.length > 0 ? 1 : 0;
            identifier2 = ((CompilerMember)object).field.isDeprecated();
            boolean bl = ((CompilerMember)object).field.isSynthetic();
            identifier += (identifier2 ? 1 : 0) + (bl ? 1 : 0);
            if (!((CompilerMember)object).asm.empty()) {
                ((DataOutputStream)object5).writeShort(identifier + 1);
                ((CompilerMember)object).asm.write(environment, dataOutputStream, ((CompilerMember)object).field, this.tab);
                n = 0;
                if (environment.debug_lines()) {
                    ++n;
                }
                if (environment.coverage()) {
                    ++n;
                }
                if (environment.debug_vars()) {
                    ++n;
                }
                dataOutputStream.writeShort(n);
                if (environment.debug_lines()) {
                    ((CompilerMember)object).asm.writeLineNumberTable(environment, new DataOutputStream(byteArrayOutputStream2), this.tab);
                    dataOutputStream.writeShort(this.tab.index("LineNumberTable"));
                    dataOutputStream.writeInt(byteArrayOutputStream2.size());
                    byteArrayOutputStream2.writeTo(byteArrayOutputStream);
                    byteArrayOutputStream2.reset();
                }
                if (environment.coverage()) {
                    ((CompilerMember)object).asm.writeCoverageTable(environment, this, new DataOutputStream(byteArrayOutputStream2), this.tab, ((CompilerMember)object).field.getWhere());
                    dataOutputStream.writeShort(this.tab.index("CoverageTable"));
                    dataOutputStream.writeInt(byteArrayOutputStream2.size());
                    byteArrayOutputStream2.writeTo(byteArrayOutputStream);
                    byteArrayOutputStream2.reset();
                }
                if (environment.debug_vars()) {
                    ((CompilerMember)object).asm.writeLocalVariableTable(environment, ((CompilerMember)object).field, new DataOutputStream(byteArrayOutputStream2), this.tab);
                    dataOutputStream.writeShort(this.tab.index("LocalVariableTable"));
                    dataOutputStream.writeInt(byteArrayOutputStream2.size());
                    byteArrayOutputStream2.writeTo(byteArrayOutputStream);
                    byteArrayOutputStream2.reset();
                }
                ((DataOutputStream)object5).writeShort(this.tab.index("Code"));
                ((DataOutputStream)object5).writeInt(byteArrayOutputStream.size());
                byteArrayOutputStream.writeTo((OutputStream)object5);
                byteArrayOutputStream.reset();
            } else {
                if (environment.coverage() && (((CompilerMember)object).field.getModifiers() & 0x100) > 0) {
                    ((CompilerMember)object).asm.addNativeToJcovTab(environment, this);
                }
                ((DataOutputStream)object5).writeShort(identifier);
            }
            if (classDeclarationArray.length > 0) {
                ((DataOutputStream)object5).writeShort(this.tab.index("Exceptions"));
                ((DataOutputStream)object5).writeInt(2 + classDeclarationArray.length * 2);
                ((DataOutputStream)object5).writeShort(classDeclarationArray.length);
                for (n = 0; n < classDeclarationArray.length; ++n) {
                    ((DataOutputStream)object5).writeShort(this.tab.index(classDeclarationArray[n]));
                }
            }
            if (identifier2) {
                ((DataOutputStream)object5).writeShort(this.tab.index("Deprecated"));
                ((DataOutputStream)object5).writeInt(0);
            }
            if (!bl) continue;
            ((DataOutputStream)object5).writeShort(this.tab.index("Synthetic"));
            ((DataOutputStream)object5).writeInt(0);
        }
        ((DataOutputStream)object5).writeShort(n4);
        if (environment.debug_source()) {
            ((DataOutputStream)object5).writeShort(this.tab.index("SourceFile"));
            ((DataOutputStream)object5).writeInt(2);
            ((DataOutputStream)object5).writeShort(this.tab.index(object4));
        }
        if (this.isDeprecated()) {
            ((DataOutputStream)object5).writeShort(this.tab.index("Deprecated"));
            ((DataOutputStream)object5).writeInt(0);
        }
        if (this.isSynthetic()) {
            ((DataOutputStream)object5).writeShort(this.tab.index("Synthetic"));
            ((DataOutputStream)object5).writeInt(0);
        }
        if (environment.coverage()) {
            ((DataOutputStream)object5).writeShort(this.tab.index("AbsoluteSourcePath"));
            ((DataOutputStream)object5).writeInt(2);
            ((DataOutputStream)object5).writeShort(this.tab.index(string));
            ((DataOutputStream)object5).writeShort(this.tab.index("TimeStamp"));
            ((DataOutputStream)object5).writeInt(8);
            ((DataOutputStream)object5).writeLong(l);
        }
        if (vector3.size() > 0) {
            ((DataOutputStream)object5).writeShort(this.tab.index("InnerClasses"));
            ((DataOutputStream)object5).writeInt(2 + 8 * vector3.size());
            ((DataOutputStream)object5).writeShort(vector3.size());
            enumeration = vector3.elements();
            while (enumeration.hasMoreElements()) {
                Constants constants;
                object = (ClassDefinition)enumeration.nextElement();
                ((DataOutputStream)object5).writeShort(this.tab.index(((ClassDefinition)object).getClassDeclaration()));
                if (((ClassDefinition)object).isLocal() || ((ClassDefinition)object).isAnonymous()) {
                    ((DataOutputStream)object5).writeShort(0);
                } else {
                    constants = ((ClassDefinition)object).getOuterClass();
                    ((DataOutputStream)object5).writeShort(this.tab.index(((ClassDefinition)constants).getClassDeclaration()));
                }
                constants = ((ClassDefinition)object).getLocalName();
                if (constants == idNull) {
                    if (!((ClassDefinition)object).isAnonymous()) {
                        throw new CompilerError("compileClass(), anonymous");
                    }
                    ((DataOutputStream)object5).writeShort(0);
                } else {
                    ((DataOutputStream)object5).writeShort(this.tab.index(((Identifier)constants).toString()));
                }
                int n9 = ((ClassDefinition)object).getInnerClassMember().getModifiers() & 0xE1F;
                if (((ClassDefinition)object).isInterface()) {
                    SourceClass.assertModifiers(n9, 1032);
                }
                if (((ClassDefinition)object).getOuterClass().isInterface()) {
                    SourceClass.assertModifiers(n9 &= 0xFFFFFFF9, 9);
                }
                ((DataOutputStream)object5).writeShort(n9);
                if (!environment.dumpModifiers()) continue;
                Identifier identifier = ((ClassDefinition)object).getInnerClassMember().getName();
                Identifier identifier3 = Identifier.lookup(identifier.getQualifier(), identifier.getFlatName());
                System.out.println("INNERCLASS " + identifier3);
                System.out.println("---" + SourceClass.classModifierString(n9));
            }
        }
        ((DataOutputStream)object5).flush();
        this.tab = null;
        if (environment.covdata()) {
            enumeration = new Assembler();
            ((Assembler)((Object)enumeration)).GenVecJCov(environment, this, l);
        }
    }

    public void printClassDependencies(Environment environment) {
        if (this.toplevelEnv.print_dependencies()) {
            String string = ((ClassFile)this.getSource()).getAbsoluteName();
            String string2 = Type.mangleInnerType(this.getName()).toString();
            long l = this.getWhere() >> 32;
            long l2 = this.getEndPosition() >> 32;
            System.out.println("CLASS:" + string + "," + l + "," + l2 + "," + string2);
            Enumeration enumeration = this.deps.elements();
            while (enumeration.hasMoreElements()) {
                ClassDeclaration classDeclaration = (ClassDeclaration)enumeration.nextElement();
                String string3 = Type.mangleInnerType(classDeclaration.getName()).toString();
                environment.output("CLDEP:" + string2 + "," + string3);
            }
        }
    }
}

