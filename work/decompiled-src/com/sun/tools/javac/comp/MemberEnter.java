/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.comp;

import com.sun.tools.javac.code.AnnoConstruct;
import com.sun.tools.javac.code.Attribute;
import com.sun.tools.javac.code.DeferredLintHandler;
import com.sun.tools.javac.code.Kinds;
import com.sun.tools.javac.code.Lint;
import com.sun.tools.javac.code.Scope;
import com.sun.tools.javac.code.Source;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.code.Symtab;
import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.code.TypeAnnotations;
import com.sun.tools.javac.code.TypeTag;
import com.sun.tools.javac.code.Types;
import com.sun.tools.javac.comp.Annotate;
import com.sun.tools.javac.comp.Attr;
import com.sun.tools.javac.comp.AttrContext;
import com.sun.tools.javac.comp.AttrContextEnv;
import com.sun.tools.javac.comp.Check;
import com.sun.tools.javac.comp.Enter;
import com.sun.tools.javac.comp.Env;
import com.sun.tools.javac.comp.Todo;
import com.sun.tools.javac.comp.TypeEnvs;
import com.sun.tools.javac.jvm.ClassReader;
import com.sun.tools.javac.jvm.Target;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.tree.TreeInfo;
import com.sun.tools.javac.tree.TreeMaker;
import com.sun.tools.javac.tree.TreeScanner;
import com.sun.tools.javac.util.Assert;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.FatalError;
import com.sun.tools.javac.util.JCDiagnostic;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.ListBuffer;
import com.sun.tools.javac.util.Log;
import com.sun.tools.javac.util.Name;
import com.sun.tools.javac.util.Names;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Set;
import javax.tools.JavaFileObject;

