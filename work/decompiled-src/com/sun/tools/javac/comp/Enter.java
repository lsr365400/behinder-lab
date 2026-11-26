/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.comp;

import com.sun.tools.javac.code.AnnoConstruct;
import com.sun.tools.javac.code.Lint;
import com.sun.tools.javac.code.Scope;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.code.Symtab;
import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.code.Types;
import com.sun.tools.javac.comp.Annotate;
import com.sun.tools.javac.comp.AttrContext;
import com.sun.tools.javac.comp.Check;
import com.sun.tools.javac.comp.Env;
import com.sun.tools.javac.comp.MemberEnter;
import com.sun.tools.javac.comp.Todo;
import com.sun.tools.javac.comp.TypeEnvs;
import com.sun.tools.javac.jvm.ClassReader;
import com.sun.tools.javac.main.Option;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.tree.TreeInfo;
import com.sun.tools.javac.tree.TreeMaker;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.JCDiagnostic;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.ListBuffer;
import com.sun.tools.javac.util.Log;
import com.sun.tools.javac.util.Name;
import com.sun.tools.javac.util.Names;
import com.sun.tools.javac.util.Options;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;

public class Enter
extends JCTree.Visitor {
    protected static final Context.Key<Enter> enterKey = new Context.Key();
    Log log;
    Symtab syms;
    Check chk;
    TreeMaker make;
    ClassReader reader;
    Annotate annotate;
    MemberEnter memberEnter;
    Types types;
    Lint lint;
    Names names;
    JavaFileManager fileManager;
    Option.PkgInfo pkginfoOpt;
    TypeEnvs typeEnvs;
    private final Todo todo;
    ListBuffer<Symbol.ClassSymbol> uncompleted;
    private JCTree.JCClassDecl predefClassDef;
    protected Env<AttrContext> env;
    Type result;

    public static Enter instance(Context context) {
        Enter enter = context.get(enterKey);
        if (enter == null) {
            enter = new Enter(context);
        }
        return enter;
    }

    protected Enter(Context context) {
        context.put(enterKey, this);
        this.log = Log.instance(context);
        this.reader = ClassReader.instance(context);
        this.make = TreeMaker.instance(context);
        this.syms = Symtab.instance(context);
        this.chk = Check.instance(context);
        this.memberEnter = MemberEnter.instance(context);
        this.types = Types.instance(context);
        this.annotate = Annotate.instance(context);
        this.lint = Lint.instance(context);
        this.names = Names.instance(context);
        this.predefClassDef = this.make.ClassDef(this.make.Modifiers(1L), this.syms.predefClass.name, List.nil(), null, List.nil(), List.nil());
        this.predefClassDef.sym = this.syms.predefClass;
        this.todo = Todo.instance(context);
        this.fileManager = context.get(JavaFileManager.class);
        Options options = Options.instance(context);
        this.pkginfoOpt = Option.PkgInfo.get(options);
        this.typeEnvs = TypeEnvs.instance(context);
    }

    public Env<AttrContext> getEnv(Symbol.TypeSymbol typeSymbol) {
        return this.typeEnvs.get(typeSymbol);
    }

    public Env<AttrContext> getClassEnv(Symbol.TypeSymbol typeSymbol) {
        Env<AttrContext> env;
        Env<AttrContext> env2 = env = this.getEnv(typeSymbol);
        while (((AttrContext)env2.info).lint == null) {
            env2 = env2.next;
        }
        ((AttrContext)env.info).lint = ((AttrContext)env2.info).lint.augment(typeSymbol);
        return env;
    }

    public Env<AttrContext> classEnv(JCTree.JCClassDecl jCClassDecl, Env<AttrContext> env) {
        Env<AttrContext> env2 = env.dup(jCClassDecl, ((AttrContext)env.info).dup(new Scope(jCClassDecl.sym)));
        env2.enclClass = jCClassDecl;
        env2.outer = env;
        ((AttrContext)env2.info).isSelfCall = false;
        ((AttrContext)env2.info).lint = null;
        return env2;
    }

    Env<AttrContext> topLevelEnv(JCTree.JCCompilationUnit jCCompilationUnit) {
        Env<AttrContext> env = new Env<AttrContext>(jCCompilationUnit, new AttrContext());
        env.toplevel = jCCompilationUnit;
        env.enclClass = this.predefClassDef;
        jCCompilationUnit.namedImportScope = new Scope.ImportScope(jCCompilationUnit.packge);
        jCCompilationUnit.starImportScope = new Scope.StarImportScope(jCCompilationUnit.packge);
        ((AttrContext)env.info).scope = jCCompilationUnit.namedImportScope;
        ((AttrContext)env.info).lint = this.lint;
        return env;
    }

    public Env<AttrContext> getTopLevelEnv(JCTree.JCCompilationUnit jCCompilationUnit) {
        Env<AttrContext> env = new Env<AttrContext>(jCCompilationUnit, new AttrContext());
        env.toplevel = jCCompilationUnit;
        env.enclClass = this.predefClassDef;
        ((AttrContext)env.info).scope = jCCompilationUnit.namedImportScope;
        ((AttrContext)env.info).lint = this.lint;
        return env;
    }

    Scope enterScope(Env<AttrContext> env) {
        return env.tree.hasTag(JCTree.Tag.CLASSDEF) ? ((JCTree.JCClassDecl)env.tree).sym.members_field : ((AttrContext)env.info).scope;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    Type classEnter(JCTree jCTree, Env<AttrContext> env) {
        Env<AttrContext> env2 = this.env;
        try {
            this.env = env;
            jCTree.accept(this);
            Type type = this.result;
            return type;
        } catch (Symbol.CompletionFailure completionFailure) {
            Type type = this.chk.completionError(jCTree.pos(), completionFailure);
            return type;
        } finally {
            this.env = env2;
        }
    }

    <T extends JCTree> List<Type> classEnter(List<T> list, Env<AttrContext> env) {
        ListBuffer<Type> listBuffer = new ListBuffer<Type>();
        List<Object> list2 = list;
        while (list2.nonEmpty()) {
            Type type = this.classEnter((JCTree)list2.head, env);
            if (type != null) {
                listBuffer.append(type);
            }
            list2 = list2.tail;
        }
        return listBuffer.toList();
    }

    @Override
    public void visitTopLevel(JCTree.JCCompilationUnit jCCompilationUnit) {
        JavaFileObject javaFileObject = this.log.useSource(jCCompilationUnit.sourcefile);
        boolean bl = false;
        boolean bl2 = jCCompilationUnit.sourcefile.isNameCompatible("package-info", JavaFileObject.Kind.SOURCE);
        if (jCCompilationUnit.pid != null) {
            jCCompilationUnit.packge = this.reader.enterPackage(TreeInfo.fullName(jCCompilationUnit.pid));
            if (jCCompilationUnit.packageAnnotations.nonEmpty() || this.pkginfoOpt == Option.PkgInfo.ALWAYS || jCCompilationUnit.docComments != null) {
                if (bl2) {
                    bl = true;
                } else if (jCCompilationUnit.packageAnnotations.nonEmpty()) {
                    this.log.error(((JCTree.JCAnnotation)jCCompilationUnit.packageAnnotations.head).pos(), "pkg.annotations.sb.in.package-info.java", new Object[0]);
                }
            }
        } else {
            jCCompilationUnit.packge = this.syms.unnamedPackage;
        }
        jCCompilationUnit.packge.complete();
        Env<AttrContext> env = this.topLevelEnv(jCCompilationUnit);
        if (bl2) {
            Object object;
            Env<AttrContext> env2 = this.typeEnvs.get(jCCompilationUnit.packge);
            if (env2 == null) {
                this.typeEnvs.put(jCCompilationUnit.packge, env);
            } else {
                object = env2.toplevel;
                if (!this.fileManager.isSameFile(jCCompilationUnit.sourcefile, ((JCTree.JCCompilationUnit)object).sourcefile)) {
                    this.log.warning(jCCompilationUnit.pid != null ? jCCompilationUnit.pid.pos() : null, "pkg-info.already.seen", jCCompilationUnit.packge);
                    if (bl || ((JCTree.JCCompilationUnit)object).packageAnnotations.isEmpty() && jCCompilationUnit.docComments != null && jCCompilationUnit.docComments.hasComment(jCCompilationUnit)) {
                        this.typeEnvs.put(jCCompilationUnit.packge, env);
                    }
                }
            }
            object = jCCompilationUnit.packge;
            while (object != null && ((Symbol)object).kind == 1) {
                ((Symbol)object).flags_field |= 0x800000L;
                object = ((Symbol)object).owner;
            }
            object = this.names.package_info;
            Symbol.ClassSymbol classSymbol = this.reader.enterClass((Name)object, jCCompilationUnit.packge);
            classSymbol.flatname = this.names.fromString(jCCompilationUnit.packge + "." + object);
            classSymbol.sourcefile = jCCompilationUnit.sourcefile;
            classSymbol.completer = null;
            classSymbol.members_field = new Scope(classSymbol);
            jCCompilationUnit.packge.package_info = classSymbol;
        }
        this.classEnter(jCCompilationUnit.defs, env);
        if (bl) {
            this.todo.append(env);
        }
        this.log.useSource(javaFileObject);
        this.result = null;
    }

    @Override
    public void visitClassDef(JCTree.JCClassDecl jCClassDecl) {
        Symbol.ClassSymbol classSymbol;
        AnnoConstruct annoConstruct;
        Object object;
        Symbol symbol = ((AttrContext)this.env.info).scope.owner;
        Scope scope = this.enterScope(this.env);
        if (symbol.kind == 1) {
            object = (Symbol.PackageSymbol)symbol;
            annoConstruct = object;
            while (annoConstruct != null && ((Symbol)annoConstruct).kind == 1) {
                ((Symbol)annoConstruct).flags_field |= 0x800000L;
                annoConstruct = ((Symbol)annoConstruct).owner;
            }
            classSymbol = this.reader.enterClass(jCClassDecl.name, (Symbol.TypeSymbol)object);
            ((Symbol.PackageSymbol)object).members().enterIfAbsent(classSymbol);
            if ((jCClassDecl.mods.flags & 1L) != 0L && !Enter.classNameMatchesFileName(classSymbol, this.env)) {
                this.log.error(jCClassDecl.pos(), "class.public.should.be.in.file", jCClassDecl.name);
            }
        } else {
            if (!jCClassDecl.name.isEmpty() && !this.chk.checkUniqueClassName(jCClassDecl.pos(), jCClassDecl.name, scope)) {
                this.result = null;
                return;
            }
            if (symbol.kind == 2) {
                classSymbol = this.reader.enterClass(jCClassDecl.name, (Symbol.TypeSymbol)symbol);
                if ((symbol.flags_field & 0x200L) != 0L) {
                    jCClassDecl.mods.flags |= 9L;
                }
            } else {
                classSymbol = this.reader.defineClass(jCClassDecl.name, symbol);
                classSymbol.flatname = this.chk.localClassName(classSymbol);
                if (!classSymbol.name.isEmpty()) {
                    this.chk.checkTransparentClass(jCClassDecl.pos(), classSymbol, ((AttrContext)this.env.info).scope);
                }
            }
        }
        jCClassDecl.sym = classSymbol;
        if (this.chk.compiled.get(classSymbol.flatname) != null) {
            this.duplicateClass(jCClassDecl.pos(), classSymbol);
            this.result = this.types.createErrorType(jCClassDecl.name, (Symbol.TypeSymbol)symbol, Type.noType);
            jCClassDecl.sym = (Symbol.ClassSymbol)this.result.tsym;
            return;
        }
        this.chk.compiled.put(classSymbol.flatname, classSymbol);
        scope.enter(classSymbol);
        object = this.classEnv(jCClassDecl, this.env);
        this.typeEnvs.put(classSymbol, (Env<AttrContext>)object);
        classSymbol.completer = this.memberEnter;
        classSymbol.flags_field = this.chk.checkFlags(jCClassDecl.pos(), jCClassDecl.mods.flags, classSymbol, jCClassDecl);
        classSymbol.sourcefile = this.env.toplevel.sourcefile;
        classSymbol.members_field = new Scope(classSymbol);
        annoConstruct = (Type.ClassType)classSymbol.type;
        if (symbol.kind != 1 && (classSymbol.flags_field & 8L) == 0L) {
            Symbol symbol2 = symbol;
            while ((symbol2.kind & 0x14) != 0 && (symbol2.flags_field & 8L) == 0L) {
                symbol2 = symbol2.owner;
            }
            if (symbol2.kind == 2) {
                ((Type.ClassType)annoConstruct).setEnclosingType(symbol2.type);
            }
        }
        ((Type.ClassType)annoConstruct).typarams_field = this.classEnter(jCClassDecl.typarams, (Env<AttrContext>)object);
        if (!classSymbol.isLocal() && this.uncompleted != null) {
            this.uncompleted.append(classSymbol);
        }
        this.classEnter(jCClassDecl.defs, (Env<AttrContext>)object);
        this.result = classSymbol.type;
    }

    private static boolean classNameMatchesFileName(Symbol.ClassSymbol classSymbol, Env<AttrContext> env) {
        return env.toplevel.sourcefile.isNameCompatible(classSymbol.name.toString(), JavaFileObject.Kind.SOURCE);
    }

    protected void duplicateClass(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol.ClassSymbol classSymbol) {
        this.log.error(diagnosticPosition, "duplicate.class", classSymbol.fullname);
    }

    @Override
    public void visitTypeParameter(JCTree.JCTypeParameter jCTypeParameter) {
        Type.TypeVar typeVar = jCTypeParameter.type != null ? (Type.TypeVar)jCTypeParameter.type : new Type.TypeVar(jCTypeParameter.name, ((AttrContext)this.env.info).scope.owner, this.syms.botType);
        jCTypeParameter.type = typeVar;
        if (this.chk.checkUnique(jCTypeParameter.pos(), typeVar.tsym, ((AttrContext)this.env.info).scope)) {
            ((AttrContext)this.env.info).scope.enter(typeVar.tsym);
        }
        this.result = typeVar;
    }

    @Override
    public void visitTree(JCTree jCTree) {
        this.result = null;
    }

    public void main(List<JCTree.JCCompilationUnit> list) {
        this.complete(list, null);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void complete(List<JCTree.JCCompilationUnit> list, Symbol.ClassSymbol classSymbol) {
        this.annotate.enterStart();
        ListBuffer<Symbol.ClassSymbol> listBuffer = this.uncompleted;
        if (this.memberEnter.completionEnabled) {
            this.uncompleted = new ListBuffer();
        }
        try {
            this.classEnter(list, null);
            if (this.memberEnter.completionEnabled) {
                while (this.uncompleted.nonEmpty()) {
                    Symbol.ClassSymbol classSymbol2 = this.uncompleted.next();
                    if (classSymbol == null || classSymbol == classSymbol2 || listBuffer == null) {
                        classSymbol2.complete();
                        continue;
                    }
                    listBuffer.append(classSymbol2);
                }
                for (JCTree.JCCompilationUnit jCCompilationUnit : list) {
                    if (jCCompilationUnit.starImportScope.elems != null) continue;
                    JavaFileObject javaFileObject = this.log.useSource(jCCompilationUnit.sourcefile);
                    Env<AttrContext> env = this.topLevelEnv(jCCompilationUnit);
                    this.memberEnter.memberEnter(jCCompilationUnit, env);
                    this.log.useSource(javaFileObject);
                }
            }
        } finally {
            this.uncompleted = listBuffer;
            this.annotate.enterDone();
        }
    }
}