public class MemberEnter
extends JCTree.Visitor
implements Symbol.Completer {
    protected static final Context.Key<MemberEnter> memberEnterKey = new Context.Key();
    static final boolean checkClash = true;
    private final Names names;
    private final Enter enter;
    private final Log log;
    private final Check chk;
    private final Attr attr;
    private final Symtab syms;
    private final TreeMaker make;
    private final ClassReader reader;
    private final Todo todo;
    private final Annotate annotate;
    private final TypeAnnotations typeAnnotations;
    private final Types types;
    private final JCDiagnostic.Factory diags;
    private final Source source;
    private final Target target;
    private final DeferredLintHandler deferredLintHandler;
    private final Lint lint;
    private final TypeEnvs typeEnvs;
    boolean allowTypeAnnos;
    boolean allowRepeatedAnnos;
    ListBuffer<Env<AttrContext>> halfcompleted = new ListBuffer();
    boolean isFirst = true;
    boolean completionEnabled = true;
    protected Env<AttrContext> env;

    public static MemberEnter instance(Context context) {
        MemberEnter memberEnter = context.get(memberEnterKey);
        if (memberEnter == null) {
            memberEnter = new MemberEnter(context);
        }
        return memberEnter;
    }

    protected MemberEnter(Context context) {
        context.put(memberEnterKey, this);
        this.names = Names.instance(context);
        this.enter = Enter.instance(context);
        this.log = Log.instance(context);
        this.chk = Check.instance(context);
        this.attr = Attr.instance(context);
        this.syms = Symtab.instance(context);
        this.make = TreeMaker.instance(context);
        this.reader = ClassReader.instance(context);
        this.todo = Todo.instance(context);
        this.annotate = Annotate.instance(context);
        this.typeAnnotations = TypeAnnotations.instance(context);
        this.types = Types.instance(context);
        this.diags = JCDiagnostic.Factory.instance(context);
        this.source = Source.instance(context);
        this.target = Target.instance(context);
        this.deferredLintHandler = DeferredLintHandler.instance(context);
        this.lint = Lint.instance(context);
        this.typeEnvs = TypeEnvs.instance(context);
        this.allowTypeAnnos = this.source.allowTypeAnnotations();
        this.allowRepeatedAnnos = this.source.allowRepeatedAnnotations();
    }

    private void importAll(int n, Symbol.TypeSymbol typeSymbol, Env<AttrContext> env) {
        if (typeSymbol.kind == 1 && typeSymbol.members().elems == null && !typeSymbol.exists()) {
            if (((Symbol.PackageSymbol)typeSymbol).fullname.equals(this.names.java_lang)) {
                JCDiagnostic jCDiagnostic = this.diags.fragment("fatal.err.no.java.lang", new Object[0]);
                throw new FatalError(jCDiagnostic);
            }
            this.log.error(JCDiagnostic.DiagnosticFlag.RESOLVE_ERROR, n, "doesnt.exist", typeSymbol);
        }
        env.toplevel.starImportScope.importAll(typeSymbol.members());
    }

    private void importStaticAll(int n, final Symbol.TypeSymbol typeSymbol, Env<AttrContext> env) {
        final JavaFileObject javaFileObject = env.toplevel.sourcefile;
        final Scope.StarImportScope starImportScope = env.toplevel.starImportScope;
        final Symbol.PackageSymbol packageSymbol = env.toplevel.packge;
        final Symbol.TypeSymbol typeSymbol2 = typeSymbol;
        new Object(){
            Set<Symbol> processed = new HashSet<Symbol>();

            /*
             * WARNING - void declaration
             */
            void importFrom(Symbol.TypeSymbol typeSymbol) {
                void var3_5;
                if (typeSymbol == null || !this.processed.add(typeSymbol)) {
                    return;
                }
                this.importFrom(((MemberEnter)MemberEnter.this).types.supertype((Type)typeSymbol.type).tsym);
                for (Type object2 : MemberEnter.this.types.interfaces(typeSymbol.type)) {
                    this.importFrom(object2.tsym);
                }
                Scope scope = typeSymbol.members();
                Scope.Entry entry = scope.elems;
                while (var3_5 != null) {
                    Symbol symbol = var3_5.sym;
                    if (symbol.kind == 2 && (symbol.flags() & 8L) != 0L && MemberEnter.this.staticImportAccessible(symbol, packageSymbol) && symbol.isMemberOf(typeSymbol2, MemberEnter.this.types) && !starImportScope.includes(symbol)) {
                        starImportScope.enter(symbol, scope, typeSymbol2.members(), true);
                    }
                    Scope.Entry entry2 = var3_5.sibling;
                }
            }
        }.importFrom(typeSymbol);
        this.annotate.earlier(new Annotate.Worker(){
            Set<Symbol> processed = new HashSet<Symbol>();

            @Override
            public String toString() {
                return "import static " + typeSymbol + ".* in " + javaFileObject;
            }

            /*
             * WARNING - void declaration
             */
            void importFrom(Symbol.TypeSymbol typeSymbol3) {
                void var3_5;
                if (typeSymbol3 == null || !this.processed.add(typeSymbol3)) {
                    return;
                }
                this.importFrom(((MemberEnter)MemberEnter.this).types.supertype((Type)typeSymbol3.type).tsym);
                for (Type object2 : MemberEnter.this.types.interfaces(typeSymbol3.type)) {
                    this.importFrom(object2.tsym);
                }
                Scope scope = typeSymbol3.members();
                Scope.Entry entry = scope.elems;
                while (var3_5 != null) {
                    Symbol symbol = var3_5.sym;
                    if (symbol.isStatic() && symbol.kind != 2 && MemberEnter.this.staticImportAccessible(symbol, packageSymbol) && !starImportScope.includes(symbol) && symbol.isMemberOf(typeSymbol2, MemberEnter.this.types)) {
                        starImportScope.enter(symbol, scope, typeSymbol2.members(), true);
                    }
                    Scope.Entry entry2 = var3_5.sibling;
                }
            }

            @Override
            public void run() {
                this.importFrom(typeSymbol);
            }
        });
    }

    boolean staticImportAccessible(Symbol symbol, Symbol.PackageSymbol packageSymbol) {
        int n = (int)(symbol.flags() & 7L);
        switch (n) {
            default: {
                return true;
            }
            case 2: {
                return false;
            }
            case 0: 
            case 4: 
        }
        return symbol.packge() == packageSymbol;
    }

    private void importNamedStatic(final JCDiagnostic.DiagnosticPosition diagnosticPosition, final Symbol.TypeSymbol typeSymbol, final Name name, final Env<AttrContext> env) {
        if (typeSymbol.kind != 2) {
            this.log.error(JCDiagnostic.DiagnosticFlag.RECOVERABLE, diagnosticPosition, "static.imp.only.classes.and.interfaces", new Object[0]);
            return;
        }
        final Scope.ImportScope importScope = env.toplevel.namedImportScope;
        final Symbol.PackageSymbol packageSymbol = env.toplevel.packge;
        final Symbol.TypeSymbol typeSymbol2 = typeSymbol;
        new Object(){
            Set<Symbol> processed = new HashSet<Symbol>();

            void importFrom(Symbol.TypeSymbol typeSymbol) {
                if (typeSymbol == null || !this.processed.add(typeSymbol)) {
                    return;
                }
                this.importFrom(((MemberEnter)MemberEnter.this).types.supertype((Type)typeSymbol.type).tsym);
                for (Type annoConstruct : MemberEnter.this.types.interfaces(typeSymbol.type)) {
                    this.importFrom(annoConstruct.tsym);
                }
                Object object = typeSymbol.members().lookup(name);
                while (((Scope.Entry)object).scope != null) {
                    Symbol symbol = ((Scope.Entry)object).sym;
                    if (symbol.isStatic() && symbol.kind == 2 && MemberEnter.this.staticImportAccessible(symbol, packageSymbol) && symbol.isMemberOf(typeSymbol2, MemberEnter.this.types) && MemberEnter.this.chk.checkUniqueStaticImport(diagnosticPosition, symbol, importScope)) {
                        importScope.enter(symbol, symbol.owner.members(), typeSymbol2.members(), true);
                    }
                    object = ((Scope.Entry)object).next();
                }
            }
        }.importFrom(typeSymbol);
        this.annotate.earlier(new Annotate.Worker(){
            Set<Symbol> processed = new HashSet<Symbol>();
            boolean found = false;

            @Override
            public String toString() {
                return "import static " + typeSymbol + "." + name;
            }

            void importFrom(Symbol.TypeSymbol typeSymbol3) {
                if (typeSymbol3 == null || !this.processed.add(typeSymbol3)) {
                    return;
                }
                this.importFrom(((MemberEnter)MemberEnter.this).types.supertype((Type)typeSymbol3.type).tsym);
                for (Type annoConstruct : MemberEnter.this.types.interfaces(typeSymbol3.type)) {
                    this.importFrom(annoConstruct.tsym);
                }
                Object object = typeSymbol3.members().lookup(name);
                while (((Scope.Entry)object).scope != null) {
                    Symbol symbol = ((Scope.Entry)object).sym;
                    if (symbol.isStatic() && MemberEnter.this.staticImportAccessible(symbol, packageSymbol) && symbol.isMemberOf(typeSymbol2, MemberEnter.this.types)) {
                        this.found = true;
                        if (symbol.kind != 2) {
                            importScope.enter(symbol, symbol.owner.members(), typeSymbol2.members(), true);
                        }
                    }
                    object = ((Scope.Entry)object).next();
                }
            }

            @Override
            public void run() {
                JavaFileObject javaFileObject = MemberEnter.this.log.useSource(env.toplevel.sourcefile);
                try {
                    this.importFrom(typeSymbol);
                    if (!this.found) {
                        MemberEnter.this.log.error(diagnosticPosition, "cant.resolve.location", Kinds.KindName.STATIC, name, List.nil(), List.nil(), Kinds.typeKindName(typeSymbol.type), typeSymbol.type);
                    }
                } finally {
                    MemberEnter.this.log.useSource(javaFileObject);
                }
            }
        });
    }

    private void importNamed(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol symbol, Env<AttrContext> env) {
        if (symbol.kind == 2 && this.chk.checkUniqueImport(diagnosticPosition, symbol, env.toplevel.namedImportScope)) {
            env.toplevel.namedImportScope.enter(symbol, symbol.owner.members());
        }
    }

    Type signature(Symbol.MethodSymbol methodSymbol, List<JCTree.JCTypeParameter> list, List<JCTree.JCVariableDecl> list2, JCTree jCTree, JCTree.JCVariableDecl jCVariableDecl, List<JCTree.JCExpression> list3, Env<AttrContext> env) {
        Type type;
        List<Type> list4 = this.enter.classEnter(list, env);
        this.attr.attribTypeVariables(list, env);
        ListBuffer<Type> listBuffer = new ListBuffer<Type>();
        List list5 = list2;
        while (list5.nonEmpty()) {
            this.memberEnter((JCTree)list5.head, env);
            listBuffer.append(((JCTree.JCVariableDecl)list5.head).vartype.type);
            list5 = list5.tail;
        }
        List list6 = list5 = jCTree == null ? this.syms.voidType : this.attr.attribType(jCTree, env);
        if (jCVariableDecl != null) {
            this.memberEnter(jCVariableDecl, env);
            type = jCVariableDecl.vartype.type;
        } else {
            type = null;
        }
        ListBuffer<Type> listBuffer2 = new ListBuffer<Type>();
        List list7 = list3;
        while (list7.nonEmpty()) {
            Type type2 = this.attr.attribType((JCTree)list7.head, env);
            if (!type2.hasTag(TypeTag.TYPEVAR)) {
                type2 = this.chk.checkClassType(((JCTree.JCExpression)list7.head).pos(), type2);
            } else if (type2.tsym.owner == methodSymbol) {
                type2.tsym.flags_field |= 0x800000000000L;
            }
            listBuffer2.append(type2);
            list7 = list7.tail;
        }
        list7 = new Type.MethodType(listBuffer.toList(), (Type)((Object)list5), listBuffer2.toList(), this.syms.methodClass);
        ((Type.MethodType)((Object)list7)).recvtype = type;
        return list4.isEmpty() ? list7 : new Type.ForAll(list4, (Type)((Object)list7));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    protected void memberEnter(JCTree jCTree, Env<AttrContext> env) {
        Env<AttrContext> env2 = this.env;
        try {
            this.env = env;
            jCTree.accept(this);
        } catch (Symbol.CompletionFailure completionFailure) {
            this.chk.completionError(jCTree.pos(), completionFailure);
        } finally {
            this.env = env2;
        }
    }

    void memberEnter(List<? extends JCTree> list, Env<AttrContext> env) {
        List<JCTree> list2 = list;
        while (list2.nonEmpty()) {
            this.memberEnter((JCTree)list2.head, env);
            list2 = list2.tail;
        }
    }

    void finishClass(JCTree.JCClassDecl jCClassDecl, Env<AttrContext> env) {
        if ((jCClassDecl.mods.flags & 0x4000L) != 0L && (this.types.supertype((Type)jCClassDecl.sym.type).tsym.flags() & 0x4000L) == 0L) {
            this.addEnumMembers(jCClassDecl, env);
        }
        this.memberEnter(jCClassDecl.defs, env);
    }

    private void addEnumMembers(JCTree.JCClassDecl jCClassDecl, Env<AttrContext> env) {
        JCTree.JCExpression jCExpression = this.make.Type(new Type.ArrayType(jCClassDecl.sym.type, this.syms.arrayClass));
        JCTree.JCMethodDecl jCMethodDecl = this.make.MethodDef(this.make.Modifiers(9L), this.names.values, jCExpression, List.nil(), List.nil(), List.nil(), null, null);
        this.memberEnter(jCMethodDecl, env);
        JCTree.JCMethodDecl jCMethodDecl2 = this.make.MethodDef(this.make.Modifiers(9L), this.names.valueOf, this.make.Type(jCClassDecl.sym.type), List.nil(), List.of(this.make.VarDef(this.make.Modifiers(0x200008000L), this.names.fromString("name"), this.make.Type(this.syms.stringType), null)), List.nil(), null, null);
        this.memberEnter(jCMethodDecl2, env);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void visitTopLevel(JCTree.JCCompilationUnit jCCompilationUnit) {
        Object object;
        if (jCCompilationUnit.starImportScope.elems != null) {
            return;
        }
        if (jCCompilationUnit.pid != null) {
            object = jCCompilationUnit.packge;
            while (((Symbol)object).owner != this.syms.rootPackage) {
                ((Symbol)object).owner.complete();
                if (this.syms.classes.get(((Symbol)object).getQualifiedName()) != null) {
                    this.log.error(jCCompilationUnit.pos, "pkg.clashes.with.class.of.same.name", object);
                }
                object = ((Symbol)object).owner;
            }
        }
        this.annotateLater(jCCompilationUnit.packageAnnotations, this.env, jCCompilationUnit.packge, null);
        object = this.deferredLintHandler.immediate();
        Lint lint = this.chk.setLint(this.lint);
        try {
            this.importAll(jCCompilationUnit.pos, this.reader.enterPackage(this.names.java_lang), this.env);
            this.memberEnter(jCCompilationUnit.defs, this.env);
        } finally {
            this.chk.setLint(lint);
            this.deferredLintHandler.setPos((JCDiagnostic.DiagnosticPosition)object);
        }
    }

    @Override
    public void visitImport(JCTree.JCImport jCImport) {
        JCTree.JCFieldAccess jCFieldAccess = (JCTree.JCFieldAccess)jCImport.qualid;
        Name name = TreeInfo.name(jCFieldAccess);
        Env<AttrContext> env = this.env.dup(jCImport);
        Symbol.TypeSymbol typeSymbol = this.attr.attribImportQualifier((JCTree.JCImport)jCImport, env).tsym;
        if (name == this.names.asterisk) {
            this.chk.checkCanonical(jCFieldAccess.selected);
            if (jCImport.staticImport) {
                this.importStaticAll(jCImport.pos, typeSymbol, this.env);
            } else {
                this.importAll(jCImport.pos, typeSymbol, this.env);
            }
        } else if (jCImport.staticImport) {
            this.importNamedStatic(jCImport.pos(), typeSymbol, name, env);
            this.chk.checkCanonical(jCFieldAccess.selected);
        } else {
            Symbol.TypeSymbol typeSymbol2 = this.attribImportType((JCTree)jCFieldAccess, env).tsym;
            this.chk.checkCanonical(jCFieldAccess);
            this.importNamed(jCImport.pos(), typeSymbol2, this.env);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void visitMethodDef(JCTree.JCMethodDecl jCMethodDecl) {
        Scope scope = this.enter.enterScope(this.env);
        Symbol.MethodSymbol methodSymbol = new Symbol.MethodSymbol(0L, jCMethodDecl.name, null, scope.owner);
        methodSymbol.flags_field = this.chk.checkFlags(jCMethodDecl.pos(), jCMethodDecl.mods.flags, methodSymbol, jCMethodDecl);
        jCMethodDecl.sym = methodSymbol;
        if ((jCMethodDecl.mods.flags & 0x80000000000L) != 0L) {
            methodSymbol.enclClass().flags_field |= 0x80000000000L;
        }
        Env<AttrContext> env = this.methodEnv(jCMethodDecl, this.env);
        JCDiagnostic.DiagnosticPosition diagnosticPosition = this.deferredLintHandler.setPos(jCMethodDecl.pos());
        try {
            methodSymbol.type = this.signature(methodSymbol, jCMethodDecl.typarams, jCMethodDecl.params, jCMethodDecl.restype, jCMethodDecl.recvparam, jCMethodDecl.thrown, env);
        } finally {
            this.deferredLintHandler.setPos(diagnosticPosition);
        }
        if (this.types.isSignaturePolymorphic(methodSymbol)) {
            methodSymbol.flags_field |= 0x400000000000L;
        }
        ListBuffer<Symbol.VarSymbol> listBuffer = new ListBuffer<Symbol.VarSymbol>();
        JCTree.JCVariableDecl jCVariableDecl = null;
        List<JCTree.JCVariableDecl> list = jCMethodDecl.params;
        while (list.nonEmpty()) {
            JCTree.JCVariableDecl jCVariableDecl2 = jCVariableDecl = (JCTree.JCVariableDecl)list.head;
            listBuffer.append(Assert.checkNonNull(jCVariableDecl2.sym));
            list = list.tail;
        }
        methodSymbol.params = listBuffer.toList();
        if (jCVariableDecl != null && (jCVariableDecl.mods.flags & 0x400000000L) != 0L) {
            methodSymbol.flags_field |= 0x400000000L;
        }
        ((AttrContext)env.info).scope.leave();
        if (this.chk.checkUnique(jCMethodDecl.pos(), methodSymbol, scope)) {
            scope.enter(methodSymbol);
        }
        this.annotateLater(jCMethodDecl.mods.annotations, env, methodSymbol, jCMethodDecl.pos());
        this.typeAnnotate(jCMethodDecl, env, methodSymbol, jCMethodDecl.pos());
        if (jCMethodDecl.defaultValue != null) {
            this.annotateDefaultValueLater(jCMethodDecl.defaultValue, env, methodSymbol);
        }
    }

    Env<AttrContext> methodEnv(JCTree.JCMethodDecl jCMethodDecl, Env<AttrContext> env) {
        Env<AttrContext> env2 = env.dup(jCMethodDecl, ((AttrContext)env.info).dup(((AttrContext)env.info).scope.dupUnshared()));
        env2.enclMethod = jCMethodDecl;
        ((AttrContext)env2.info).scope.owner = jCMethodDecl.sym;
        if (jCMethodDecl.sym.type != null) {
            AttrContext attrContext = (AttrContext)env2.info;
            Attr attr = this.attr;
            attr.getClass();
            attrContext.returnResult = attr.new Attr.ResultInfo(12, jCMethodDecl.sym.type.getReturnType());
        }
        if ((jCMethodDecl.mods.flags & 8L) != 0L) {
            ++((AttrContext)env2.info).staticLevel;
        }
        return env2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void visitVarDef(JCTree.JCVariableDecl jCVariableDecl) {
        Object object;
        Env<AttrContext> env = this.env;
        if ((jCVariableDecl.mods.flags & 8L) != 0L || (((AttrContext)this.env.info).scope.owner.flags() & 0x200L) != 0L) {
            env = this.env.dup(jCVariableDecl, ((AttrContext)this.env.info).dup());
            ++((AttrContext)env.info).staticLevel;
        }
        JCDiagnostic.DiagnosticPosition diagnosticPosition = this.deferredLintHandler.setPos(jCVariableDecl.pos());
        try {
            if (TreeInfo.isEnumInit(jCVariableDecl)) {
                this.attr.attribIdentAsEnumType(env, (JCTree.JCIdent)jCVariableDecl.vartype);
            } else {
                this.attr.attribType((JCTree)jCVariableDecl.vartype, env);
                if (TreeInfo.isReceiverParam(jCVariableDecl)) {
                    this.checkReceiver(jCVariableDecl, env);
                }
            }
        } finally {
            this.deferredLintHandler.setPos(diagnosticPosition);
        }
        if ((jCVariableDecl.mods.flags & 0x400000000L) != 0L) {
            object = (Type.ArrayType)jCVariableDecl.vartype.type.unannotatedType();
            jCVariableDecl.vartype.type = ((Type.ArrayType)object).makeVarargs();
        }
        object = this.enter.enterScope(this.env);
        Symbol.VarSymbol varSymbol = new Symbol.VarSymbol(0L, jCVariableDecl.name, jCVariableDecl.vartype.type, ((Scope)object).owner);
        varSymbol.flags_field = this.chk.checkFlags(jCVariableDecl.pos(), jCVariableDecl.mods.flags, varSymbol, jCVariableDecl);
        jCVariableDecl.sym = varSymbol;
        if (jCVariableDecl.init != null) {
            varSymbol.flags_field |= 0x40000L;
            if ((varSymbol.flags_field & 0x10L) != 0L && this.needsLazyConstValue(jCVariableDecl.init)) {
                Env<AttrContext> env2 = this.getInitEnv(jCVariableDecl, this.env);
                ((AttrContext)env2.info).enclVar = varSymbol;
                varSymbol.setLazyConstValue(this.initEnv(jCVariableDecl, env2), this.attr, jCVariableDecl);
            }
        }
        if (this.chk.checkUnique(jCVariableDecl.pos(), varSymbol, (Scope)object)) {
            this.chk.checkTransparentVar(jCVariableDecl.pos(), varSymbol, (Scope)object);
            ((Scope)object).enter(varSymbol);
        }
        this.annotateLater(jCVariableDecl.mods.annotations, env, varSymbol, jCVariableDecl.pos());
        this.typeAnnotate(jCVariableDecl.vartype, this.env, varSymbol, jCVariableDecl.pos());
        varSymbol.pos = jCVariableDecl.pos;
    }

    void checkType(JCTree jCTree, Type type, String string) {
        if (!jCTree.type.isErroneous() && !this.types.isSameType(jCTree.type, type)) {
            this.log.error(jCTree, string, type, jCTree.type);
        }
    }

    void checkReceiver(JCTree.JCVariableDecl jCVariableDecl, Env<AttrContext> env) {
        this.attr.attribExpr(jCVariableDecl.nameexpr, env);
        Symbol.MethodSymbol methodSymbol = env.enclMethod.sym;
        if (methodSymbol.isConstructor()) {
            Type type = methodSymbol.owner.owner.type;
            if (type.hasTag(TypeTag.METHOD)) {
                type = methodSymbol.owner.owner.owner.type;
            }
            if (type.hasTag(TypeTag.CLASS)) {
                this.checkType(jCVariableDecl.vartype, type, "incorrect.constructor.receiver.type");
                this.checkType(jCVariableDecl.nameexpr, type, "incorrect.constructor.receiver.name");
            } else {
                this.log.error(jCVariableDecl, "receiver.parameter.not.applicable.constructor.toplevel.class", new Object[0]);
            }
        } else {
            this.checkType(jCVariableDecl.vartype, methodSymbol.owner.type, "incorrect.receiver.type");
            this.checkType(jCVariableDecl.nameexpr, methodSymbol.owner.type, "incorrect.receiver.name");
        }
    }

    public boolean needsLazyConstValue(JCTree jCTree) {
        InitTreeVisitor initTreeVisitor = new InitTreeVisitor();
        jCTree.accept(initTreeVisitor);
        return initTreeVisitor.result;
    }

    Env<AttrContext> initEnv(JCTree.JCVariableDecl jCVariableDecl, Env<AttrContext> env) {
        Env<AttrContext> env2 = env.dupto(new AttrContextEnv((JCTree)jCVariableDecl, ((AttrContext)env.info).dup()));
        if (jCVariableDecl.sym.owner.kind == 2) {
            ((AttrContext)env2.info).scope = ((AttrContext)env.info).scope.dupUnshared();
            ((AttrContext)env2.info).scope.owner = jCVariableDecl.sym;
        }
        if ((jCVariableDecl.mods.flags & 8L) != 0L || (env.enclClass.sym.flags() & 0x200L) != 0L && env.enclMethod == null) {
            ++((AttrContext)env2.info).staticLevel;
        }
        return env2;
    }

    @Override
    public void visitTree(JCTree jCTree) {
    }

    @Override
    public void visitErroneous(JCTree.JCErroneous jCErroneous) {
        if (jCErroneous.errs != null) {
            this.memberEnter(jCErroneous.errs, this.env);
        }
    }

    public Env<AttrContext> getMethodEnv(JCTree.JCMethodDecl jCMethodDecl, Env<AttrContext> env) {
        Env<AttrContext> env2 = this.methodEnv(jCMethodDecl, env);
        ((AttrContext)env2.info).lint = ((AttrContext)env2.info).lint.augment(jCMethodDecl.sym);
        List<JCTree> list = jCMethodDecl.typarams;
        while (list.nonEmpty()) {
            ((AttrContext)env2.info).scope.enterIfAbsent(((JCTree.JCTypeParameter)list.head).type.tsym);
            list = list.tail;
        }
        list = jCMethodDecl.params;
        while (list.nonEmpty()) {
            ((AttrContext)env2.info).scope.enterIfAbsent(((JCTree.JCVariableDecl)list.head).sym);
            list = list.tail;
        }
        return env2;
    }

    public Env<AttrContext> getInitEnv(JCTree.JCVariableDecl jCVariableDecl, Env<AttrContext> env) {
        Env<AttrContext> env2 = this.initEnv(jCVariableDecl, env);
        return env2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    Type attribImportType(JCTree jCTree, Env<AttrContext> env) {
        Assert.check(this.completionEnabled);
        try {
            this.completionEnabled = false;
            Type type = this.attr.attribType(jCTree, env);
            return type;
        } finally {
            this.completionEnabled = true;
        }
    }

    void annotateLater(final List<JCTree.JCAnnotation> list, final Env<AttrContext> env, final Symbol symbol, final JCDiagnostic.DiagnosticPosition diagnosticPosition) {
        if (list.isEmpty()) {
            return;
        }
        if (symbol.kind != 1) {
            symbol.resetAnnotations();
        }
        this.annotate.normal(new Annotate.Worker(){

            @Override
            public String toString() {
                return "annotate " + list + " onto " + symbol + " in " + symbol.owner;
            }

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                Assert.check(symbol.kind == 1 || symbol.annotationsPendingCompletion());
                JavaFileObject javaFileObject = MemberEnter.this.log.useSource(env.toplevel.sourcefile);
                JCDiagnostic.DiagnosticPosition diagnosticPosition2 = diagnosticPosition != null ? MemberEnter.this.deferredLintHandler.setPos(diagnosticPosition) : MemberEnter.this.deferredLintHandler.immediate();
                Lint lint = diagnosticPosition != null ? null : MemberEnter.this.chk.setLint(MemberEnter.this.lint);
                try {
                    if (symbol.hasAnnotations() && list.nonEmpty()) {
                        MemberEnter.this.log.error(((JCTree.JCAnnotation)list.head).pos, "already.annotated", Kinds.kindName(symbol), symbol);
                    }
                    MemberEnter.this.actualEnterAnnotations(list, env, symbol);
                } finally {
                    if (lint != null) {
                        MemberEnter.this.chk.setLint(lint);
                    }
                    MemberEnter.this.deferredLintHandler.setPos(diagnosticPosition2);
                    MemberEnter.this.log.useSource(javaFileObject);
                }
            }
        });
        this.annotate.validate(new Annotate.Worker(){

            @Override
            public void run() {
                JavaFileObject javaFileObject = MemberEnter.this.log.useSource(env.toplevel.sourcefile);
                try {
                    MemberEnter.this.chk.validateAnnotations(list, symbol);
                } finally {
                    MemberEnter.this.log.useSource(javaFileObject);
                }
            }
        });
    }

    private boolean hasDeprecatedAnnotation(List<JCTree.JCAnnotation> list) {
        List<JCTree.JCAnnotation> list2 = list;
        while (!list2.isEmpty()) {
            JCTree.JCAnnotation jCAnnotation = (JCTree.JCAnnotation)list2.head;
            if (jCAnnotation.annotationType.type == this.syms.deprecatedType && jCAnnotation.args.isEmpty()) {
                return true;
            }
            list2 = list2.tail;
        }
        return false;
    }

    private void actualEnterAnnotations(List<JCTree.JCAnnotation> list, Env<AttrContext> env, Symbol symbol) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        HashMap<Attribute.Compound, JCDiagnostic.DiagnosticPosition> hashMap = new HashMap<Attribute.Compound, JCDiagnostic.DiagnosticPosition>();
        List<JCTree.JCAnnotation> list2 = list;
        while (!list2.isEmpty()) {
            JCTree.JCAnnotation jCAnnotation = (JCTree.JCAnnotation)list2.head;
            Attribute.Compound compound = this.annotate.enterAnnotation(jCAnnotation, this.syms.annotationType, env);
            if (compound != null) {
                if (linkedHashMap.containsKey(jCAnnotation.type.tsym)) {
                    if (!this.allowRepeatedAnnos) {
                        this.log.error(jCAnnotation.pos(), "repeatable.annotations.not.supported.in.source", new Object[0]);
                        this.allowRepeatedAnnos = true;
                    }
                    ListBuffer<Attribute.Compound> listBuffer = (ListBuffer<Attribute.Compound>)linkedHashMap.get(jCAnnotation.type.tsym);
                    listBuffer = listBuffer.append(compound);
                    linkedHashMap.put(jCAnnotation.type.tsym, listBuffer);
                    hashMap.put(compound, jCAnnotation.pos());
                } else {
                    linkedHashMap.put(jCAnnotation.type.tsym, ListBuffer.of(compound));
                    hashMap.put(compound, jCAnnotation.pos());
                }
                if (!compound.type.isErroneous() && symbol.owner.kind != 16 && this.types.isSameType(compound.type, this.syms.deprecatedType)) {
                    symbol.flags_field |= 0x20000L;
                }
            }
            list2 = list2.tail;
        }
        Annotate annotate = this.annotate;
        annotate.getClass();
        symbol.setDeclarationAttributesWithCompletion(annotate.new Annotate.AnnotateRepeatedContext<Attribute.Compound>(env, linkedHashMap, hashMap, this.log, false));
    }

    void annotateDefaultValueLater(final JCTree.JCExpression jCExpression, final Env<AttrContext> env, final Symbol.MethodSymbol methodSymbol) {
        this.annotate.normal(new Annotate.Worker(){

            @Override
            public String toString() {
                return "annotate " + methodSymbol.owner + "." + methodSymbol + " default " + jCExpression;
            }

            @Override
            public void run() {
                JavaFileObject javaFileObject = MemberEnter.this.log.useSource(env.toplevel.sourcefile);
                try {
                    MemberEnter.this.enterDefaultValue(jCExpression, env, methodSymbol);
                } finally {
                    MemberEnter.this.log.useSource(javaFileObject);
                }
            }
        });
        this.annotate.validate(new Annotate.Worker(){

            @Override
            public void run() {
                JavaFileObject javaFileObject = MemberEnter.this.log.useSource(env.toplevel.sourcefile);
                try {
                    MemberEnter.this.chk.validateAnnotationTree(jCExpression);
                } finally {
                    MemberEnter.this.log.useSource(javaFileObject);
                }
            }
        });
    }

    private void enterDefaultValue(JCTree.JCExpression jCExpression, Env<AttrContext> env, Symbol.MethodSymbol methodSymbol) {
        methodSymbol.defaultValue = this.annotate.enterAttributeValue(methodSymbol.type.getReturnType(), jCExpression, env);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - void declaration
     */
    @Override
    public void complete(Symbol symbol) throws Symbol.CompletionFailure {
        block38: {
            if (!this.completionEnabled) {
                Assert.check((symbol.flags() & 0x1000000L) == 0L);
                symbol.completer = this;
                return;
            }
            Symbol.ClassSymbol classSymbol = (Symbol.ClassSymbol)symbol;
            Type.ClassType classType = (Type.ClassType)classSymbol.type;
            Env<AttrContext> env = this.typeEnvs.get(classSymbol);
            JCTree.JCClassDecl jCClassDecl = (JCTree.JCClassDecl)env.tree;
            boolean bl = this.isFirst;
            this.isFirst = false;
            try {
                Env<AttrContext> env2;
                this.annotate.enterStart();
                JavaFileObject javaFileObject = this.log.useSource(env.toplevel.sourcefile);
                JCDiagnostic.DiagnosticPosition diagnosticPosition = this.deferredLintHandler.setPos(jCClassDecl.pos());
                try {
                    List<Type> list;
                    Object object;
                    this.halfcompleted.append(env);
                    classSymbol.flags_field |= 0x10000000L;
                    if (classSymbol.owner.kind == 1) {
                        this.memberEnter(env.toplevel, env.enclosing(JCTree.Tag.TOPLEVEL));
                        this.todo.append(env);
                    }
                    if (classSymbol.owner.kind == 2) {
                        classSymbol.owner.complete();
                    }
                    env2 = this.baseEnv(jCClassDecl, env);
                    if (jCClassDecl.extending != null) {
                        this.typeAnnotate(jCClassDecl.extending, env2, symbol, jCClassDecl.pos());
                    }
                    for (JCTree.JCExpression object32 : jCClassDecl.implementing) {
                        this.typeAnnotate(object32, env2, symbol, jCClassDecl.pos());
                    }
                    this.annotate.flush();
                    Type type = jCClassDecl.extending != null ? this.attr.attribBase(jCClassDecl.extending, env2, true, false, true) : ((jCClassDecl.mods.flags & 0x4000L) != 0L ? this.attr.attribBase(this.enumBase(jCClassDecl.pos, classSymbol), env2, true, false, false) : (classSymbol.fullname == this.names.java_lang_Object ? Type.noType : this.syms.objectType));
                    classType.supertype_field = this.modelMissingTypes(type, jCClassDecl.extending, false);
                    ListBuffer<Type> listBuffer = new ListBuffer<Type>();
                    ListBuffer<Type> listBuffer2 = null;
                    HashSet<Type> hashSet = new HashSet<Type>();
                    List<JCTree.JCExpression> list2 = jCClassDecl.implementing;
                    for (JCTree.JCExpression jCExpression : list2) {
                        object = this.attr.attribBase(jCExpression, env2, false, true, true);
                        if (((Type)object).hasTag(TypeTag.CLASS)) {
                            listBuffer.append((Type)object);
                            if (listBuffer2 != null) {
                                listBuffer2.append((Type)object);
                            }
                            this.chk.checkNotRepeated(jCExpression.pos(), this.types.erasure((Type)object), hashSet);
                            continue;
                        }
                        if (listBuffer2 == null) {
                            listBuffer2 = new ListBuffer<Type>().appendList(listBuffer);
                        }
                        listBuffer2.append(this.modelMissingTypes((Type)object, jCExpression, true));
                    }
                    if ((classSymbol.flags_field & 0x2000L) != 0L) {
                        classType.interfaces_field = List.of(this.syms.annotationType);
                        classType.all_interfaces_field = classType.interfaces_field;
                    } else {
                        classType.interfaces_field = listBuffer.toList();
                        List<Type> list3 = classType.all_interfaces_field = listBuffer2 == null ? classType.interfaces_field : listBuffer2.toList();
                    }
                    if (classSymbol.fullname == this.names.java_lang_Object) {
                        if (jCClassDecl.extending != null) {
                            this.chk.checkNonCyclic(jCClassDecl.extending.pos(), type);
                            classType.supertype_field = Type.noType;
                        } else if (jCClassDecl.implementing.nonEmpty()) {
                            this.chk.checkNonCyclic(((JCTree.JCExpression)jCClassDecl.implementing.head).pos(), (Type)classType.interfaces_field.head);
                            classType.interfaces_field = List.nil();
                        }
                    }
                    this.attr.attribAnnotationTypes(jCClassDecl.mods.annotations, env2);
                    if (this.hasDeprecatedAnnotation(jCClassDecl.mods.annotations)) {
                        classSymbol.flags_field |= 0x20000L;
                    }
                    this.annotateLater(jCClassDecl.mods.annotations, env2, classSymbol, jCClassDecl.pos());
                    this.chk.checkNonCyclicDecl(jCClassDecl);
                    this.attr.attribTypeVariables(jCClassDecl.typarams, env2);
                    for (JCTree.JCTypeParameter jCTypeParameter : jCClassDecl.typarams) {
                        this.typeAnnotate(jCTypeParameter, env2, symbol, jCClassDecl.pos());
                    }
                    if ((classSymbol.flags() & 0x200L) == 0L && !TreeInfo.hasConstructors(jCClassDecl.defs)) {
                        AnnoConstruct annoConstruct;
                        list = List.nil();
                        List list4 = List.nil();
                        object = List.nil();
                        long l = 0L;
                        boolean bl2 = false;
                        boolean bl3 = true;
                        JCTree.JCNewClass jCNewClass = null;
                        if (classSymbol.name.isEmpty()) {
                            jCNewClass = (JCTree.JCNewClass)env.next.tree;
                            if (jCNewClass.constructor != null) {
                                bl3 = jCNewClass.constructor.kind != 63;
                                annoConstruct = this.types.memberType(classSymbol.type, jCNewClass.constructor);
                                list = ((Type)annoConstruct).getParameterTypes();
                                List<Type> list5 = ((Type)annoConstruct).getTypeArguments();
                                l = jCNewClass.constructor.flags() & 0x400000000L;
                                if (jCNewClass.encl != null) {
                                    list = list.prepend(jCNewClass.encl.type);
                                    bl2 = true;
                                }
                                object = ((Type)annoConstruct).getThrownTypes();
                            }
                        }
                        if (bl3) {
                            void var16_23;
                            annoConstruct = jCNewClass != null ? (Symbol.MethodSymbol)jCNewClass.constructor : null;
                            JCTree jCTree = this.DefaultConstructor(this.make.at(jCClassDecl.pos), classSymbol, (Symbol.MethodSymbol)annoConstruct, (List<Type>)var16_23, list, (List<Type>)object, l, bl2);
                            jCClassDecl.defs = jCClassDecl.defs.prepend(jCTree);
                        }
                    }
                    list = new Symbol.VarSymbol(262160L, this.names._this, classSymbol.type, classSymbol);
                    ((Symbol.VarSymbol)((Object)list)).pos = 0;
                    ((AttrContext)env.info).scope.enter((Symbol)((Object)list));
                    if ((classSymbol.flags_field & 0x200L) == 0L && classType.supertype_field.hasTag(TypeTag.CLASS)) {
                        Symbol.VarSymbol varSymbol = new Symbol.VarSymbol(262160L, this.names._super, classType.supertype_field, classSymbol);
                        varSymbol.pos = 0;
                        ((AttrContext)env.info).scope.enter(varSymbol);
                    }
                    if (classSymbol.owner.kind == 1 && classSymbol.owner != this.syms.unnamedPackage && this.reader.packageExists(classSymbol.fullname)) {
                        this.log.error(jCClassDecl.pos, "clash.with.pkg.of.same.name", Kinds.kindName(symbol), classSymbol);
                    }
                    if (classSymbol.owner.kind == 1 && (classSymbol.flags_field & 1L) == 0L && !env.toplevel.sourcefile.isNameCompatible(classSymbol.name.toString(), JavaFileObject.Kind.SOURCE)) {
                        classSymbol.flags_field |= 0x100000000000L;
                    }
                } catch (Symbol.CompletionFailure completionFailure) {
                    this.chk.completionError(jCClassDecl.pos(), completionFailure);
                } finally {
                    this.deferredLintHandler.setPos(diagnosticPosition);
                    this.log.useSource(javaFileObject);
                }
                if (!bl) break block38;
                try {
                    while (this.halfcompleted.nonEmpty()) {
                        env2 = this.halfcompleted.next();
                        this.finish(env2);
                        if (!this.allowTypeAnnos) continue;
                        this.typeAnnotations.organizeTypeAnnotationsSignatures(env2, (JCTree.JCClassDecl)env2.tree);
                        this.typeAnnotations.validateTypeAnnotationsSignatures(env2, (JCTree.JCClassDecl)env2.tree);
                    }
                } finally {
                    this.isFirst = true;
                }
            } finally {
                this.annotate.enterDone();
            }
        }
    }

    private void actualEnterTypeAnnotations(List<JCTree.JCAnnotation> list, Env<AttrContext> env, Symbol symbol) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        HashMap<Attribute.TypeCompound, JCDiagnostic.DiagnosticPosition> hashMap = new HashMap<Attribute.TypeCompound, JCDiagnostic.DiagnosticPosition>();
        List<JCTree.JCAnnotation> list2 = list;
        while (!list2.isEmpty()) {
            JCTree.JCAnnotation jCAnnotation = (JCTree.JCAnnotation)list2.head;
            Attribute.TypeCompound typeCompound = this.annotate.enterTypeAnnotation(jCAnnotation, this.syms.annotationType, env);
            if (typeCompound != null) {
                if (linkedHashMap.containsKey(jCAnnotation.type.tsym)) {
                    if (this.source.allowRepeatedAnnotations()) {
                        ListBuffer<Attribute.TypeCompound> listBuffer = (ListBuffer<Attribute.TypeCompound>)linkedHashMap.get(jCAnnotation.type.tsym);
                        listBuffer = listBuffer.append(typeCompound);
                        linkedHashMap.put(jCAnnotation.type.tsym, listBuffer);
                        hashMap.put(typeCompound, jCAnnotation.pos());
                    } else {
                        this.log.error(jCAnnotation.pos(), "repeatable.annotations.not.supported.in.source", new Object[0]);
                    }
                } else {
                    linkedHashMap.put(jCAnnotation.type.tsym, ListBuffer.of(typeCompound));
                    hashMap.put(typeCompound, jCAnnotation.pos());
                }
            }
            list2 = list2.tail;
        }
        if (symbol != null) {
            Annotate annotate = this.annotate;
            annotate.getClass();
            symbol.appendTypeAttributesWithCompletion(annotate.new Annotate.AnnotateRepeatedContext<Attribute.TypeCompound>(env, linkedHashMap, hashMap, this.log, true));
        }
    }

    public void typeAnnotate(JCTree jCTree, Env<AttrContext> env, Symbol symbol, JCDiagnostic.DiagnosticPosition diagnosticPosition) {
        if (this.allowTypeAnnos) {
            jCTree.accept(new TypeAnnotate(env, symbol, diagnosticPosition));
        }
    }

    private Env<AttrContext> baseEnv(JCTree.JCClassDecl jCClassDecl, Env<AttrContext> env) {
        Scope scope = new Scope(jCClassDecl.sym);
        List<AttrContext> list = ((AttrContext)env.outer.info).scope.elems;
        while (list != null) {
            if (((Scope.Entry)((Object)list)).sym.isLocal()) {
                scope.enter(((Scope.Entry)((Object)list)).sym);
            }
            list = ((Scope.Entry)((Object)list)).sibling;
        }
        if (jCClassDecl.typarams != null) {
            list = jCClassDecl.typarams;
            while (list.nonEmpty()) {
                scope.enter(((JCTree.JCTypeParameter)list.head).type.tsym);
                list = list.tail;
            }
        }
        list = env.outer;
        Env<AttrContext> env2 = ((Env)((Object)list)).dup(jCClassDecl, ((AttrContext)((Env)((Object)list)).info).dup(scope));
        env2.baseClause = true;
        env2.outer = list;
        ((AttrContext)env2.info).isSelfCall = false;
        return env2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void finish(Env<AttrContext> env) {
        JavaFileObject javaFileObject = this.log.useSource(env.toplevel.sourcefile);
        try {
            JCTree.JCClassDecl jCClassDecl = (JCTree.JCClassDecl)env.tree;
            this.finishClass(jCClassDecl, env);
        } finally {
            this.log.useSource(javaFileObject);
        }
    }

    private JCTree.JCExpression enumBase(int n, Symbol.ClassSymbol classSymbol) {
        JCTree.JCTypeApply jCTypeApply = this.make.at(n).TypeApply(this.make.QualIdent(this.syms.enumSym), List.of(this.make.Type(classSymbol.type)));
        return jCTypeApply;
    }

    Type modelMissingTypes(Type type, final JCTree.JCExpression jCExpression, final boolean bl) {
        if (!type.hasTag(TypeTag.ERROR)) {
            return type;
        }
        return new Type.ErrorType(type.getOriginalType(), type.tsym){
            private Type modelType;

            @Override
            public Type getModelType() {
                if (this.modelType == null) {
                    this.modelType = new Synthesizer(this.getOriginalType(), bl).visit(jCExpression);
                }
                return this.modelType;
            }
        };
    }

    JCTree DefaultConstructor(TreeMaker treeMaker, Symbol.ClassSymbol classSymbol, Symbol.MethodSymbol methodSymbol, List<Type> list, List<Type> list2, List<Type> list3, long l, boolean bl) {
        l = (classSymbol.flags() & 0x4000L) != 0L && this.types.supertype((Type)classSymbol.type).tsym == this.syms.enumSym ? l & 0xFFFFFFFFFFFFFFF8L | 2L | 0x1000000000L : (l |= classSymbol.flags() & 7L | 0x1000000000L);
        if (classSymbol.name.isEmpty()) {
            l |= 0x20000000L;
        }
        Type.MethodType methodType = new Type.MethodType(list2, null, list3, classSymbol);
        Type type = list.nonEmpty() ? new Type.ForAll(list, (Type)methodType) : methodType;
        Symbol.MethodSymbol methodSymbol2 = new Symbol.MethodSymbol(l, this.names.init, type, classSymbol);
        methodSymbol2.params = this.createDefaultConstructorParams(treeMaker, methodSymbol, methodSymbol2, list2, bl);
        List<JCTree.JCVariableDecl> list4 = treeMaker.Params(list2, methodSymbol2);
        List<JCTree.JCStatement> list5 = List.nil();
        if (classSymbol.type != this.syms.objectType) {
            list5 = list5.prepend(this.SuperCall(treeMaker, list, list4, bl));
        }
        JCTree.JCMethodDecl jCMethodDecl = treeMaker.MethodDef(methodSymbol2, treeMaker.Block(0L, list5));
        return jCMethodDecl;
    }

    private List<Symbol.VarSymbol> createDefaultConstructorParams(TreeMaker treeMaker, Symbol.MethodSymbol methodSymbol, Symbol.MethodSymbol methodSymbol2, List<Type> list, boolean bl) {
        List list2;
        List<Symbol.VarSymbol> list3 = null;
        List<Type> list4 = list;
        if (bl) {
            list3 = List.nil();
            list2 = new Symbol.VarSymbol(0x200000000L, treeMaker.paramName(0), (Type)list.head, methodSymbol2);
            list3 = list3.append((Symbol.VarSymbol)((Object)list2));
            list4 = list4.tail;
        }
        if (methodSymbol != null && methodSymbol.params != null && methodSymbol.params.nonEmpty() && list4.nonEmpty()) {
            list3 = list3 == null ? List.nil() : list3;
            list2 = methodSymbol.params;
            while (list2.nonEmpty() && list4.nonEmpty()) {
                Symbol.VarSymbol varSymbol = new Symbol.VarSymbol(((Symbol.VarSymbol)list2.head).flags() | 0x200000000L, ((Symbol.VarSymbol)list2.head).name, (Type)list4.head, methodSymbol2);
                list3 = list3.append(varSymbol);
                list2 = list2.tail;
                list4 = list4.tail;
            }
        }
        return list3;
    }

    JCTree.JCExpressionStatement SuperCall(TreeMaker treeMaker, List<Type> list, List<JCTree.JCVariableDecl> list2, boolean bl) {
        JCTree.JCExpression jCExpression;
        if (bl) {
            jCExpression = treeMaker.Select(treeMaker.Ident((JCTree.JCVariableDecl)list2.head), this.names._super);
            list2 = list2.tail;
        } else {
            jCExpression = treeMaker.Ident(this.names._super);
        }
        List<JCTree.JCExpression> list3 = list.nonEmpty() ? treeMaker.Types(list) : null;
        return treeMaker.Exec(treeMaker.Apply(list3, jCExpression, treeMaker.Idents(list2)));
    }

    static class InitTreeVisitor
    extends JCTree.Visitor {
        private boolean result = true;

        InitTreeVisitor() {
        }

        @Override
        public void visitTree(JCTree jCTree) {
        }

        @Override
        public void visitNewClass(JCTree.JCNewClass jCNewClass) {
            this.result = false;
        }

        @Override
        public void visitNewArray(JCTree.JCNewArray jCNewArray) {
            this.result = false;
        }

        @Override
        public void visitLambda(JCTree.JCLambda jCLambda) {
            this.result = false;
        }

        @Override
        public void visitReference(JCTree.JCMemberReference jCMemberReference) {
            this.result = false;
        }

        @Override
        public void visitApply(JCTree.JCMethodInvocation jCMethodInvocation) {
            this.result = false;
        }

        @Override
        public void visitSelect(JCTree.JCFieldAccess jCFieldAccess) {
            jCFieldAccess.selected.accept(this);
        }

        @Override
        public void visitConditional(JCTree.JCConditional jCConditional) {
            jCConditional.cond.accept(this);
            jCConditional.truepart.accept(this);
            jCConditional.falsepart.accept(this);
        }

        @Override
        public void visitParens(JCTree.JCParens jCParens) {
            jCParens.expr.accept(this);
        }

        @Override
        public void visitTypeCast(JCTree.JCTypeCast jCTypeCast) {
            jCTypeCast.expr.accept(this);
        }
    }

    private class Synthesizer
    extends JCTree.Visitor {
        Type originalType;
        boolean interfaceExpected;
        List<Symbol.ClassSymbol> synthesizedSymbols = List.nil();
        Type result;

        Synthesizer(Type type, boolean bl) {
            this.originalType = type;
            this.interfaceExpected = bl;
        }

        Type visit(JCTree jCTree) {
            jCTree.accept(this);
            return this.result;
        }

        List<Type> visit(List<? extends JCTree> list) {
            ListBuffer<Type> listBuffer = new ListBuffer<Type>();
            for (JCTree jCTree : list) {
                listBuffer.append(this.visit(jCTree));
            }
            return listBuffer.toList();
        }

        @Override
        public void visitTree(JCTree jCTree) {
            this.result = ((MemberEnter)MemberEnter.this).syms.errType;
        }

        @Override
        public void visitIdent(JCTree.JCIdent jCIdent) {
            this.result = !jCIdent.type.hasTag(TypeTag.ERROR) ? jCIdent.type : this.synthesizeClass((Name)jCIdent.name, (Symbol)((MemberEnter)MemberEnter.this).syms.unnamedPackage).type;
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @Override
        public void visitSelect(JCTree.JCFieldAccess jCFieldAccess) {
            if (!jCFieldAccess.type.hasTag(TypeTag.ERROR)) {
                this.result = jCFieldAccess.type;
            } else {
                Type type;
                boolean bl = this.interfaceExpected;
                try {
                    this.interfaceExpected = false;
                    type = this.visit(jCFieldAccess.selected);
                } finally {
                    this.interfaceExpected = bl;
                }
                Symbol.ClassSymbol classSymbol = this.synthesizeClass(jCFieldAccess.name, type.tsym);
                this.result = classSymbol.type;
            }
        }

        @Override
        public void visitTypeApply(JCTree.JCTypeApply jCTypeApply) {
            if (!jCTypeApply.type.hasTag(TypeTag.ERROR)) {
                this.result = jCTypeApply.type;
            } else {
                Type.ClassType classType = (Type.ClassType)this.visit(jCTypeApply.clazz);
                if (this.synthesizedSymbols.contains(classType.tsym)) {
                    this.synthesizeTyparams((Symbol.ClassSymbol)classType.tsym, jCTypeApply.arguments.size());
                }
                final List<Type> list = this.visit(jCTypeApply.arguments);
                this.result = new Type.ErrorType(jCTypeApply.type, classType.tsym){

                    @Override
                    public List<Type> getTypeArguments() {
                        return list;
                    }
                };
            }
        }

        Symbol.ClassSymbol synthesizeClass(Name name, Symbol symbol) {
            int n = this.interfaceExpected ? 512 : 0;
            Symbol.ClassSymbol classSymbol = new Symbol.ClassSymbol(n, name, symbol);
            classSymbol.members_field = new Scope.ErrorScope(classSymbol);
            classSymbol.type = new Type.ErrorType(this.originalType, (Symbol.TypeSymbol)classSymbol){

                @Override
                public List<Type> getTypeArguments() {
                    return this.typarams_field;
                }
            };
            this.synthesizedSymbols = this.synthesizedSymbols.prepend(classSymbol);
            return classSymbol;
        }

        void synthesizeTyparams(Symbol.ClassSymbol classSymbol, int n) {
            Type.ClassType classType = (Type.ClassType)classSymbol.type;
            Assert.check(classType.typarams_field.isEmpty());
            if (n == 1) {
                Type.TypeVar typeVar = new Type.TypeVar(MemberEnter.this.names.fromString("T"), classSymbol, ((MemberEnter)MemberEnter.this).syms.botType);
                classType.typarams_field = classType.typarams_field.prepend(typeVar);
            } else {
                for (int i = n; i > 0; --i) {
                    Type.TypeVar typeVar = new Type.TypeVar(MemberEnter.this.names.fromString("T" + i), classSymbol, ((MemberEnter)MemberEnter.this).syms.botType);
                    classType.typarams_field = classType.typarams_field.prepend(typeVar);
                }
            }
        }
    }

    private class TypeAnnotate
    extends TreeScanner {
        private Env<AttrContext> env;
        private Symbol sym;
        private JCDiagnostic.DiagnosticPosition deferPos;

        public TypeAnnotate(Env<AttrContext> env, Symbol symbol, JCDiagnostic.DiagnosticPosition diagnosticPosition) {
            this.env = env;
            this.sym = symbol;
            this.deferPos = diagnosticPosition;
        }

        void annotateTypeLater(final List<JCTree.JCAnnotation> list) {
            if (list.isEmpty()) {
                return;
            }
            final JCDiagnostic.DiagnosticPosition diagnosticPosition = this.deferPos;
            MemberEnter.this.annotate.normal(new Annotate.Worker(){

                @Override
                public String toString() {
                    return "type annotate " + list + " onto " + TypeAnnotate.this.sym + " in " + ((TypeAnnotate)TypeAnnotate.this).sym.owner;
                }

                @Override
                public void run() {
                    JavaFileObject javaFileObject = MemberEnter.this.log.useSource(((TypeAnnotate)TypeAnnotate.this).env.toplevel.sourcefile);
                    JCDiagnostic.DiagnosticPosition diagnosticPosition2 = null;
                    if (diagnosticPosition != null) {
                        diagnosticPosition2 = MemberEnter.this.deferredLintHandler.setPos(diagnosticPosition);
                    }
                    try {
                        MemberEnter.this.actualEnterTypeAnnotations(list, TypeAnnotate.this.env, TypeAnnotate.this.sym);
                    } finally {
                        if (diagnosticPosition2 != null) {
                            MemberEnter.this.deferredLintHandler.setPos(diagnosticPosition2);
                        }
                        MemberEnter.this.log.useSource(javaFileObject);
                    }
                }
            });
        }

        @Override
        public void visitAnnotatedType(JCTree.JCAnnotatedType jCAnnotatedType) {
            this.annotateTypeLater(jCAnnotatedType.annotations);
            super.visitAnnotatedType(jCAnnotatedType);
        }

        @Override
        public void visitTypeParameter(JCTree.JCTypeParameter jCTypeParameter) {
            this.annotateTypeLater(jCTypeParameter.annotations);
            super.visitTypeParameter(jCTypeParameter);
        }

        @Override
        public void visitNewArray(JCTree.JCNewArray jCNewArray) {
            this.annotateTypeLater(jCNewArray.annotations);
            for (List<JCTree.JCAnnotation> list : jCNewArray.dimAnnotations) {
                this.annotateTypeLater(list);
            }
            super.visitNewArray(jCNewArray);
        }

        @Override
        public void visitMethodDef(JCTree.JCMethodDecl jCMethodDecl) {
            this.scan(jCMethodDecl.mods);
            this.scan(jCMethodDecl.restype);
            this.scan(jCMethodDecl.typarams);
            this.scan(jCMethodDecl.recvparam);
            this.scan(jCMethodDecl.params);
            this.scan(jCMethodDecl.thrown);
            this.scan(jCMethodDecl.defaultValue);
        }

        @Override
        public void visitVarDef(JCTree.JCVariableDecl jCVariableDecl) {
            JCDiagnostic.DiagnosticPosition diagnosticPosition = this.deferPos;
            this.deferPos = jCVariableDecl.pos();
            try {
                if (this.sym != null && this.sym.kind == 4) {
                    this.scan(jCVariableDecl.mods);
                    this.scan(jCVariableDecl.vartype);
                }
                this.scan(jCVariableDecl.init);
            } finally {
                this.deferPos = diagnosticPosition;
            }
        }

        @Override
        public void visitClassDef(JCTree.JCClassDecl jCClassDecl) {
        }

        @Override
        public void visitNewClass(JCTree.JCNewClass jCNewClass) {
            if (jCNewClass.def == null) {
                super.visitNewClass(jCNewClass);
            }
        }
    }
}

