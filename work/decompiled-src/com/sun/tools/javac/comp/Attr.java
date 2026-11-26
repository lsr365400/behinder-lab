/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.comp;

import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.LambdaExpressionTree;
import com.sun.source.tree.MemberReferenceTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.TreeVisitor;
import com.sun.source.util.SimpleTreeVisitor;
import com.sun.tools.javac.code.AnnoConstruct;
import com.sun.tools.javac.code.Attribute;
import com.sun.tools.javac.code.BoundKind;
import com.sun.tools.javac.code.DeferredLintHandler;
import com.sun.tools.javac.code.Flags;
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
import com.sun.tools.javac.comp.AttrContext;
import com.sun.tools.javac.comp.Check;
import com.sun.tools.javac.comp.ConstFold;
import com.sun.tools.javac.comp.DeferredAttr;
import com.sun.tools.javac.comp.Enter;
import com.sun.tools.javac.comp.Env;
import com.sun.tools.javac.comp.Flow;
import com.sun.tools.javac.comp.Infer;
import com.sun.tools.javac.comp.MemberEnter;
import com.sun.tools.javac.comp.Resolve;
import com.sun.tools.javac.comp.TypeEnvs;
import com.sun.tools.javac.jvm.Target;
import com.sun.tools.javac.tree.EndPosTable;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.tree.TreeInfo;
import com.sun.tools.javac.tree.TreeMaker;
import com.sun.tools.javac.tree.TreeScanner;
import com.sun.tools.javac.tree.TreeTranslator;
import com.sun.tools.javac.util.Assert;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.Filter;
import com.sun.tools.javac.util.JCDiagnostic;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.ListBuffer;
import com.sun.tools.javac.util.Log;
import com.sun.tools.javac.util.Name;
import com.sun.tools.javac.util.Names;
import com.sun.tools.javac.util.Options;
import com.sun.tools.javac.util.Pair;
import com.sun.tools.javac.util.Warner;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import javax.lang.model.element.ElementKind;
import javax.tools.JavaFileObject;

public class Attr
extends JCTree.Visitor {
    protected static final Context.Key<Attr> attrKey = new Context.Key();
    final Names names;
    final Log log;
    final Symtab syms;
    final Resolve rs;
    final Infer infer;
    final DeferredAttr deferredAttr;
    final Check chk;
    final Flow flow;
    final MemberEnter memberEnter;
    final TreeMaker make;
    final ConstFold cfolder;
    final Enter enter;
    final Target target;
    final Types types;
    final JCDiagnostic.Factory diags;
    final Annotate annotate;
    final TypeAnnotations typeAnnotations;
    final DeferredLintHandler deferredLintHandler;
    final TypeEnvs typeEnvs;
    boolean relax;
    boolean allowPoly;
    boolean allowTypeAnnos;
    boolean allowGenerics;
    boolean allowVarargs;
    boolean allowEnums;
    boolean allowBoxing;
    boolean allowCovariantReturns;
    boolean allowLambda;
    boolean allowDefaultMethods;
    boolean allowStaticInterfaceMethods;
    boolean allowAnonOuterThis;
    boolean findDiamonds;
    static final boolean allowDiamondFinder = true;
    boolean useBeforeDeclarationWarning;
    boolean identifyLambdaCandidate;
    boolean allowStringsInSwitch;
    String sourceName;
    private TreeVisitor<Symbol, Env<AttrContext>> identAttributer = new IdentAttributer();
    private JCTree breakTree = null;
    final ResultInfo statInfo;
    final ResultInfo varInfo;
    final ResultInfo unknownAnyPolyInfo;
    final ResultInfo unknownExprInfo;
    final ResultInfo unknownTypeInfo;
    final ResultInfo unknownTypeExprInfo;
    final ResultInfo recoveryInfo;
    Env<AttrContext> env;
    ResultInfo resultInfo;
    Type result;
    JCTree noCheckTree;
    TreeTranslator removeClassParams = new TreeTranslator(){

        @Override
        public void visitTypeApply(JCTree.JCTypeApply jCTypeApply) {
            this.result = this.translate(jCTypeApply.clazz);
        }
    };
    static final TypeTag[] primitiveTags = new TypeTag[]{TypeTag.BYTE, TypeTag.CHAR, TypeTag.SHORT, TypeTag.INT, TypeTag.LONG, TypeTag.FLOAT, TypeTag.DOUBLE, TypeTag.BOOLEAN};
    Types.MapVisitor<JCDiagnostic.DiagnosticPosition> targetChecker = new Types.MapVisitor<JCDiagnostic.DiagnosticPosition>(){

        @Override
        public Type visitClassType(Type.ClassType classType, JCDiagnostic.DiagnosticPosition diagnosticPosition) {
            return classType.isIntersection() ? this.visitIntersectionClassType((Type.IntersectionClassType)classType, diagnosticPosition) : classType;
        }

        public Type visitIntersectionClassType(Type.IntersectionClassType intersectionClassType, JCDiagnostic.DiagnosticPosition diagnosticPosition) {
            Symbol symbol = Attr.this.types.findDescriptorSymbol(this.makeNotionalInterface(intersectionClassType));
            Type type = null;
            for (Type type2 : intersectionClassType.getExplicitComponents()) {
                Symbol.TypeSymbol typeSymbol = type2.tsym;
                if (Attr.this.types.isFunctionalInterface(typeSymbol) && Attr.this.types.findDescriptorSymbol(typeSymbol) == symbol) {
                    type = type2;
                    continue;
                }
                if (typeSymbol.isInterface() && (typeSymbol.flags() & 0x2000L) == 0L) continue;
                this.reportIntersectionError(diagnosticPosition, "not.an.intf.component", typeSymbol);
            }
            return type != null ? type : (Type)intersectionClassType.getExplicitComponents().head;
        }

        private Symbol.TypeSymbol makeNotionalInterface(Type.IntersectionClassType intersectionClassType) {
            ListBuffer<Type> listBuffer = new ListBuffer<Type>();
            ListBuffer<Type> listBuffer2 = new ListBuffer<Type>();
            for (Type type : intersectionClassType.interfaces_field) {
                if (type.isParameterized()) {
                    listBuffer.appendList(type.tsym.type.allparams());
                }
                listBuffer2.append(type.tsym.type);
            }
            Type.IntersectionClassType intersectionClassType2 = Attr.this.types.makeIntersectionType(listBuffer2.toList());
            intersectionClassType2.allparams_field = listBuffer.toList();
            intersectionClassType2.tsym.flags_field |= 0x200L;
            return intersectionClassType2.tsym;
        }

        private void reportIntersectionError(JCDiagnostic.DiagnosticPosition diagnosticPosition, String string, Object ... objectArray) {
            Attr.this.resultInfo.checkContext.report(diagnosticPosition, Attr.this.diags.fragment("bad.intersection.target.for.functional.expr", Attr.this.diags.fragment(string, objectArray)));
        }
    };
    private Map<Symbol.ClassSymbol, Symbol.MethodSymbol> clinits = new HashMap<Symbol.ClassSymbol, Symbol.MethodSymbol>();
    Warner noteWarner = new Warner();
    public static final Filter<Symbol> anyNonAbstractOrDefaultMethod = new Filter<Symbol>(){

        @Override
        public boolean accepts(Symbol symbol) {
            return symbol.kind == 16 && (symbol.flags() & 0x80000000400L) != 1024L;
        }
    };

    public static Attr instance(Context context) {
        Attr attr = context.get(attrKey);
        if (attr == null) {
            attr = new Attr(context);
        }
        return attr;
    }

    protected Attr(Context context) {
        context.put(attrKey, this);
        this.names = Names.instance(context);
        this.log = Log.instance(context);
        this.syms = Symtab.instance(context);
        this.rs = Resolve.instance(context);
        this.chk = Check.instance(context);
        this.flow = Flow.instance(context);
        this.memberEnter = MemberEnter.instance(context);
        this.make = TreeMaker.instance(context);
        this.enter = Enter.instance(context);
        this.infer = Infer.instance(context);
        this.deferredAttr = DeferredAttr.instance(context);
        this.cfolder = ConstFold.instance(context);
        this.target = Target.instance(context);
        this.types = Types.instance(context);
        this.diags = JCDiagnostic.Factory.instance(context);
        this.annotate = Annotate.instance(context);
        this.typeAnnotations = TypeAnnotations.instance(context);
        this.deferredLintHandler = DeferredLintHandler.instance(context);
        this.typeEnvs = TypeEnvs.instance(context);
        Options options = Options.instance(context);
        Source source2 = Source.instance(context);
        this.allowGenerics = source2.allowGenerics();
        this.allowVarargs = source2.allowVarargs();
        this.allowEnums = source2.allowEnums();
        this.allowBoxing = source2.allowBoxing();
        this.allowCovariantReturns = source2.allowCovariantReturns();
        this.allowAnonOuterThis = source2.allowAnonOuterThis();
        this.allowStringsInSwitch = source2.allowStringsInSwitch();
        this.allowPoly = source2.allowPoly();
        this.allowTypeAnnos = source2.allowTypeAnnotations();
        this.allowLambda = source2.allowLambda();
        this.allowDefaultMethods = source2.allowDefaultMethods();
        this.allowStaticInterfaceMethods = source2.allowStaticInterfaceMethods();
        this.sourceName = source2.name;
        this.relax = options.isSet("-retrofit") || options.isSet("-relax");
        this.findDiamonds = options.get("findDiamond") != null && source2.allowDiamond();
        this.useBeforeDeclarationWarning = options.isSet("useBeforeDeclarationWarning");
        this.identifyLambdaCandidate = options.getBoolean("identifyLambdaCandidate", false);
        this.statInfo = new ResultInfo(0, Type.noType);
        this.varInfo = new ResultInfo(4, Type.noType);
        this.unknownExprInfo = new ResultInfo(12, Type.noType);
        this.unknownAnyPolyInfo = new ResultInfo(12, Infer.anyPoly);
        this.unknownTypeInfo = new ResultInfo(2, Type.noType);
        this.unknownTypeExprInfo = new ResultInfo(14, Type.noType);
        this.recoveryInfo = new RecoveryInfo(this.deferredAttr.emptyDeferredAttrContext);
        this.noCheckTree = this.make.at(-1).Skip();
    }

    Type check(final JCTree jCTree, final Type type, final int n, final ResultInfo resultInfo) {
        Type type2;
        boolean bl;
        Infer.InferenceContext inferenceContext = resultInfo.checkContext.inferenceContext();
        boolean bl2 = bl = !type.hasTag(TypeTag.ERROR) && !resultInfo.pt.hasTag(TypeTag.METHOD) && !resultInfo.pt.hasTag(TypeTag.FORALL);
        if (bl && (n & ~resultInfo.pkind) != 0) {
            this.log.error(jCTree.pos(), "unexpected.type", Kinds.kindNames(resultInfo.pkind), Kinds.kindName(n));
            type2 = this.types.createErrorType(type);
        } else if (this.allowPoly && inferenceContext.free(type)) {
            type2 = bl ? resultInfo.pt : type;
            inferenceContext.addFreeTypeListener(List.of(type, resultInfo.pt), new Infer.FreeTypeListener(){

                @Override
                public void typesInferred(Infer.InferenceContext inferenceContext) {
                    ResultInfo resultInfo2 = resultInfo.dup(inferenceContext.asInstType(resultInfo.pt));
                    Attr.this.check(jCTree, inferenceContext.asInstType(type), n, resultInfo2);
                }
            });
        } else {
            Type type3 = type2 = bl ? resultInfo.check(jCTree, type) : type;
        }
        if (jCTree != this.noCheckTree) {
            jCTree.type = type2;
        }
        return type2;
    }

    boolean isAssignableAsBlankFinal(Symbol.VarSymbol varSymbol, Env<AttrContext> env) {
        Symbol symbol = ((AttrContext)env.info).scope.owner;
        return varSymbol.owner == symbol || (symbol.name == this.names.init || symbol.kind == 4 || (symbol.flags() & 0x100000L) != 0L) && varSymbol.owner == symbol.owner && (varSymbol.flags() & 8L) != 0L == Resolve.isStatic(env);
    }

    void checkAssignable(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol.VarSymbol varSymbol, JCTree jCTree, Env<AttrContext> env) {
        if (!((varSymbol.flags() & 0x10L) == 0L || (varSymbol.flags() & 0x40000L) == 0L && (jCTree == null || jCTree.hasTag(JCTree.Tag.IDENT) && TreeInfo.name(jCTree) == this.names._this) && this.isAssignableAsBlankFinal(varSymbol, env))) {
            if (varSymbol.isResourceVariable()) {
                this.log.error(diagnosticPosition, "try.resource.may.not.be.assigned", varSymbol);
            } else {
                this.log.error(diagnosticPosition, "cant.assign.val.to.final.var", varSymbol);
            }
        }
    }

    boolean isStaticReference(JCTree jCTree) {
        Symbol symbol;
        return !jCTree.hasTag(JCTree.Tag.SELECT) || (symbol = TreeInfo.symbol(((JCTree.JCFieldAccess)jCTree).selected)) != null && symbol.kind == 2;
    }

    static boolean isType(Symbol symbol) {
        return symbol != null && symbol.kind == 2;
    }

    Symbol thisSym(JCDiagnostic.DiagnosticPosition diagnosticPosition, Env<AttrContext> env) {
        return this.rs.resolveSelf(diagnosticPosition, env, env.enclClass.sym, this.names._this);
    }

    public Symbol attribIdent(JCTree jCTree, JCTree.JCCompilationUnit jCCompilationUnit) {
        Env<AttrContext> env = this.enter.topLevelEnv(jCCompilationUnit);
        env.enclClass = this.make.ClassDef(this.make.Modifiers(0L), this.syms.errSymbol.name, null, null, null, null);
        env.enclClass.sym = this.syms.errSymbol;
        return jCTree.accept(this.identAttributer, env);
    }

    public Type coerce(Type type, Type type2) {
        return this.cfolder.coerce(type, type2);
    }

    public Type attribType(JCTree jCTree, Symbol.TypeSymbol typeSymbol) {
        Env<AttrContext> env = this.typeEnvs.get(typeSymbol);
        Env<AttrContext> env2 = env.dup(jCTree, ((AttrContext)env.info).dup());
        return this.attribTree(jCTree, env2, this.unknownTypeInfo);
    }

    public Type attribImportQualifier(JCTree.JCImport jCImport, Env<AttrContext> env) {
        JCTree.JCFieldAccess jCFieldAccess = (JCTree.JCFieldAccess)jCImport.qualid;
        return this.attribTree(jCFieldAccess.selected, env, new ResultInfo(jCImport.staticImport ? 2 : 3, Type.noType));
    }

    public Env<AttrContext> attribExprToTree(JCTree jCTree, Env<AttrContext> env, JCTree jCTree2) {
        this.breakTree = jCTree2;
        JavaFileObject javaFileObject = this.log.useSource(env.toplevel.sourcefile);
        try {
            this.attribExpr(jCTree, env);
        } catch (BreakAttr breakAttr) {
            Env env2 = breakAttr.env;
            return env2;
        } catch (AssertionError assertionError) {
            if (((Throwable)((Object)assertionError)).getCause() instanceof BreakAttr) {
                Env env3 = ((BreakAttr)((Throwable)((Object)assertionError)).getCause()).env;
                return env3;
            }
            throw assertionError;
        } finally {
            this.breakTree = null;
            this.log.useSource(javaFileObject);
        }
        return env;
    }

    public Env<AttrContext> attribStatToTree(JCTree jCTree, Env<AttrContext> env, JCTree jCTree2) {
        this.breakTree = jCTree2;
        JavaFileObject javaFileObject = this.log.useSource(env.toplevel.sourcefile);
        try {
            this.attribStat(jCTree, env);
        } catch (BreakAttr breakAttr) {
            Env env2 = breakAttr.env;
            return env2;
        } catch (AssertionError assertionError) {
            if (((Throwable)((Object)assertionError)).getCause() instanceof BreakAttr) {
                Env env3 = ((BreakAttr)((Throwable)((Object)assertionError)).getCause()).env;
                return env3;
            }
            throw assertionError;
        } finally {
            this.breakTree = null;
            this.log.useSource(javaFileObject);
        }
        return env;
    }

    Type pt() {
        return this.resultInfo.pt;
    }

    int pkind() {
        return this.resultInfo.pkind;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    Type attribTree(JCTree jCTree, Env<AttrContext> env, ResultInfo resultInfo) {
        Env<AttrContext> env2 = this.env;
        ResultInfo resultInfo2 = this.resultInfo;
        try {
            this.env = env;
            this.resultInfo = resultInfo;
            jCTree.accept(this);
            if (jCTree == this.breakTree && resultInfo.checkContext.deferredAttrContext().mode == DeferredAttr.AttrMode.CHECK) {
                throw new BreakAttr(this.copyEnv(env));
            }
            Type type = this.result;
            return type;
        } catch (Symbol.CompletionFailure completionFailure) {
            jCTree.type = this.syms.errType;
            Type type = this.chk.completionError(jCTree.pos(), completionFailure);
            return type;
        } finally {
            this.env = env2;
            this.resultInfo = resultInfo2;
        }
    }

    Env<AttrContext> copyEnv(Env<AttrContext> env) {
        Env<AttrContext> env2 = env.dup(env.tree, ((AttrContext)env.info).dup(this.copyScope(((AttrContext)env.info).scope)));
        if (env2.outer != null) {
            env2.outer = this.copyEnv(env2.outer);
        }
        return env2;
    }

    Scope copyScope(Scope scope) {
        Scope scope2 = new Scope(scope.owner);
        List<Symbol> list = List.nil();
        while (scope != null) {
            Object object = scope.elems;
            while (object != null) {
                list = list.prepend(((Scope.Entry)object).sym);
                object = ((Scope.Entry)object).sibling;
            }
            scope = scope.next;
        }
        for (Symbol symbol : list) {
            scope2.enter(symbol);
        }
        return scope2;
    }

    public Type attribExpr(JCTree jCTree, Env<AttrContext> env, Type type) {
        return this.attribTree(jCTree, env, new ResultInfo(12, !type.hasTag(TypeTag.ERROR) ? type : Type.noType));
    }

    public Type attribExpr(JCTree jCTree, Env<AttrContext> env) {
        return this.attribTree(jCTree, env, this.unknownExprInfo);
    }

    public Type attribType(JCTree jCTree, Env<AttrContext> env) {
        Type type = this.attribType(jCTree, env, Type.noType);
        return type;
    }

    Type attribType(JCTree jCTree, Env<AttrContext> env, Type type) {
        Type type2 = this.attribTree(jCTree, env, new ResultInfo(2, type));
        return type2;
    }

    public Type attribStat(JCTree jCTree, Env<AttrContext> env) {
        return this.attribTree(jCTree, env, this.statInfo);
    }

    List<Type> attribExprs(List<JCTree.JCExpression> list, Env<AttrContext> env, Type type) {
        ListBuffer<Type> listBuffer = new ListBuffer<Type>();
        List<JCTree.JCExpression> list2 = list;
        while (list2.nonEmpty()) {
            listBuffer.append(this.attribExpr((JCTree)list2.head, env, type));
            list2 = list2.tail;
        }
        return listBuffer.toList();
    }

    <T extends JCTree> void attribStats(List<T> list, Env<AttrContext> env) {
        List<Object> list2 = list;
        while (list2.nonEmpty()) {
            this.attribStat((JCTree)list2.head, env);
            list2 = list2.tail;
        }
    }

    int attribArgs(int n, List<JCTree.JCExpression> list, Env<AttrContext> env, ListBuffer<Type> listBuffer) {
        int n2 = n;
        for (JCTree.JCExpression jCExpression : list) {
            Type type;
            if (this.allowPoly && this.deferredAttr.isDeferred(env, jCExpression)) {
                DeferredAttr deferredAttr = this.deferredAttr;
                deferredAttr.getClass();
                type = new DeferredAttr.DeferredType(deferredAttr, jCExpression, env);
                n2 |= 0x20;
            } else {
                type = this.chk.checkNonVoid(jCExpression, this.attribTree(jCExpression, env, this.unknownAnyPolyInfo));
            }
            listBuffer.append(type);
        }
        return n2;
    }

    List<Type> attribAnyTypes(List<JCTree.JCExpression> list, Env<AttrContext> env) {
        ListBuffer<Type> listBuffer = new ListBuffer<Type>();
        List<JCTree.JCExpression> list2 = list;
        while (list2.nonEmpty()) {
            listBuffer.append(this.attribType((JCTree)list2.head, env));
            list2 = list2.tail;
        }
        return listBuffer.toList();
    }

    List<Type> attribTypes(List<JCTree.JCExpression> list, Env<AttrContext> env) {
        List<Type> list2 = this.attribAnyTypes(list, env);
        return this.chk.checkRefTypes(list, list2);
    }

    void attribTypeVariables(List<JCTree.JCTypeParameter> list, Env<AttrContext> env) {
        for (JCTree.JCTypeParameter jCTypeParameter : list) {
            Type.TypeVar typeVar = (Type.TypeVar)jCTypeParameter.type;
            typeVar.tsym.flags_field |= 0x10000000L;
            typeVar.bound = Type.noType;
            if (!jCTypeParameter.bounds.isEmpty()) {
                List<Type> list2 = List.of(this.attribType((JCTree)jCTypeParameter.bounds.head, env));
                for (JCTree.JCExpression jCExpression : jCTypeParameter.bounds.tail) {
                    list2 = list2.prepend(this.attribType((JCTree)jCExpression, env));
                }
                this.types.setBounds(typeVar, list2.reverse());
            } else {
                this.types.setBounds(typeVar, List.of(this.syms.objectType));
            }
            typeVar.tsym.flags_field &= 0xFFFFFFFFEFFFFFFFL;
        }
        for (JCTree.JCTypeParameter jCTypeParameter : list) {
            this.chk.checkNonCyclic(jCTypeParameter.pos(), (Type.TypeVar)jCTypeParameter.type);
        }
    }

    void attribAnnotationTypes(List<JCTree.JCAnnotation> list, Env<AttrContext> env) {
        List<JCTree.JCAnnotation> list2 = list;
        while (list2.nonEmpty()) {
            JCTree.JCAnnotation jCAnnotation = (JCTree.JCAnnotation)list2.head;
            this.attribType(jCAnnotation.annotationType, env);
            list2 = list2.tail;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public Object attribLazyConstantValue(Env<AttrContext> env, JCTree.JCVariableDecl jCVariableDecl, Type type) {
        JCDiagnostic.DiagnosticPosition diagnosticPosition = this.deferredLintHandler.setPos(jCVariableDecl.pos());
        try {
            this.memberEnter.typeAnnotate(jCVariableDecl.init, env, null, jCVariableDecl.pos());
            this.annotate.flush();
            Type type2 = this.attribExpr(jCVariableDecl.init, env, type);
            if (type2.constValue() != null) {
                Object object = this.coerce(type2, type).constValue();
                return object;
            }
            Object var6_7 = null;
            return var6_7;
        } finally {
            this.deferredLintHandler.setPos(diagnosticPosition);
        }
    }

    Type attribBase(JCTree jCTree, Env<AttrContext> env, boolean bl, boolean bl2, boolean bl3) {
        Type type = jCTree.type != null ? jCTree.type : this.attribType(jCTree, env);
        return this.checkBase(type, jCTree, env, bl, bl2, bl3);
    }

    Type checkBase(Type type, JCTree jCTree, Env<AttrContext> env, boolean bl, boolean bl2, boolean bl3) {
        if (type.tsym.isAnonymous()) {
            this.log.error(jCTree.pos(), "cant.inherit.from.anon", new Object[0]);
            return this.types.createErrorType(type);
        }
        if (type.isErroneous()) {
            return type;
        }
        if (type.hasTag(TypeTag.TYPEVAR) && !bl && !bl2) {
            if (type.getUpperBound() == null) {
                this.log.error(jCTree.pos(), "illegal.forward.ref", new Object[0]);
                return this.types.createErrorType(type);
            }
        } else {
            type = this.chk.checkClassType(jCTree.pos(), type, bl3 | !this.allowGenerics);
        }
        if (bl2 && (type.tsym.flags() & 0x200L) == 0L) {
            this.log.error(jCTree.pos(), "intf.expected.here", new Object[0]);
            return this.types.createErrorType(type);
        }
        if (bl3 && bl && (type.tsym.flags() & 0x200L) != 0L) {
            this.log.error(jCTree.pos(), "no.intf.expected.here", new Object[0]);
            return this.types.createErrorType(type);
        }
        if (bl3 && (type.tsym.flags() & 0x10L) != 0L) {
            this.log.error(jCTree.pos(), "cant.inherit.from.final", type.tsym);
        }
        this.chk.checkNonCyclic(jCTree.pos(), type);
        return type;
    }

    Type attribIdentAsEnumType(Env<AttrContext> env, JCTree.JCIdent jCIdent) {
        Assert.check((env.enclClass.sym.flags() & 0x4000L) != 0L);
        jCIdent.type = ((AttrContext)env.info).scope.owner.type;
        jCIdent.sym = ((AttrContext)env.info).scope.owner;
        return jCIdent.type;
    }

    @Override
    public void visitClassDef(JCTree.JCClassDecl jCClassDecl) {
        if ((((AttrContext)this.env.info).scope.owner.kind & 0x14) != 0) {
            this.enter.classEnter(jCClassDecl, this.env);
        } else if (this.env.tree.hasTag(JCTree.Tag.NEWCLASS) && TreeInfo.isInAnnotation(this.env, jCClassDecl)) {
            this.enter.classEnter(jCClassDecl, this.env);
        }
        Symbol.ClassSymbol classSymbol = jCClassDecl.sym;
        if (classSymbol == null) {
            this.result = null;
        } else {
            classSymbol.complete();
            if (((AttrContext)this.env.info).isSelfCall && this.env.tree.hasTag(JCTree.Tag.NEWCLASS) && ((JCTree.JCNewClass)this.env.tree).encl == null) {
                classSymbol.flags_field |= 0x400000L;
            }
            this.attribClass(jCClassDecl.pos(), classSymbol);
            this.result = jCClassDecl.type = classSymbol.type;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void visitMethodDef(JCTree.JCMethodDecl jCMethodDecl) {
        Symbol.MethodSymbol methodSymbol = jCMethodDecl.sym;
        boolean bl = (methodSymbol.flags() & 0x80000000000L) != 0L;
        Lint lint = ((AttrContext)this.env.info).lint.augment(methodSymbol);
        Lint lint2 = this.chk.setLint(lint);
        Symbol.MethodSymbol methodSymbol2 = this.chk.setMethod(methodSymbol);
        try {
            this.deferredLintHandler.flush(jCMethodDecl.pos());
            this.chk.checkDeprecatedAnnotation(jCMethodDecl.pos(), methodSymbol);
            Env<AttrContext> env = this.memberEnter.methodEnv(jCMethodDecl, this.env);
            ((AttrContext)env.info).lint = lint;
            this.attribStats(jCMethodDecl.typarams, env);
            if (methodSymbol.isStatic()) {
                this.chk.checkHideClashes(jCMethodDecl.pos(), this.env.enclClass.type, methodSymbol);
            } else {
                this.chk.checkOverrideClashes(jCMethodDecl.pos(), this.env.enclClass.type, methodSymbol);
            }
            this.chk.checkOverride(jCMethodDecl, methodSymbol);
            if (bl && this.types.overridesObjectMethod(methodSymbol.enclClass(), methodSymbol)) {
                this.log.error(jCMethodDecl, "default.overrides.object.member", methodSymbol.name, Kinds.kindName(methodSymbol.location()), methodSymbol.location());
            }
            Object object = jCMethodDecl.typarams;
            while (((List)object).nonEmpty()) {
                ((AttrContext)env.info).scope.enterIfAbsent(((JCTree.JCTypeParameter)((List)object).head).type.tsym);
                object = ((List)object).tail;
            }
            object = this.env.enclClass.sym;
            if ((((Symbol.ClassSymbol)object).flags() & 0x2000L) != 0L && jCMethodDecl.params.nonEmpty()) {
                this.log.error(((JCTree.JCVariableDecl)jCMethodDecl.params.head).pos(), "intf.annotation.members.cant.have.params", new Object[0]);
            }
            Object object2 = jCMethodDecl.params;
            while (((List)object2).nonEmpty()) {
                this.attribStat((JCTree)((List)object2).head, env);
                object2 = ((List)object2).tail;
            }
            this.chk.checkVarargsMethodDecl(env, jCMethodDecl);
            this.chk.validate(jCMethodDecl.typarams, env);
            if (jCMethodDecl.restype != null && !jCMethodDecl.restype.type.hasTag(TypeTag.VOID)) {
                this.chk.validate(jCMethodDecl.restype, env);
            }
            if (jCMethodDecl.recvparam != null) {
                object2 = this.memberEnter.methodEnv(jCMethodDecl, this.env);
                this.attribType((JCTree)jCMethodDecl.recvparam, (Env<AttrContext>)object2);
                this.chk.validate(jCMethodDecl.recvparam, (Env<AttrContext>)object2);
            }
            if ((((Symbol.ClassSymbol)object).flags() & 0x2000L) != 0L) {
                if (jCMethodDecl.thrown.nonEmpty()) {
                    this.log.error(((JCTree.JCExpression)jCMethodDecl.thrown.head).pos(), "throws.not.allowed.in.intf.annotation", new Object[0]);
                }
                if (jCMethodDecl.typarams.nonEmpty()) {
                    this.log.error(((JCTree.JCTypeParameter)jCMethodDecl.typarams.head).pos(), "intf.annotation.members.cant.have.type.params", new Object[0]);
                }
                this.chk.validateAnnotationType(jCMethodDecl.restype);
                this.chk.validateAnnotationMethod(jCMethodDecl.pos(), methodSymbol);
            }
            object2 = jCMethodDecl.thrown;
            while (((List)object2).nonEmpty()) {
                this.chk.checkType(((JCTree.JCExpression)((List)object2).head).pos(), ((JCTree.JCExpression)((List)object2).head).type, this.syms.throwableType);
                object2 = ((List)object2).tail;
            }
            if (jCMethodDecl.body == null) {
                if (bl || (jCMethodDecl.sym.flags() & 0x500L) == 0L && !this.relax) {
                    this.log.error(jCMethodDecl.pos(), "missing.meth.body.or.decl.abstract", new Object[0]);
                }
                if (jCMethodDecl.defaultValue != null && (((Symbol.ClassSymbol)object).flags() & 0x2000L) == 0L) {
                    this.log.error(jCMethodDecl.pos(), "default.allowed.in.intf.annotation.member", new Object[0]);
                }
            } else if ((jCMethodDecl.sym.flags() & 0x400L) != 0L && !bl) {
                if ((((Symbol.ClassSymbol)object).flags() & 0x200L) != 0L) {
                    this.log.error(jCMethodDecl.body.pos(), "intf.meth.cant.have.body", new Object[0]);
                } else {
                    this.log.error(jCMethodDecl.pos(), "abstract.meth.cant.have.body", new Object[0]);
                }
            } else if ((jCMethodDecl.mods.flags & 0x100L) != 0L) {
                this.log.error(jCMethodDecl.pos(), "native.meth.cant.have.body", new Object[0]);
            } else {
                if (jCMethodDecl.name == this.names.init && ((Symbol.ClassSymbol)object).type != this.syms.objectType) {
                    object2 = jCMethodDecl.body;
                    if (((JCTree.JCBlock)object2).stats.isEmpty() || !TreeInfo.isSelfCall((JCTree)((JCTree.JCBlock)object2).stats.head)) {
                        ((JCTree.JCBlock)object2).stats = ((JCTree.JCBlock)object2).stats.prepend(this.memberEnter.SuperCall(this.make.at(((JCTree.JCBlock)object2).pos), List.nil(), List.nil(), false));
                    } else if ((this.env.enclClass.sym.flags() & 0x4000L) != 0L && (jCMethodDecl.mods.flags & 0x1000000000L) == 0L && TreeInfo.isSuperCall((JCTree)((JCTree.JCBlock)object2).stats.head)) {
                        this.log.error(((JCTree.JCStatement)jCMethodDecl.body.stats.head).pos(), "call.to.super.not.allowed.in.enum.ctor", this.env.enclClass.sym);
                    }
                }
                this.memberEnter.typeAnnotate(jCMethodDecl.body, env, methodSymbol, null);
                this.annotate.flush();
                this.attribStat(jCMethodDecl.body, env);
            }
            ((AttrContext)env.info).scope.leave();
            this.result = jCMethodDecl.type = methodSymbol.type;
        } finally {
            this.chk.setLint(lint2);
            this.chk.setMethod(methodSymbol2);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void visitVarDef(JCTree.JCVariableDecl jCVariableDecl) {
        if (((AttrContext)this.env.info).scope.owner.kind == 16) {
            if (jCVariableDecl.sym != null) {
                ((AttrContext)this.env.info).scope.enter(jCVariableDecl.sym);
            } else {
                try {
                    this.annotate.enterStart();
                    this.memberEnter.memberEnter(jCVariableDecl, this.env);
                } finally {
                    this.annotate.enterDone();
                }
            }
        } else if (jCVariableDecl.init != null) {
            this.memberEnter.typeAnnotate(jCVariableDecl.init, this.env, jCVariableDecl.sym, jCVariableDecl.pos());
            this.annotate.flush();
        }
        Symbol.VarSymbol varSymbol = jCVariableDecl.sym;
        Lint lint = ((AttrContext)this.env.info).lint.augment(varSymbol);
        Lint lint2 = this.chk.setLint(lint);
        boolean bl = this.env.tree.hasTag(JCTree.Tag.LAMBDA) && ((JCTree.JCLambda)this.env.tree).paramKind == JCTree.JCLambda.ParameterKind.IMPLICIT && (jCVariableDecl.sym.flags() & 0x200000000L) != 0L;
        this.chk.validate(jCVariableDecl.vartype, this.env, !bl);
        try {
            varSymbol.getConstValue();
            this.deferredLintHandler.flush(jCVariableDecl.pos());
            this.chk.checkDeprecatedAnnotation(jCVariableDecl.pos(), varSymbol);
            if (!(jCVariableDecl.init == null || (varSymbol.flags_field & 0x10L) != 0L && this.memberEnter.needsLazyConstValue(jCVariableDecl.init))) {
                Env<AttrContext> env = this.memberEnter.initEnv(jCVariableDecl, this.env);
                ((AttrContext)env.info).lint = lint;
                ((AttrContext)env.info).enclVar = varSymbol;
                this.attribExpr(jCVariableDecl.init, env, varSymbol.type);
            }
            this.result = jCVariableDecl.type = varSymbol.type;
        } finally {
            this.chk.setLint(lint2);
        }
    }

    @Override
    public void visitSkip(JCTree.JCSkip jCSkip) {
        this.result = null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void visitBlock(JCTree.JCBlock jCBlock) {
        if (((AttrContext)this.env.info).scope.owner.kind == 2) {
            Env<AttrContext> env = this.env.dup(jCBlock, ((AttrContext)this.env.info).dup(((AttrContext)this.env.info).scope.dupUnshared()));
            ((AttrContext)env.info).scope.owner = new Symbol.MethodSymbol(jCBlock.flags | 0x100000L | ((AttrContext)this.env.info).scope.owner.flags() & 0x800L, this.names.empty, null, ((AttrContext)this.env.info).scope.owner);
            if ((jCBlock.flags & 8L) != 0L) {
                ++((AttrContext)env.info).staticLevel;
            }
            this.memberEnter.typeAnnotate(jCBlock, env, ((AttrContext)env.info).scope.owner, null);
            this.annotate.flush();
            Symbol.ClassSymbol classSymbol = (Symbol.ClassSymbol)((AttrContext)this.env.info).scope.owner;
            List<Attribute.TypeCompound> list = ((AttrContext)env.info).scope.owner.getRawTypeAttributes();
            if ((jCBlock.flags & 8L) != 0L) {
                classSymbol.appendClassInitTypeAttributes(list);
            } else {
                classSymbol.appendInitTypeAttributes(list);
            }
            this.attribStats(jCBlock.stats, env);
        } else {
            Env<AttrContext> env = this.env.dup(jCBlock, ((AttrContext)this.env.info).dup(((AttrContext)this.env.info).scope.dup()));
            try {
                this.attribStats(jCBlock.stats, env);
            } finally {
                ((AttrContext)env.info).scope.leave();
            }
        }
        this.result = null;
    }

    @Override
    public void visitDoLoop(JCTree.JCDoWhileLoop jCDoWhileLoop) {
        this.attribStat(jCDoWhileLoop.body, this.env.dup(jCDoWhileLoop));
        this.attribExpr(jCDoWhileLoop.cond, this.env, this.syms.booleanType);
        this.result = null;
    }

    @Override
    public void visitWhileLoop(JCTree.JCWhileLoop jCWhileLoop) {
        this.attribExpr(jCWhileLoop.cond, this.env, this.syms.booleanType);
        this.attribStat(jCWhileLoop.body, this.env.dup(jCWhileLoop));
        this.result = null;
    }

    @Override
    public void visitForLoop(JCTree.JCForLoop jCForLoop) {
        Env<AttrContext> env = this.env.dup(this.env.tree, ((AttrContext)this.env.info).dup(((AttrContext)this.env.info).scope.dup()));
        try {
            this.attribStats(jCForLoop.init, env);
            if (jCForLoop.cond != null) {
                this.attribExpr(jCForLoop.cond, env, this.syms.booleanType);
            }
            env.tree = jCForLoop;
            this.attribStats(jCForLoop.step, env);
            this.attribStat(jCForLoop.body, env);
            this.result = null;
        } finally {
            ((AttrContext)env.info).scope.leave();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void visitForeachLoop(JCTree.JCEnhancedForLoop jCEnhancedForLoop) {
        Env<AttrContext> env = this.env.dup(this.env.tree, ((AttrContext)this.env.info).dup(((AttrContext)this.env.info).scope.dup()));
        try {
            Type type = this.types.cvarUpperBound(this.attribExpr(jCEnhancedForLoop.expr, env));
            this.attribStat(jCEnhancedForLoop.var, env);
            this.chk.checkNonVoid(jCEnhancedForLoop.pos(), type);
            Type type2 = this.types.elemtype(type);
            if (type2 == null) {
                Type type3 = this.types.asSuper(type, this.syms.iterableType.tsym);
                if (type3 == null) {
                    this.log.error(jCEnhancedForLoop.expr.pos(), "foreach.not.applicable.to.type", type, this.diags.fragment("type.req.array.or.iterable", new Object[0]));
                    type2 = this.types.createErrorType(type);
                } else {
                    List<Type> list = type3.allparams();
                    type2 = list.isEmpty() ? this.syms.objectType : this.types.wildUpperBound((Type)list.head);
                }
            }
            this.chk.checkType(jCEnhancedForLoop.expr.pos(), type2, jCEnhancedForLoop.var.sym.type);
            env.tree = jCEnhancedForLoop;
            this.attribStat(jCEnhancedForLoop.body, env);
            this.result = null;
        } finally {
            ((AttrContext)env.info).scope.leave();
        }
    }

    @Override
    public void visitLabelled(JCTree.JCLabeledStatement jCLabeledStatement) {
        Env<AttrContext> env = this.env;
        while (env != null && !env.tree.hasTag(JCTree.Tag.CLASSDEF)) {
            if (env.tree.hasTag(JCTree.Tag.LABELLED) && ((JCTree.JCLabeledStatement)env.tree).label == jCLabeledStatement.label) {
                this.log.error(jCLabeledStatement.pos(), "label.already.in.use", jCLabeledStatement.label);
                break;
            }
            env = env.next;
        }
        this.attribStat(jCLabeledStatement.body, this.env.dup(jCLabeledStatement));
        this.result = null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void visitSwitch(JCTree.JCSwitch jCSwitch) {
        Type type = this.attribExpr(jCSwitch.selector, this.env);
        Env<AttrContext> env = this.env.dup(jCSwitch, ((AttrContext)this.env.info).dup(((AttrContext)this.env.info).scope.dup()));
        try {
            boolean bl = this.allowEnums && (type.tsym.flags() & 0x4000L) != 0L;
            boolean bl2 = false;
            if (this.types.isSameType(type, this.syms.stringType)) {
                if (this.allowStringsInSwitch) {
                    bl2 = true;
                } else {
                    this.log.error(jCSwitch.selector.pos(), "string.switch.not.supported.in.source", this.sourceName);
                }
            }
            if (!bl && !bl2) {
                type = this.chk.checkType(jCSwitch.selector.pos(), type, this.syms.intType);
            }
            HashSet<Object> hashSet = new HashSet<Object>();
            boolean bl3 = false;
            List<JCTree.JCCase> list = jCSwitch.cases;
            while (list.nonEmpty()) {
                JCTree.JCCase jCCase = (JCTree.JCCase)list.head;
                Env<AttrContext> env2 = env.dup(jCCase, ((AttrContext)this.env.info).dup(((AttrContext)env.info).scope.dup()));
                try {
                    if (jCCase.pat != null) {
                        AnnoConstruct annoConstruct;
                        if (bl) {
                            annoConstruct = this.enumConstant(jCCase.pat, type);
                            if (annoConstruct == null) {
                                this.log.error(jCCase.pat.pos(), "enum.label.must.be.unqualified.enum", new Object[0]);
                            } else if (!hashSet.add(annoConstruct)) {
                                this.log.error(jCCase.pos(), "duplicate.case.label", new Object[0]);
                            }
                        } else {
                            annoConstruct = this.attribExpr(jCCase.pat, env, type);
                            if (!((Type)annoConstruct).hasTag(TypeTag.ERROR)) {
                                if (((Type)annoConstruct).constValue() == null) {
                                    this.log.error(jCCase.pat.pos(), bl2 ? "string.const.req" : "const.expr.req", new Object[0]);
                                } else if (hashSet.contains(((Type)annoConstruct).constValue())) {
                                    this.log.error(jCCase.pos(), "duplicate.case.label", new Object[0]);
                                } else {
                                    hashSet.add(((Type)annoConstruct).constValue());
                                }
                            }
                        }
                    } else if (bl3) {
                        this.log.error(jCCase.pos(), "duplicate.default.label", new Object[0]);
                    } else {
                        bl3 = true;
                    }
                    this.attribStats(jCCase.stats, env2);
                } finally {
                    ((AttrContext)env2.info).scope.leave();
                    Attr.addVars(jCCase.stats, ((AttrContext)env.info).scope);
                }
                list = list.tail;
            }
            this.result = null;
        } finally {
            ((AttrContext)env.info).scope.leave();
        }
    }

    private static void addVars(List<JCTree.JCStatement> list, Scope scope) {
        while (list.nonEmpty()) {
            JCTree jCTree = (JCTree)list.head;
            if (jCTree.hasTag(JCTree.Tag.VARDEF)) {
                scope.enter(((JCTree.JCVariableDecl)jCTree).sym);
            }
            list = list.tail;
        }
    }

    private Symbol enumConstant(JCTree jCTree, Type type) {
        if (!jCTree.hasTag(JCTree.Tag.IDENT)) {
            this.log.error(jCTree.pos(), "enum.label.must.be.unqualified.enum", new Object[0]);
            return this.syms.errSymbol;
        }
        JCTree.JCIdent jCIdent = (JCTree.JCIdent)jCTree;
        Name name = jCIdent.name;
        Scope.Entry entry = type.tsym.members().lookup(name);
        while (entry.scope != null) {
            if (entry.sym.kind == 4) {
                Symbol symbol = jCIdent.sym = entry.sym;
                ((Symbol.VarSymbol)symbol).getConstValue();
                jCIdent.type = symbol.type;
                return (symbol.flags_field & 0x4000L) == 0L ? null : symbol;
            }
            entry = entry.next();
        }
        return null;
    }

    @Override
    public void visitSynchronized(JCTree.JCSynchronized jCSynchronized) {
        this.chk.checkRefType(jCSynchronized.pos(), this.attribExpr(jCSynchronized.lock, this.env));
        this.attribStat(jCSynchronized.body, this.env);
        this.result = null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void visitTry(JCTree.JCTry jCTry) {
        Env<AttrContext> env = this.env.dup(jCTry, ((AttrContext)this.env.info).dup(((AttrContext)this.env.info).scope.dup()));
        try {
            Object object;
            Object object2;
            boolean bl = jCTry.resources.nonEmpty();
            Env<AttrContext> env2 = bl ? this.env.dup(jCTry, ((AttrContext)env.info).dup(((AttrContext)env.info).scope.dup())) : env;
            try {
                for (JCTree jCTree : jCTry.resources) {
                    object2 = new Check.NestedCheckContext(this.resultInfo.checkContext){

                        @Override
                        public void report(JCDiagnostic.DiagnosticPosition diagnosticPosition, JCDiagnostic jCDiagnostic) {
                            Attr.this.chk.basicHandler.report(diagnosticPosition, Attr.this.diags.fragment("try.not.applicable.to.type", jCDiagnostic));
                        }
                    };
                    object = new ResultInfo(12, this.syms.autoCloseableType, (Check.CheckContext)object2);
                    if (jCTree.hasTag(JCTree.Tag.VARDEF)) {
                        this.attribStat(jCTree, env2);
                        ((ResultInfo)object).check(jCTree, jCTree.type);
                        this.checkAutoCloseable(jCTree.pos(), env, jCTree.type);
                        Symbol.VarSymbol varSymbol = ((JCTree.JCVariableDecl)jCTree).sym;
                        varSymbol.setData((Object)ElementKind.RESOURCE_VARIABLE);
                        continue;
                    }
                    this.attribTree(jCTree, env2, (ResultInfo)object);
                }
                this.attribStat(jCTry.body, env2);
            } finally {
                if (bl) {
                    ((AttrContext)env2.info).scope.leave();
                }
            }
            List list = jCTry.catchers;
            while (list.nonEmpty()) {
                JCTree jCTree;
                jCTree = (JCTree.JCCatch)list.head;
                object2 = env.dup(jCTree, ((AttrContext)env.info).dup(((AttrContext)env.info).scope.dup()));
                try {
                    object = this.attribStat(((JCTree.JCCatch)jCTree).param, (Env<AttrContext>)object2);
                    if (TreeInfo.isMultiCatch((JCTree.JCCatch)jCTree)) {
                        ((JCTree.JCCatch)jCTree).param.sym.flags_field |= 0x8000000010L;
                    }
                    if (((JCTree.JCCatch)jCTree).param.sym.kind == 4) {
                        ((JCTree.JCCatch)jCTree).param.sym.setData((Object)ElementKind.EXCEPTION_PARAMETER);
                    }
                    this.chk.checkType(((JCTree.JCCatch)jCTree).param.vartype.pos(), this.chk.checkClassType(((JCTree.JCCatch)jCTree).param.vartype.pos(), (Type)object), this.syms.throwableType);
                    this.attribStat(((JCTree.JCCatch)jCTree).body, (Env<AttrContext>)object2);
                } finally {
                    ((AttrContext)((Env)object2).info).scope.leave();
                }
                list = list.tail;
            }
            if (jCTry.finalizer != null) {
                this.attribStat(jCTry.finalizer, env);
            }
            this.result = null;
        } finally {
            ((AttrContext)env.info).scope.leave();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void checkAutoCloseable(JCDiagnostic.DiagnosticPosition diagnosticPosition, Env<AttrContext> env, Type type) {
        if (!type.isErroneous() && this.types.asSuper(type, this.syms.autoCloseableType.tsym) != null && !this.types.isSameType(type, this.syms.autoCloseableType)) {
            Symbol symbol = this.syms.noSymbol;
            Log.DiscardDiagnosticHandler discardDiagnosticHandler = new Log.DiscardDiagnosticHandler(this.log);
            try {
                symbol = this.rs.resolveQualifiedMethod(diagnosticPosition, env, type, this.names.close, List.nil(), List.nil());
            } finally {
                this.log.popDiagnosticHandler(discardDiagnosticHandler);
            }
            if (symbol.kind == 16 && symbol.overrides(this.syms.autoCloseableClose, type.tsym, this.types, true) && this.chk.isHandled(this.syms.interruptedExceptionType, this.types.memberType(type, symbol).getThrownTypes()) && ((AttrContext)env.info).lint.isEnabled(Lint.LintCategory.TRY)) {
                this.log.warning(Lint.LintCategory.TRY, diagnosticPosition, "try.resource.throws.interrupted.exc", type);
            }
        }
    }

    @Override
    public void visitConditional(JCTree.JCConditional jCConditional) {
        Type type;
        Type type2 = this.attribExpr(jCConditional.cond, this.env, this.syms.booleanType);
        JCTree.JCPolyExpression.PolyKind polyKind = jCConditional.polyKind = !this.allowPoly || this.pt().hasTag(TypeTag.NONE) && this.pt() != Type.recoveryType || this.isBooleanOrNumeric(this.env, jCConditional) ? JCTree.JCPolyExpression.PolyKind.STANDALONE : JCTree.JCPolyExpression.PolyKind.POLY;
        if (jCConditional.polyKind == JCTree.JCPolyExpression.PolyKind.POLY && this.resultInfo.pt.hasTag(TypeTag.VOID)) {
            this.resultInfo.checkContext.report(jCConditional, this.diags.fragment("conditional.target.cant.be.void", new Object[0]));
            this.result = jCConditional.type = this.types.createErrorType(this.resultInfo.pt);
            return;
        }
        ResultInfo resultInfo = jCConditional.polyKind == JCTree.JCPolyExpression.PolyKind.STANDALONE ? this.unknownExprInfo : this.resultInfo.dup(new Check.NestedCheckContext(this.resultInfo.checkContext){

            @Override
            public void report(JCDiagnostic.DiagnosticPosition diagnosticPosition, JCDiagnostic jCDiagnostic) {
                this.enclosingContext.report(diagnosticPosition, Attr.this.diags.fragment("incompatible.type.in.conditional", jCDiagnostic));
            }
        });
        Type type3 = this.attribTree(jCConditional.truepart, this.env, resultInfo);
        Type type4 = this.attribTree(jCConditional.falsepart, this.env, resultInfo);
        Type type5 = type = jCConditional.polyKind == JCTree.JCPolyExpression.PolyKind.STANDALONE ? this.condType(jCConditional, type3, type4) : this.pt();
        if (type2.constValue() != null && type3.constValue() != null && type4.constValue() != null && !type.hasTag(TypeTag.NONE)) {
            type = this.cfolder.coerce(type2.isTrue() ? type3 : type4, type);
        }
        this.result = this.check(jCConditional, type, 12, this.resultInfo);
    }

    private boolean isBooleanOrNumeric(Env<AttrContext> env, JCTree.JCExpression jCExpression) {
        switch (jCExpression.getTag()) {
            case LITERAL: {
                return ((JCTree.JCLiteral)jCExpression).typetag.isSubRangeOf(TypeTag.DOUBLE) || ((JCTree.JCLiteral)jCExpression).typetag == TypeTag.BOOLEAN || ((JCTree.JCLiteral)jCExpression).typetag == TypeTag.BOT;
            }
            case LAMBDA: 
            case REFERENCE: {
                return false;
            }
            case PARENS: {
                return this.isBooleanOrNumeric(env, ((JCTree.JCParens)jCExpression).expr);
            }
            case CONDEXPR: {
                JCTree.JCConditional jCConditional = (JCTree.JCConditional)jCExpression;
                return this.isBooleanOrNumeric(env, jCConditional.truepart) && this.isBooleanOrNumeric(env, jCConditional.falsepart);
            }
            case APPLY: {
                JCTree.JCMethodInvocation jCMethodInvocation = (JCTree.JCMethodInvocation)this.deferredAttr.attribSpeculative(jCExpression, env, this.unknownExprInfo);
                Type type = TreeInfo.symbol((JCTree)jCMethodInvocation.meth).type.getReturnType();
                return this.types.unboxedTypeOrType(type).isPrimitive();
            }
            case NEWCLASS: {
                JCTree.JCExpression jCExpression2 = this.removeClassParams.translate(((JCTree.JCNewClass)jCExpression).clazz);
                JCTree.JCExpression jCExpression3 = (JCTree.JCExpression)this.deferredAttr.attribSpeculative(jCExpression2, env, this.unknownTypeInfo);
                return this.types.unboxedTypeOrType(jCExpression3.type).isPrimitive();
            }
        }
        Type type = this.deferredAttr.attribSpeculative((JCTree)jCExpression, env, (ResultInfo)this.unknownExprInfo).type;
        type = this.types.unboxedTypeOrType(type);
        return type.isPrimitive();
    }

    private Type condType(JCDiagnostic.DiagnosticPosition diagnosticPosition, Type type, Type type2) {
        Type type3;
        if (this.types.isSameType(type, type2)) {
            return type.baseType();
        }
        Type type4 = !this.allowBoxing || type.isPrimitive() ? type : this.types.unboxedType(type);
        Type type5 = type3 = !this.allowBoxing || type2.isPrimitive() ? type2 : this.types.unboxedType(type2);
        if (type4.isPrimitive() && type3.isPrimitive()) {
            if (type4.getTag().isStrictSubRangeOf(TypeTag.INT) && type3.hasTag(TypeTag.INT) && this.types.isAssignable(type3, type4)) {
                return type4.baseType();
            }
            if (type3.getTag().isStrictSubRangeOf(TypeTag.INT) && type4.hasTag(TypeTag.INT) && this.types.isAssignable(type4, type3)) {
                return type3.baseType();
            }
            for (TypeTag typeTag : primitiveTags) {
                Type type6 = this.syms.typeOfTag[typeTag.ordinal()];
                if (!this.types.isSubtype(type4, type6) || !this.types.isSubtype(type3, type6)) continue;
                return type6;
            }
        }
        if (this.allowBoxing) {
            if (type.isPrimitive()) {
                type = this.types.boxedClass((Type)type).type;
            }
            if (type2.isPrimitive()) {
                type2 = this.types.boxedClass((Type)type2).type;
            }
        }
        if (this.types.isSubtype(type, type2)) {
            return type2.baseType();
        }
        if (this.types.isSubtype(type2, type)) {
            return type.baseType();
        }
        if (!this.allowBoxing || type.hasTag(TypeTag.VOID) || type2.hasTag(TypeTag.VOID)) {
            this.log.error(diagnosticPosition, "neither.conditional.subtype", type, type2);
            return type.baseType();
        }
        return this.types.lub(type.baseType(), type2.baseType());
    }

    @Override
    public void visitIf(JCTree.JCIf jCIf) {
        this.attribExpr(jCIf.cond, this.env, this.syms.booleanType);
        this.attribStat(jCIf.thenpart, this.env);
        if (jCIf.elsepart != null) {
            this.attribStat(jCIf.elsepart, this.env);
        }
        this.chk.checkEmptyIf(jCIf);
        this.result = null;
    }

    @Override
    public void visitExec(JCTree.JCExpressionStatement jCExpressionStatement) {
        Env<AttrContext> env = this.env.dup(jCExpressionStatement);
        this.attribExpr(jCExpressionStatement.expr, env);
        this.result = null;
    }

    @Override
    public void visitBreak(JCTree.JCBreak jCBreak) {
        jCBreak.target = this.findJumpTarget(jCBreak.pos(), jCBreak.getTag(), jCBreak.label, this.env);
        this.result = null;
    }

    @Override
    public void visitContinue(JCTree.JCContinue jCContinue) {
        jCContinue.target = this.findJumpTarget(jCContinue.pos(), jCContinue.getTag(), jCContinue.label, this.env);
        this.result = null;
    }

    /*
     * WARNING - void declaration
     * Enabled aggressive block sorting
     */
    private JCTree findJumpTarget(JCDiagnostic.DiagnosticPosition diagnosticPosition, JCTree.Tag tag, Name name, Env<AttrContext> env) {
        void var5_6;
        Env<AttrContext> env2 = env;
        block6: while (var5_6 != null) {
            switch (var5_6.tree.getTag()) {
                case LABELLED: {
                    JCTree.JCLabeledStatement jCLabeledStatement = (JCTree.JCLabeledStatement)var5_6.tree;
                    if (name != jCLabeledStatement.label) break;
                    if (tag != JCTree.Tag.CONTINUE) return jCLabeledStatement;
                    if (jCLabeledStatement.body.hasTag(JCTree.Tag.DOLOOP)) return TreeInfo.referencedStatement(jCLabeledStatement);
                    if (jCLabeledStatement.body.hasTag(JCTree.Tag.WHILELOOP)) return TreeInfo.referencedStatement(jCLabeledStatement);
                    if (jCLabeledStatement.body.hasTag(JCTree.Tag.FORLOOP)) return TreeInfo.referencedStatement(jCLabeledStatement);
                    if (jCLabeledStatement.body.hasTag(JCTree.Tag.FOREACHLOOP)) return TreeInfo.referencedStatement(jCLabeledStatement);
                    this.log.error(diagnosticPosition, "not.loop.label", name);
                    return TreeInfo.referencedStatement(jCLabeledStatement);
                }
                case DOLOOP: 
                case WHILELOOP: 
                case FORLOOP: 
                case FOREACHLOOP: {
                    if (name != null) break;
                    return var5_6.tree;
                }
                case SWITCH: {
                    if (name != null || tag != JCTree.Tag.BREAK) break;
                    return var5_6.tree;
                }
                case LAMBDA: 
                case METHODDEF: 
                case CLASSDEF: {
                    break block6;
                }
            }
            Env env3 = var5_6.next;
        }
        if (name != null) {
            this.log.error(diagnosticPosition, "undef.label", name);
            return null;
        }
        if (tag == JCTree.Tag.CONTINUE) {
            this.log.error(diagnosticPosition, "cont.outside.loop", new Object[0]);
            return null;
        }
        this.log.error(diagnosticPosition, "break.outside.switch.loop", new Object[0]);
        return null;
    }

    @Override
    public void visitReturn(JCTree.JCReturn jCReturn) {
        if (((AttrContext)this.env.info).returnResult == null) {
            this.log.error(jCReturn.pos(), "ret.outside.meth", new Object[0]);
        } else if (jCReturn.expr != null) {
            if (((AttrContext)this.env.info).returnResult.pt.hasTag(TypeTag.VOID)) {
                ((AttrContext)this.env.info).returnResult.checkContext.report(jCReturn.expr.pos(), this.diags.fragment("unexpected.ret.val", new Object[0]));
            }
            this.attribTree(jCReturn.expr, this.env, ((AttrContext)this.env.info).returnResult);
        } else if (!((AttrContext)this.env.info).returnResult.pt.hasTag(TypeTag.VOID) && !((AttrContext)this.env.info).returnResult.pt.hasTag(TypeTag.NONE)) {
            ((AttrContext)this.env.info).returnResult.checkContext.report(jCReturn.pos(), this.diags.fragment("missing.ret.val", new Object[0]));
        }
        this.result = null;
    }

    @Override
    public void visitThrow(JCTree.JCThrow jCThrow) {
        Type type = this.attribExpr(jCThrow.expr, this.env, this.allowPoly ? Type.noType : this.syms.throwableType);
        if (this.allowPoly) {
            this.chk.checkType(jCThrow, type, this.syms.throwableType);
        }
        this.result = null;
    }

    @Override
    public void visitAssert(JCTree.JCAssert jCAssert) {
        this.attribExpr(jCAssert.cond, this.env, this.syms.booleanType);
        if (jCAssert.detail != null) {
            this.chk.checkNonVoid(jCAssert.detail.pos(), this.attribExpr(jCAssert.detail, this.env));
        }
        this.result = null;
    }

    @Override
    public void visitApply(JCTree.JCMethodInvocation jCMethodInvocation) {
        Env<AttrContext> env = this.env.dup(jCMethodInvocation, ((AttrContext)this.env.info).dup());
        List<Type> list = null;
        Name name = TreeInfo.name(jCMethodInvocation.meth);
        boolean bl = name == this.names._this || name == this.names._super;
        ListBuffer<Type> listBuffer = new ListBuffer<Type>();
        if (bl) {
            if (this.checkFirstConstructorStat(jCMethodInvocation, this.env)) {
                ((AttrContext)env.info).isSelfCall = true;
                int n = this.attribArgs(16, jCMethodInvocation.args, env, listBuffer);
                List<Type> list2 = listBuffer.toList();
                list = this.attribTypes(jCMethodInvocation.typeargs, env);
                Type type = this.env.enclClass.sym.type;
                if (name == this.names._super) {
                    if (type == this.syms.objectType) {
                        this.log.error(jCMethodInvocation.meth.pos(), "no.superclass", type);
                        type = this.types.createErrorType(this.syms.objectType);
                    } else {
                        type = this.types.supertype(type);
                    }
                }
                if (type.hasTag(TypeTag.CLASS)) {
                    Type type2;
                    for (type2 = type.getEnclosingType(); type2 != null && type2.hasTag(TypeTag.TYPEVAR); type2 = type2.getUpperBound()) {
                    }
                    if (type2.hasTag(TypeTag.CLASS)) {
                        if (jCMethodInvocation.meth.hasTag(JCTree.Tag.SELECT)) {
                            JCTree.JCExpression jCExpression = ((JCTree.JCFieldAccess)jCMethodInvocation.meth).selected;
                            this.chk.checkRefType(jCExpression.pos(), this.attribExpr(jCExpression, env, type2));
                        } else if (name == this.names._super) {
                            this.rs.resolveImplicitThis(jCMethodInvocation.meth.pos(), env, type, true);
                        }
                    } else if (jCMethodInvocation.meth.hasTag(JCTree.Tag.SELECT)) {
                        this.log.error(jCMethodInvocation.meth.pos(), "illegal.qual.not.icls", type.tsym);
                    }
                    if (type.tsym == this.syms.enumSym && this.allowEnums) {
                        list2 = list2.prepend(this.syms.intType).prepend(this.syms.stringType);
                    }
                    boolean bl2 = ((AttrContext)env.info).selectSuper;
                    ((AttrContext)env.info).selectSuper = true;
                    ((AttrContext)env.info).pendingResolutionPhase = null;
                    Symbol symbol = this.rs.resolveConstructor(jCMethodInvocation.meth.pos(), env, type, list2, list);
                    ((AttrContext)env.info).selectSuper = bl2;
                    TreeInfo.setSymbol(jCMethodInvocation.meth, symbol);
                    Type type3 = this.newMethodTemplate(this.resultInfo.pt, list2, list);
                    this.checkId(jCMethodInvocation.meth, type, symbol, env, new ResultInfo(n, type3));
                }
            }
            this.result = jCMethodInvocation.type = this.syms.voidType;
        } else {
            int n = this.attribArgs(12, jCMethodInvocation.args, env, listBuffer);
            List<Type> list3 = listBuffer.toList();
            list = this.attribAnyTypes(jCMethodInvocation.typeargs, env);
            Type type = this.newMethodTemplate(this.resultInfo.pt, list3, list);
            ((AttrContext)env.info).pendingResolutionPhase = null;
            Type type4 = this.attribTree(jCMethodInvocation.meth, env, new ResultInfo(n, type, this.resultInfo.checkContext));
            Type type5 = type4.getReturnType();
            if (type5.hasTag(TypeTag.WILDCARD)) {
                throw new AssertionError(type4);
            }
            Type type6 = jCMethodInvocation.meth.hasTag(JCTree.Tag.SELECT) ? ((JCTree.JCFieldAccess)jCMethodInvocation.meth).selected.type : this.env.enclClass.sym.type;
            type5 = this.adjustMethodReturnType(type6, name, list3, type5);
            this.chk.checkRefTypes(jCMethodInvocation.typeargs, list);
            this.result = this.check(jCMethodInvocation, this.capture(type5), 12, this.resultInfo);
        }
        this.chk.validate(jCMethodInvocation.typeargs, env);
    }

    Type adjustMethodReturnType(Type type, Name name, List<Type> list, Type type2) {
        if (this.allowCovariantReturns && name == this.names.clone && this.types.isArray(type)) {
            return type;
        }
        if (this.allowGenerics && name == this.names.getClass && list.isEmpty()) {
            return new Type.ClassType(type2.getEnclosingType(), List.of(new Type.WildcardType(this.types.erasure(type), BoundKind.EXTENDS, this.syms.boundClass)), type2.tsym);
        }
        return type2;
    }

    boolean checkFirstConstructorStat(JCTree.JCMethodInvocation jCMethodInvocation, Env<AttrContext> env) {
        JCTree.JCMethodDecl jCMethodDecl = env.enclMethod;
        if (jCMethodDecl != null && jCMethodDecl.name == this.names.init) {
            JCTree.JCBlock jCBlock = jCMethodDecl.body;
            if (((JCTree.JCStatement)jCBlock.stats.head).hasTag(JCTree.Tag.EXEC) && ((JCTree.JCExpressionStatement)jCBlock.stats.head).expr == jCMethodInvocation) {
                return true;
            }
        }
        this.log.error(jCMethodInvocation.pos(), "call.must.be.first.stmt.in.ctor", TreeInfo.name(jCMethodInvocation.meth));
        return false;
    }

    Type newMethodTemplate(Type type, List<Type> list, List<Type> list2) {
        Type.MethodType methodType = new Type.MethodType(list, type, List.nil(), this.syms.methodClass);
        return list2 == null ? methodType : new Type.ForAll(list2, (Type)methodType);
    }

    @Override
    public void visitNewClass(final JCTree.JCNewClass jCNewClass) {
        Object object;
        List<Type> list;
        Object object2;
        Type type;
        JCTree.JCExpression jCExpression;
        Type type2 = this.types.createErrorType(jCNewClass.type);
        Env<AttrContext> env = this.env.dup(jCNewClass, ((AttrContext)this.env.info).dup());
        JCTree.JCClassDecl jCClassDecl = jCNewClass.def;
        JCTree.JCExpression jCExpression2 = jCNewClass.clazz;
        JCTree.JCAnnotatedType jCAnnotatedType = null;
        if (jCExpression2.hasTag(JCTree.Tag.TYPEAPPLY)) {
            jCExpression = ((JCTree.JCTypeApply)jCExpression2).clazz;
            if (jCExpression.hasTag(JCTree.Tag.ANNOTATED_TYPE)) {
                jCAnnotatedType = (JCTree.JCAnnotatedType)jCExpression;
                jCExpression = jCAnnotatedType.underlyingType;
            }
        } else if (jCExpression2.hasTag(JCTree.Tag.ANNOTATED_TYPE)) {
            jCAnnotatedType = (JCTree.JCAnnotatedType)jCExpression2;
            jCExpression = jCAnnotatedType.underlyingType;
        } else {
            jCExpression = jCExpression2;
        }
        JCTree.JCExpression jCExpression3 = jCExpression;
        if (jCNewClass.encl != null) {
            type = this.chk.checkRefType(jCNewClass.encl.pos(), this.attribExpr(jCNewClass.encl, this.env));
            jCExpression3 = this.make.at(jCExpression2.pos).Select(this.make.Type(type), ((JCTree.JCIdent)jCExpression).name);
            object2 = this.env.toplevel.endPositions;
            object2.storeEnd(jCExpression3, jCNewClass.getEndPosition((EndPosTable)object2));
            if (jCExpression2.hasTag(JCTree.Tag.ANNOTATED_TYPE)) {
                JCTree.JCAnnotatedType jCAnnotatedType2 = (JCTree.JCAnnotatedType)jCExpression2;
                list = jCAnnotatedType2.annotations;
                if (jCAnnotatedType2.underlyingType.hasTag(JCTree.Tag.TYPEAPPLY)) {
                    jCExpression3 = this.make.at(jCNewClass.pos).TypeApply(jCExpression3, ((JCTree.JCTypeApply)jCExpression2).arguments);
                }
                jCExpression3 = this.make.at(jCNewClass.pos).AnnotatedType(list, jCExpression3);
            } else if (jCExpression2.hasTag(JCTree.Tag.TYPEAPPLY)) {
                jCExpression3 = this.make.at(jCNewClass.pos).TypeApply(jCExpression3, ((JCTree.JCTypeApply)jCExpression2).arguments);
            }
            jCExpression2 = jCExpression3;
        }
        type = TreeInfo.isEnumInit(this.env.tree) ? this.attribIdentAsEnumType(this.env, (JCTree.JCIdent)jCExpression2) : this.attribType((JCTree)jCExpression2, this.env);
        type = this.chk.checkDiamond(jCNewClass, type);
        this.chk.validate(jCExpression2, env);
        if (jCNewClass.encl != null) {
            jCNewClass.clazz.type = type;
            TreeInfo.setSymbol(jCExpression, TreeInfo.symbol(jCExpression3));
            jCExpression.type = ((JCTree.JCIdent)jCExpression).sym.type;
            if (jCAnnotatedType != null) {
                jCAnnotatedType.type = jCExpression.type;
            }
            if (!type.isErroneous()) {
                if (jCClassDecl != null && type.tsym.isInterface()) {
                    this.log.error(jCNewClass.encl.pos(), "anon.class.impl.intf.no.qual.for.new", new Object[0]);
                } else if (type.tsym.isStatic()) {
                    this.log.error(jCNewClass.encl.pos(), "qualified.new.of.static.class", type.tsym);
                }
            }
        } else if (!type.tsym.isInterface() && type.getEnclosingType().hasTag(TypeTag.CLASS)) {
            this.rs.resolveImplicitThis(jCNewClass.pos(), this.env, type);
        }
        object2 = new ListBuffer();
        int n = this.attribArgs(12, jCNewClass.args, env, (ListBuffer<Type>)object2);
        list = ((ListBuffer)object2).toList();
        List<Type> list2 = this.attribTypes(jCNewClass.typeargs, env);
        if (type.hasTag(TypeTag.CLASS)) {
            if (this.allowEnums && (type.tsym.flags_field & 0x4000L) != 0L && (!this.env.tree.hasTag(JCTree.Tag.VARDEF) || (((JCTree.JCVariableDecl)this.env.tree).mods.flags & 0x4000L) == 0L || ((JCTree.JCVariableDecl)this.env.tree).init != jCNewClass)) {
                this.log.error(jCNewClass.pos(), "enum.cant.be.instantiated", new Object[0]);
            }
            if (jCClassDecl == null && (type.tsym.flags() & 0x600L) != 0L) {
                this.log.error(jCNewClass.pos(), "abstract.cant.be.instantiated", type.tsym);
            } else if (jCClassDecl != null && type.tsym.isInterface()) {
                if (!list.isEmpty()) {
                    this.log.error(((JCTree.JCExpression)jCNewClass.args.head).pos(), "anon.class.impl.intf.no.args", new Object[0]);
                }
                if (!list2.isEmpty()) {
                    this.log.error(((JCTree.JCExpression)jCNewClass.typeargs.head).pos(), "anon.class.impl.intf.no.typeargs", new Object[0]);
                }
                list = List.nil();
                list2 = List.nil();
            } else if (TreeInfo.isDiamond(jCNewClass)) {
                object = new Type.ClassType(type.getEnclosingType(), type.tsym.type.getTypeArguments(), type.tsym);
                Env<AttrContext> env2 = env.dup(jCNewClass);
                ((AttrContext)env2.info).selectSuper = jCClassDecl != null;
                ((AttrContext)env2.info).pendingResolutionPhase = null;
                Symbol symbol = this.rs.resolveDiamond(jCNewClass.pos(), env2, (Type)object, list, list2);
                jCNewClass.constructor = symbol.baseSymbol();
                final Symbol.TypeSymbol typeSymbol = type.tsym;
                ResultInfo resultInfo = new ResultInfo(n, this.newMethodTemplate(this.resultInfo.pt, list, list2), new Check.NestedCheckContext(this.resultInfo.checkContext){

                    @Override
                    public void report(JCDiagnostic.DiagnosticPosition diagnosticPosition, JCDiagnostic jCDiagnostic) {
                        this.enclosingContext.report(jCNewClass.clazz, Attr.this.diags.fragment("cant.apply.diamond.1", Attr.this.diags.fragment("diamond", typeSymbol), jCDiagnostic));
                    }
                });
                Type type3 = jCNewClass.constructorType = this.types.createErrorType(type);
                type3 = this.checkId(this.noCheckTree, (Type)object, symbol, env2, resultInfo);
                jCNewClass.clazz.type = this.types.createErrorType(type);
                if (!type3.isErroneous()) {
                    jCNewClass.clazz.type = type = type3.getReturnType();
                    jCNewClass.constructorType = this.types.createMethodTypeWithReturn(type3, this.syms.voidType);
                }
                type = this.chk.checkClassType(jCNewClass.clazz, jCNewClass.clazz.type, true);
            } else {
                object = env.dup(jCNewClass);
                ((AttrContext)((Env)object).info).selectSuper = jCClassDecl != null;
                ((AttrContext)((Env)object).info).pendingResolutionPhase = null;
                jCNewClass.constructor = this.rs.resolveConstructor(jCNewClass.pos(), (Env<AttrContext>)object, type, list, list2);
                if (jCClassDecl == null) {
                    jCNewClass.constructorType = this.checkId(this.noCheckTree, type, jCNewClass.constructor, (Env<AttrContext>)object, new ResultInfo(n, this.newMethodTemplate(this.syms.voidType, list, list2)));
                    if (((AttrContext)((Env)object).info).lastResolveVarargs()) {
                        Assert.check(jCNewClass.constructorType.isErroneous() || jCNewClass.varargsElement != null);
                    }
                }
                if (jCClassDecl == null && !type.isErroneous() && type.getTypeArguments().nonEmpty() && this.findDiamonds) {
                    this.findDiamond(env, jCNewClass, type);
                }
            }
            if (jCClassDecl != null) {
                if (Resolve.isStatic(this.env)) {
                    jCClassDecl.mods.flags |= 8L;
                }
                if (type.tsym.isInterface()) {
                    jCClassDecl.implementing = List.of(jCExpression2);
                } else {
                    jCClassDecl.extending = jCExpression2;
                }
                if (this.resultInfo.checkContext.deferredAttrContext().mode == DeferredAttr.AttrMode.CHECK && this.isSerializable(type)) {
                    ((AttrContext)env.info).isSerializable = true;
                }
                this.attribStat(jCClassDecl, env);
                this.checkLambdaCandidate(jCNewClass, jCClassDecl.sym, type);
                if (jCNewClass.encl != null && !type.tsym.isInterface()) {
                    jCNewClass.args = jCNewClass.args.prepend(this.makeNullCheck(jCNewClass.encl));
                    list = list.prepend(jCNewClass.encl.type);
                    jCNewClass.encl = null;
                }
                type = jCClassDecl.sym.type;
                jCNewClass.constructor = this.rs.resolveConstructor(jCNewClass.pos(), env, type, list, list2);
                object = jCNewClass.constructor;
                Assert.check(((Symbol)object).kind < 129);
                jCNewClass.constructor = object;
                jCNewClass.constructorType = this.checkId(this.noCheckTree, type, jCNewClass.constructor, env, new ResultInfo(n, this.newMethodTemplate(this.syms.voidType, list, list2)));
            }
            if (jCNewClass.constructor != null && jCNewClass.constructor.kind == 16) {
                type2 = type;
            }
        }
        this.result = this.check(jCNewClass, type2, 12, this.resultInfo);
        object = this.resultInfo.checkContext.inferenceContext();
        if (jCNewClass.constructorType != null && ((Infer.InferenceContext)object).free(jCNewClass.constructorType)) {
            ((Infer.InferenceContext)object).addFreeTypeListener(List.of(jCNewClass.constructorType), new Infer.FreeTypeListener(){

                @Override
                public void typesInferred(Infer.InferenceContext inferenceContext) {
                    jCNewClass.constructorType = inferenceContext.asInstType(jCNewClass.constructorType);
                }
            });
        }
        this.chk.validate(jCNewClass.typeargs, env);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void findDiamond(Env<AttrContext> env, JCTree.JCNewClass jCNewClass, Type type) {
        JCTree.JCTypeApply jCTypeApply = (JCTree.JCTypeApply)jCNewClass.clazz;
        List<JCTree.JCExpression> list = jCTypeApply.arguments;
        try {
            Type type2;
            jCTypeApply.arguments = List.nil();
            ResultInfo resultInfo = new ResultInfo(12, this.resultInfo.checkContext.inferenceContext().free(this.resultInfo.pt) ? Type.noType : this.pt());
            Type type3 = this.deferredAttr.attribSpeculative((JCTree)jCNewClass, env, (ResultInfo)resultInfo).type;
            Type type4 = type2 = this.allowPoly ? this.syms.objectType : type;
            if (!type3.isErroneous() && (this.allowPoly && this.pt() == Infer.anyPoly ? this.types.isSameType(type3, type) : this.types.isAssignable(type3, this.pt().hasTag(TypeTag.NONE) ? type2 : this.pt(), this.types.noWarnings))) {
                String string = this.types.isSameType(type, type3) ? "diamond.redundant.args" : "diamond.redundant.args.1";
                this.log.warning(jCNewClass.clazz.pos(), string, type, type3);
            }
        } finally {
            jCTypeApply.arguments = list;
        }
    }

    private void checkLambdaCandidate(JCTree.JCNewClass jCNewClass, Symbol.ClassSymbol classSymbol, Type type) {
        if (this.allowLambda && this.identifyLambdaCandidate && type.hasTag(TypeTag.CLASS) && !this.pt().hasTag(TypeTag.NONE) && this.types.isFunctionalInterface(type.tsym)) {
            Symbol symbol = this.types.findDescriptorSymbol(type.tsym);
            int n = 0;
            boolean bl = false;
            for (Symbol symbol2 : classSymbol.members().getElements()) {
                Type type2;
                if ((symbol2.flags() & 0x1000L) != 0L || symbol2.isConstructor()) continue;
                ++n;
                if (symbol2.kind != 16 || !symbol2.name.equals(symbol.name) || !this.types.overrideEquivalent(type2 = this.types.memberType(type, symbol2), this.types.memberType(type, symbol))) continue;
                bl = true;
            }
            if (bl && n == 1) {
                this.log.note(jCNewClass.def, "potential.lambda.found", new Object[0]);
            }
        }
    }

    public JCTree.JCExpression makeNullCheck(JCTree.JCExpression jCExpression) {
        Name name = TreeInfo.name(jCExpression);
        if (name == this.names._this || name == this.names._super) {
            return jCExpression;
        }
        JCTree.Tag tag = JCTree.Tag.NULLCHK;
        JCTree.JCUnary jCUnary = this.make.at(jCExpression.pos).Unary(tag, jCExpression);
        jCUnary.operator = this.syms.nullcheck;
        jCUnary.type = jCExpression.type;
        return jCUnary;
    }

    @Override
    public void visitNewArray(JCTree.JCNewArray jCNewArray) {
        Type type;
        Type type2 = this.types.createErrorType(jCNewArray.type);
        Env<AttrContext> env = this.env.dup(jCNewArray);
        if (jCNewArray.elemtype != null) {
            type = this.attribType((JCTree)jCNewArray.elemtype, env);
            this.chk.validate(jCNewArray.elemtype, env);
            type2 = type;
            List<JCTree.JCExpression> list = jCNewArray.dims;
            while (list.nonEmpty()) {
                this.attribExpr((JCTree)list.head, env, this.syms.intType);
                type2 = new Type.ArrayType(type2, this.syms.arrayClass);
                list = list.tail;
            }
        } else if (this.pt().hasTag(TypeTag.ARRAY)) {
            type = this.types.elemtype(this.pt());
        } else {
            if (!this.pt().hasTag(TypeTag.ERROR)) {
                this.log.error(jCNewArray.pos(), "illegal.initializer.for.type", this.pt());
            }
            type = this.types.createErrorType(this.pt());
        }
        if (jCNewArray.elems != null) {
            this.attribExprs(jCNewArray.elems, env, type);
            type2 = new Type.ArrayType(type, this.syms.arrayClass);
        }
        if (!this.types.isReifiable(type)) {
            this.log.error(jCNewArray.pos(), "generic.array.creation", new Object[0]);
        }
        this.result = this.check(jCNewArray, type2, 12, this.resultInfo);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void visitLambda(JCTree.JCLambda jCLambda) {
        Object object;
        if (this.pt().isErroneous() || this.pt().hasTag(TypeTag.NONE) && this.pt() != Type.recoveryType) {
            if (this.pt().hasTag(TypeTag.NONE)) {
                this.log.error(jCLambda.pos(), "unexpected.lambda", new Object[0]);
            }
            this.result = jCLambda.type = this.types.createErrorType(this.pt());
            return;
        }
        Env<AttrContext> env = this.lambdaEnv(jCLambda, this.env);
        boolean bl = this.resultInfo.checkContext.deferredAttrContext().mode == DeferredAttr.AttrMode.CHECK;
        try {
            Object object2;
            List list;
            List list2;
            Type type;
            Type type2 = this.pt();
            if (bl && this.isSerializable(type2)) {
                ((AttrContext)env.info).isSerializable = true;
            }
            object = null;
            if (jCLambda.paramKind == JCTree.JCLambda.ParameterKind.EXPLICIT) {
                this.attribStats(jCLambda.params, env);
                object = TreeInfo.types(jCLambda.params);
            }
            if (this.pt() != Type.recoveryType) {
                type2 = (Type)this.targetChecker.visit(type2, jCLambda);
                if (object != null) {
                    type2 = this.infer.instantiateFunctionalInterface(jCLambda, type2, (List<Type>)object, this.resultInfo.checkContext);
                }
                type2 = this.types.removeWildcards(type2);
                type = this.types.findDescriptorType(type2);
            } else {
                type2 = Type.recoveryType;
                type = this.fallbackDescriptorType(jCLambda);
            }
            this.setFunctionalInfo(env, jCLambda, this.pt(), type, type2, this.resultInfo.checkContext);
            if (type.hasTag(TypeTag.FORALL)) {
                this.resultInfo.checkContext.report(jCLambda, this.diags.fragment("invalid.generic.lambda.target", type, Kinds.kindName(type2.tsym), type2.tsym));
                this.result = jCLambda.type = this.types.createErrorType(this.pt());
                return;
            }
            if (jCLambda.paramKind == JCTree.JCLambda.ParameterKind.IMPLICIT) {
                list2 = type.getParameterTypes();
                list = jCLambda.params;
                boolean bl2 = false;
                while (list.nonEmpty()) {
                    if (list2.isEmpty()) {
                        bl2 = true;
                    }
                    object2 = bl2 ? this.syms.errType : (Type)list2.head;
                    ((JCTree.JCVariableDecl)list.head).vartype = this.make.at((JCDiagnostic.DiagnosticPosition)list.head).Type((Type)object2);
                    ((JCTree.JCVariableDecl)list.head).sym = null;
                    list2 = list2.isEmpty() ? list2 : list2.tail;
                    list = list.tail;
                }
                this.attribStats(jCLambda.params, env);
                if (bl2) {
                    this.resultInfo.checkContext.report(jCLambda, this.diags.fragment("incompatible.arg.types.in.lambda", new Object[0]));
                    this.result = jCLambda.type = this.types.createErrorType(type2);
                    return;
                }
            }
            bl = false;
            list2 = jCLambda.getBodyKind() == LambdaExpressionTree.BodyKind.EXPRESSION ? new ExpressionLambdaReturnContext((JCTree.JCExpression)jCLambda.getBody(), this.resultInfo.checkContext) : new FunctionalReturnContext(this.resultInfo.checkContext);
            list = type.getReturnType() == Type.recoveryType ? this.recoveryInfo : new ResultInfo(12, type.getReturnType(), (Check.CheckContext)((Object)list2));
            ((AttrContext)env.info).returnResult = list;
            if (jCLambda.getBodyKind() == LambdaExpressionTree.BodyKind.EXPRESSION) {
                this.attribTree(jCLambda.getBody(), env, (ResultInfo)((Object)list));
            } else {
                JCTree.JCBlock jCBlock = (JCTree.JCBlock)jCLambda.body;
                this.attribStats(jCBlock.stats, env);
            }
            this.result = this.check(jCLambda, type2, 12, this.resultInfo);
            boolean bl3 = this.resultInfo.checkContext.deferredAttrContext().mode == DeferredAttr.AttrMode.SPECULATIVE;
            this.preFlow(jCLambda);
            this.flow.analyzeLambda(this.env, jCLambda, this.make, bl3);
            jCLambda.type = type2;
            this.checkLambdaCompatible(jCLambda, type, this.resultInfo.checkContext);
            if (!bl3) {
                if (this.resultInfo.checkContext.inferenceContext().free(type.getThrownTypes())) {
                    object2 = this.flow.analyzeLambdaThrownTypes(this.env, jCLambda, this.make);
                    List<Type> list3 = this.resultInfo.checkContext.inferenceContext().asUndetVars(type.getThrownTypes());
                    this.chk.unhandled((List<Type>)object2, list3);
                }
                this.checkAccessibleTypes((JCDiagnostic.DiagnosticPosition)jCLambda, env, this.resultInfo.checkContext.inferenceContext(), type, type2);
            }
            this.result = this.check(jCLambda, type2, 12, this.resultInfo);
        } catch (Types.FunctionDescriptorLookupError functionDescriptorLookupError) {
            object = functionDescriptorLookupError.getDiagnostic();
            this.resultInfo.checkContext.report(jCLambda, (JCDiagnostic)object);
            this.result = jCLambda.type = this.types.createErrorType(this.pt());
            return;
        } finally {
            ((AttrContext)env.info).scope.leave();
            if (bl) {
                this.attribTree(jCLambda, this.env, this.recoveryInfo);
            }
        }
    }

    void preFlow(JCTree.JCLambda jCLambda) {
        new PostAttrAnalyzer(){

            @Override
            public void scan(JCTree jCTree) {
                if (jCTree == null || jCTree.type != null && jCTree.type == Type.stuckType) {
                    return;
                }
                super.scan(jCTree);
            }
        }.scan(jCLambda);
    }

    private Type fallbackDescriptorType(JCTree.JCExpression jCExpression) {
        switch (jCExpression.getTag()) {
            case LAMBDA: {
                JCTree.JCLambda jCLambda = (JCTree.JCLambda)jCExpression;
                List<Type> list = List.nil();
                for (JCTree.JCVariableDecl jCVariableDecl : jCLambda.params) {
                    list = jCVariableDecl.vartype != null ? list.append(jCVariableDecl.vartype.type) : list.append(this.syms.errType);
                }
                return new Type.MethodType(list, Type.recoveryType, List.of(this.syms.throwableType), this.syms.methodClass);
            }
            case REFERENCE: {
                return new Type.MethodType(List.nil(), Type.recoveryType, List.of(this.syms.throwableType), this.syms.methodClass);
            }
        }
        Assert.error("Cannot get here!");
        return null;
    }

    private void checkAccessibleTypes(JCDiagnostic.DiagnosticPosition diagnosticPosition, Env<AttrContext> env, Infer.InferenceContext inferenceContext, Type ... typeArray) {
        this.checkAccessibleTypes(diagnosticPosition, env, inferenceContext, List.from(typeArray));
    }

    private void checkAccessibleTypes(final JCDiagnostic.DiagnosticPosition diagnosticPosition, final Env<AttrContext> env, Infer.InferenceContext inferenceContext, final List<Type> list) {
        if (inferenceContext.free(list)) {
            inferenceContext.addFreeTypeListener(list, new Infer.FreeTypeListener(){

                @Override
                public void typesInferred(Infer.InferenceContext inferenceContext) {
                    Attr.this.checkAccessibleTypes(diagnosticPosition, (Env<AttrContext>)env, inferenceContext, inferenceContext.asInstTypes(list));
                }
            });
        } else {
            for (Type type : list) {
                this.rs.checkAccessibleType(env, type);
            }
        }
    }

    private void checkLambdaCompatible(JCTree.JCLambda jCLambda, Type type, Check.CheckContext checkContext) {
        List<Type> list;
        Type type2 = checkContext.inferenceContext().asUndetVar(type.getReturnType());
        if (jCLambda.getBodyKind() == LambdaExpressionTree.BodyKind.STATEMENT && jCLambda.canCompleteNormally && !type2.hasTag(TypeTag.VOID) && type2 != Type.recoveryType) {
            checkContext.report(jCLambda, this.diags.fragment("incompatible.ret.type.in.lambda", this.diags.fragment("missing.ret.val", type2)));
        }
        if (!this.types.isSameTypes(list = checkContext.inferenceContext().asUndetVars(type.getParameterTypes()), TreeInfo.types(jCLambda.params))) {
            checkContext.report(jCLambda, this.diags.fragment("incompatible.arg.types.in.lambda", new Object[0]));
        }
    }

    public Symbol.MethodSymbol removeClinit(Symbol.ClassSymbol classSymbol) {
        return this.clinits.remove(classSymbol);
    }

    public Env<AttrContext> lambdaEnv(JCTree.JCLambda jCLambda, Env<AttrContext> env) {
        Env<AttrContext> env2;
        Symbol symbol = ((AttrContext)env.info).scope.owner;
        if (symbol.kind == 4 && symbol.owner.kind == 2) {
            env2 = env.dup(jCLambda, ((AttrContext)env.info).dup(((AttrContext)env.info).scope.dupUnshared()));
            Symbol.ClassSymbol classSymbol = symbol.enclClass();
            if ((symbol.flags() & 8L) == 0L) {
                Iterator<Symbol> iterator2 = classSymbol.members_field.getElementsByName(this.names.init).iterator();
                if (iterator2.hasNext()) {
                    Symbol symbol2;
                    ((AttrContext)env2.info).scope.owner = symbol2 = iterator2.next();
                }
            } else {
                Symbol.MethodSymbol methodSymbol = this.clinits.get(classSymbol);
                if (methodSymbol == null) {
                    Type.MethodType methodType = new Type.MethodType(List.nil(), this.syms.voidType, List.nil(), this.syms.methodClass);
                    methodSymbol = new Symbol.MethodSymbol(4106L, this.names.clinit, methodType, classSymbol);
                    methodSymbol.params = List.nil();
                    this.clinits.put(classSymbol, methodSymbol);
                }
                ((AttrContext)env2.info).scope.owner = methodSymbol;
            }
        } else {
            env2 = env.dup(jCLambda, ((AttrContext)env.info).dup(((AttrContext)env.info).scope.dup()));
        }
        return env2;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void visitReference(JCTree.JCMemberReference jCMemberReference) {
        if (this.pt().isErroneous() || this.pt().hasTag(TypeTag.NONE) && this.pt() != Type.recoveryType) {
            if (this.pt().hasTag(TypeTag.NONE)) {
                this.log.error(jCMemberReference.pos(), "unexpected.mref", new Object[0]);
            }
            this.result = jCMemberReference.type = this.types.createErrorType(this.pt());
            return;
        }
        Env<AttrContext> env = this.env.dup(jCMemberReference);
        try {
            Type type;
            boolean bl;
            Type type2 = this.attribTree(jCMemberReference.expr, this.env, this.memberReferenceQualifierResult(jCMemberReference));
            if (jCMemberReference.getMode() == MemberReferenceTree.ReferenceMode.NEW && !(type2 = this.chk.checkConstructorRefType(jCMemberReference.expr, type2)).isErroneous() && type2.isRaw() && jCMemberReference.typeargs != null) {
                this.log.error(jCMemberReference.expr.pos(), "invalid.mref", Kinds.kindName(jCMemberReference.getMode()), this.diags.fragment("mref.infer.and.explicit.params", new Object[0]));
                type2 = this.types.createErrorType(type2);
            }
            if (type2.isErroneous()) {
                this.result = jCMemberReference.type = type2;
                return;
            }
            if (TreeInfo.isStaticSelector(jCMemberReference.expr, this.names)) {
                this.chk.validate(jCMemberReference.expr, this.env, false);
            }
            List<Type> list = List.nil();
            if (jCMemberReference.typeargs != null) {
                list = this.attribTypes(jCMemberReference.typeargs, env);
            }
            Type type3 = this.pt();
            boolean bl2 = bl = this.resultInfo.checkContext.deferredAttrContext().mode == DeferredAttr.AttrMode.CHECK && this.isSerializable(type3);
            if (type3 != Type.recoveryType) {
                type3 = this.types.removeWildcards((Type)this.targetChecker.visit(type3, jCMemberReference));
                type = this.types.findDescriptorType(type3);
            } else {
                type3 = Type.recoveryType;
                type = this.fallbackDescriptorType(jCMemberReference);
            }
            this.setFunctionalInfo(env, jCMemberReference, this.pt(), type, type3, this.resultInfo.checkContext);
            List<Type> list2 = type.getParameterTypes();
            Resolve.MethodCheck methodCheck = this.rs.resolveMethodCheck;
            if (this.resultInfo.checkContext.inferenceContext().free(list2)) {
                Resolve resolve = this.rs;
                resolve.getClass();
                methodCheck = new Resolve.MethodReferenceCheck(resolve, this.resultInfo.checkContext.inferenceContext());
            }
            Pair<Symbol, Resolve.ReferenceLookupHelper> pair = null;
            List<Type> list3 = this.resultInfo.checkContext.inferenceContext().save();
            try {
                pair = this.rs.resolveMemberReference(env, jCMemberReference, jCMemberReference.expr.type, jCMemberReference.name, list2, list, methodCheck, this.resultInfo.checkContext.inferenceContext(), this.resultInfo.checkContext.deferredAttrContext().mode);
            } finally {
                this.resultInfo.checkContext.inferenceContext().rollback(list3);
            }
            Symbol symbol = (Symbol)pair.fst;
            Resolve.ReferenceLookupHelper referenceLookupHelper = (Resolve.ReferenceLookupHelper)pair.snd;
            if (symbol.kind != 16) {
                boolean bl3;
                switch (symbol.kind) {
                    case 136: {
                        bl3 = false;
                        break;
                    }
                    case 129: 
                    case 130: 
                    case 131: 
                    case 132: 
                    case 134: 
                    case 135: 
                    case 138: {
                        bl3 = true;
                        break;
                    }
                    default: {
                        Assert.error("unexpected result kind " + symbol.kind);
                        bl3 = false;
                    }
                }
                JCDiagnostic jCDiagnostic = ((Resolve.ResolveError)symbol.baseSymbol()).getDiagnostic(JCDiagnostic.DiagnosticType.FRAGMENT, jCMemberReference, type2.tsym, type2, jCMemberReference.name, list2, list);
                JCDiagnostic.DiagnosticType diagnosticType = bl3 ? JCDiagnostic.DiagnosticType.FRAGMENT : JCDiagnostic.DiagnosticType.ERROR;
                JCDiagnostic jCDiagnostic2 = this.diags.create(diagnosticType, this.log.currentSource(), jCMemberReference, "invalid.mref", Kinds.kindName(jCMemberReference.getMode()), jCDiagnostic);
                if (bl3 && type3 == Type.recoveryType) {
                    this.result = jCMemberReference.type = type3;
                    return;
                }
                if (bl3) {
                    this.resultInfo.checkContext.report(jCMemberReference, jCDiagnostic2);
                } else {
                    this.log.report(jCDiagnostic2);
                }
                this.result = jCMemberReference.type = this.types.createErrorType(type3);
                return;
            }
            jCMemberReference.sym = symbol.baseSymbol();
            jCMemberReference.kind = referenceLookupHelper.referenceKind(jCMemberReference.sym);
            jCMemberReference.ownerAccessible = this.rs.isAccessible(env, jCMemberReference.sym.enclClass());
            if (type.getReturnType() == Type.recoveryType) {
                this.result = jCMemberReference.type = type3;
                return;
            }
            if (this.resultInfo.checkContext.deferredAttrContext().mode == DeferredAttr.AttrMode.CHECK) {
                if (jCMemberReference.getMode() == MemberReferenceTree.ReferenceMode.INVOKE && TreeInfo.isStaticSelector(jCMemberReference.expr, this.names) && jCMemberReference.kind.isUnbound() && !((Type)type.getParameterTypes().head).isParameterized()) {
                    this.chk.checkRaw(jCMemberReference.expr, env);
                }
                if (jCMemberReference.sym.isStatic() && TreeInfo.isStaticSelector(jCMemberReference.expr, this.names) && type2.getTypeArguments().nonEmpty()) {
                    this.log.error(jCMemberReference.expr.pos(), "invalid.mref", Kinds.kindName(jCMemberReference.getMode()), this.diags.fragment("static.mref.with.targs", new Object[0]));
                    this.result = jCMemberReference.type = this.types.createErrorType(type3);
                    return;
                }
                if (jCMemberReference.sym.isStatic() && !TreeInfo.isStaticSelector(jCMemberReference.expr, this.names) && !jCMemberReference.kind.isUnbound()) {
                    this.log.error(jCMemberReference.expr.pos(), "invalid.mref", Kinds.kindName(jCMemberReference.getMode()), this.diags.fragment("static.bound.mref", new Object[0]));
                    this.result = jCMemberReference.type = this.types.createErrorType(type3);
                    return;
                }
                if (!symbol.isStatic() && jCMemberReference.kind == JCTree.JCMemberReference.ReferenceKind.SUPER) {
                    this.rs.checkNonAbstract(jCMemberReference.pos(), jCMemberReference.sym);
                }
                if (bl) {
                    this.chk.checkElemAccessFromSerializableLambda(jCMemberReference);
                }
            }
            ResultInfo resultInfo = this.resultInfo.dup(this.newMethodTemplate(type.getReturnType().hasTag(TypeTag.VOID) ? Type.noType : type.getReturnType(), jCMemberReference.kind.isUnbound() ? list2.tail : list2, list), new FunctionalReturnContext(this.resultInfo.checkContext));
            Type type4 = this.checkId(this.noCheckTree, referenceLookupHelper.site, symbol, env, resultInfo);
            if (jCMemberReference.kind.isUnbound() && this.resultInfo.checkContext.inferenceContext().free((Type)list2.head) && !this.types.isSubtype(this.resultInfo.checkContext.inferenceContext().asUndetVar((Type)list2.head), type2)) {
                Assert.error("Can't get here");
            }
            if (!type4.isErroneous()) {
                type4 = this.types.createMethodTypeWithReturn(type4, this.adjustMethodReturnType(referenceLookupHelper.site, jCMemberReference.name, resultInfo.pt.getParameterTypes(), type4.getReturnType()));
            }
            boolean bl4 = this.resultInfo.checkContext.deferredAttrContext().mode == DeferredAttr.AttrMode.SPECULATIVE;
            jCMemberReference.type = type3;
            this.checkReferenceCompatible(jCMemberReference, type, type4, this.resultInfo.checkContext, bl4);
            if (!bl4) {
                this.checkAccessibleTypes((JCDiagnostic.DiagnosticPosition)jCMemberReference, env, this.resultInfo.checkContext.inferenceContext(), type, type3);
            }
            this.result = this.check(jCMemberReference, type3, 12, this.resultInfo);
        } catch (Types.FunctionDescriptorLookupError functionDescriptorLookupError) {
            JCDiagnostic jCDiagnostic = functionDescriptorLookupError.getDiagnostic();
            this.resultInfo.checkContext.report(jCMemberReference, jCDiagnostic);
            this.result = jCMemberReference.type = this.types.createErrorType(this.pt());
            return;
        }
    }

    ResultInfo memberReferenceQualifierResult(JCTree.JCMemberReference jCMemberReference) {
        return new ResultInfo(jCMemberReference.getMode() == MemberReferenceTree.ReferenceMode.INVOKE ? 14 : 2, Type.noType);
    }

    void checkReferenceCompatible(JCTree.JCMemberReference jCMemberReference, Type type, Type type2, Check.CheckContext checkContext, boolean bl) {
        Type type3;
        Type type4 = checkContext.inferenceContext().asUndetVar(type.getReturnType());
        switch (jCMemberReference.getMode()) {
            case NEW: {
                if (!jCMemberReference.expr.type.isRaw()) {
                    type3 = jCMemberReference.expr.type;
                    break;
                }
            }
            default: {
                type3 = type2.getReturnType();
            }
        }
        Type type5 = type3;
        if (type4.hasTag(TypeTag.VOID)) {
            type5 = null;
        }
        if (!type4.hasTag(TypeTag.VOID) && !type3.hasTag(TypeTag.VOID) && (type3.isErroneous() || new FunctionalReturnContext(checkContext).compatible(type3, type4, this.types.noWarnings))) {
            type5 = null;
        }
        if (type5 != null) {
            checkContext.report(jCMemberReference, this.diags.fragment("incompatible.ret.type.in.mref", this.diags.fragment("inconvertible.types", type3, type.getReturnType())));
        }
        if (!bl) {
            List<Type> list = checkContext.inferenceContext().asUndetVars(type.getThrownTypes());
            if (this.chk.unhandled(type2.getThrownTypes(), list).nonEmpty()) {
                this.log.error(jCMemberReference, "incompatible.thrown.types.in.mref", type2.getThrownTypes());
            }
        }
    }

    private void setFunctionalInfo(final Env<AttrContext> env, final JCTree.JCFunctionalExpression jCFunctionalExpression, final Type type, final Type type2, final Type type3, final Check.CheckContext checkContext) {
        if (checkContext.inferenceContext().free(type2)) {
            checkContext.inferenceContext().addFreeTypeListener(List.of(type, type2), new Infer.FreeTypeListener(){

                @Override
                public void typesInferred(Infer.InferenceContext inferenceContext) {
                    Attr.this.setFunctionalInfo(env, jCFunctionalExpression, type, inferenceContext.asInstType(type2), inferenceContext.asInstType(type3), checkContext);
                }
            });
        } else {
            ListBuffer<Type> listBuffer = new ListBuffer<Type>();
            if (type.hasTag(TypeTag.CLASS)) {
                if (type.isCompound()) {
                    listBuffer.append(this.types.removeWildcards(type3));
                    for (Object object : ((Type.IntersectionClassType)this.pt()).interfaces_field) {
                        if (object == type3) continue;
                        listBuffer.append(this.types.removeWildcards((Type)object));
                    }
                } else {
                    listBuffer.append(this.types.removeWildcards(type3));
                }
            }
            jCFunctionalExpression.targets = listBuffer.toList();
            if (checkContext.deferredAttrContext().mode == DeferredAttr.AttrMode.CHECK && type != Type.recoveryType) {
                try {
                    Symbol.ClassSymbol classSymbol = this.types.makeFunctionalInterfaceClass(env, this.names.empty, List.of(jCFunctionalExpression.targets.head), 1024L);
                    if (classSymbol != null) {
                        this.chk.checkImplementations(env.tree, classSymbol, classSymbol);
                    }
                } catch (Types.FunctionDescriptorLookupError functionDescriptorLookupError) {
                    Object object;
                    object = functionDescriptorLookupError.getDiagnostic();
                    this.resultInfo.checkContext.report(env.tree, (JCDiagnostic)object);
                }
            }
        }
    }

    @Override
    public void visitParens(JCTree.JCParens jCParens) {
        Type type = this.attribTree(jCParens.expr, this.env, this.resultInfo);
        this.result = this.check(jCParens, type, this.pkind(), this.resultInfo);
        Symbol symbol = TreeInfo.symbol(jCParens);
        if (symbol != null && (symbol.kind & 3) != 0) {
            this.log.error(jCParens.pos(), "illegal.start.of.type", new Object[0]);
        }
    }

    @Override
    public void visitAssign(JCTree.JCAssign jCAssign) {
        Type type = this.attribTree(jCAssign.lhs, this.env.dup(jCAssign), this.varInfo);
        Type type2 = this.capture(type);
        this.attribExpr(jCAssign.rhs, this.env, type);
        this.result = this.check(jCAssign, type2, 12, this.resultInfo);
    }

    @Override
    public void visitAssignop(JCTree.JCAssignOp jCAssignOp) {
        Type type = this.attribTree(jCAssignOp.lhs, this.env, this.varInfo);
        Type type2 = this.attribExpr(jCAssignOp.rhs, this.env);
        Symbol symbol = jCAssignOp.operator = this.rs.resolveBinaryOperator(jCAssignOp.pos(), jCAssignOp.getTag().noAssignOp(), this.env, type, type2);
        if (symbol.kind == 16 && !type.isErroneous() && !type2.isErroneous()) {
            this.chk.checkOperator(jCAssignOp.pos(), (Symbol.OperatorSymbol)symbol, jCAssignOp.getTag().noAssignOp(), type, type2);
            this.chk.checkDivZero(jCAssignOp.rhs.pos(), symbol, type2);
            this.chk.checkCastable(jCAssignOp.rhs.pos(), symbol.type.getReturnType(), type);
        }
        this.result = this.check(jCAssignOp, type, 12, this.resultInfo);
    }

    @Override
    public void visitUnary(JCTree.JCUnary jCUnary) {
        Type type = jCUnary.getTag().isIncOrDecUnaryOp() ? this.attribTree(jCUnary.arg, this.env, this.varInfo) : this.chk.checkNonVoid(jCUnary.arg.pos(), this.attribExpr(jCUnary.arg, this.env));
        Symbol symbol = jCUnary.operator = this.rs.resolveUnaryOperator(jCUnary.pos(), jCUnary.getTag(), this.env, type);
        Type type2 = this.types.createErrorType(jCUnary.type);
        if (symbol.kind == 16 && !type.isErroneous()) {
            Type type3;
            type2 = jCUnary.getTag().isIncOrDecUnaryOp() ? jCUnary.arg.type : symbol.type.getReturnType();
            int n = ((Symbol.OperatorSymbol)symbol).opcode;
            if (type.constValue() != null && (type3 = this.cfolder.fold1(n, type)) != null) {
                type2 = this.cfolder.coerce(type3, type2);
            }
        }
        this.result = this.check(jCUnary, type2, 12, this.resultInfo);
    }

    @Override
    public void visitBinary(JCTree.JCBinary jCBinary) {
        Type type = this.chk.checkNonVoid(jCBinary.lhs.pos(), this.attribExpr(jCBinary.lhs, this.env));
        Type type2 = this.chk.checkNonVoid(jCBinary.lhs.pos(), this.attribExpr(jCBinary.rhs, this.env));
        Symbol symbol = jCBinary.operator = this.rs.resolveBinaryOperator(jCBinary.pos(), jCBinary.getTag(), this.env, type, type2);
        Type type3 = this.types.createErrorType(jCBinary.type);
        if (symbol.kind == 16 && !type.isErroneous() && !type2.isErroneous()) {
            Type type4;
            type3 = symbol.type.getReturnType();
            int n = this.chk.checkOperator(jCBinary.lhs.pos(), (Symbol.OperatorSymbol)symbol, jCBinary.getTag(), type, type2);
            if (type.constValue() != null && type2.constValue() != null && (type4 = this.cfolder.fold2(n, type, type2)) != null) {
                type3 = this.cfolder.coerce(type4, type3);
            }
            if (!(n != 165 && n != 166 || this.types.isEqualityComparable(type, type2, new Warner(jCBinary.pos())))) {
                this.log.error(jCBinary.pos(), "incomparable.types", type, type2);
            }
            this.chk.checkDivZero(jCBinary.rhs.pos(), symbol, type2);
        }
        this.result = this.check(jCBinary, type3, 12, this.resultInfo);
    }

    @Override
    public void visitTypeCast(JCTree.JCTypeCast jCTypeCast) {
        Type type;
        Type type2 = this.attribType(jCTypeCast.clazz, this.env);
        this.chk.validate(jCTypeCast.clazz, this.env, false);
        Env<AttrContext> env = this.env.dup(jCTypeCast);
        JCTree.JCExpression jCExpression = TreeInfo.skipParens(jCTypeCast.expr);
        boolean bl = this.allowPoly && (jCExpression.hasTag(JCTree.Tag.LAMBDA) || jCExpression.hasTag(JCTree.Tag.REFERENCE));
        ResultInfo resultInfo = bl ? new ResultInfo(12, type2, new Check.NestedCheckContext(this.resultInfo.checkContext){

            @Override
            public boolean compatible(Type type, Type type2, Warner warner) {
                return Attr.this.types.isCastable(type, type2, warner);
            }
        }) : this.unknownExprInfo;
        Type type3 = this.attribTree(jCTypeCast.expr, env, resultInfo);
        Type type4 = type = bl ? type2 : this.chk.checkCastable(jCTypeCast.expr.pos(), type3, type2);
        if (type3.constValue() != null) {
            type = this.cfolder.coerce(type3, type);
        }
        this.result = this.check(jCTypeCast, this.capture(type), 12, this.resultInfo);
        if (!bl) {
            this.chk.checkRedundantCast(env, jCTypeCast);
        }
    }

    @Override
    public void visitTypeTest(JCTree.JCInstanceOf jCInstanceOf) {
        Type type = this.chk.checkNullOrRefType(jCInstanceOf.expr.pos(), this.attribExpr(jCInstanceOf.expr, this.env));
        Type type2 = this.attribType(jCInstanceOf.clazz, this.env);
        if (!type2.hasTag(TypeTag.TYPEVAR)) {
            type2 = this.chk.checkClassOrArrayType(jCInstanceOf.clazz.pos(), type2);
        }
        if (!type2.isErroneous() && !this.types.isReifiable(type2)) {
            this.log.error(jCInstanceOf.clazz.pos(), "illegal.generic.type.for.instof", new Object[0]);
            type2 = this.types.createErrorType(type2);
        }
        this.chk.validate(jCInstanceOf.clazz, this.env, false);
        this.chk.checkCastable(jCInstanceOf.expr.pos(), type, type2);
        this.result = this.check(jCInstanceOf, this.syms.booleanType, 12, this.resultInfo);
    }

    @Override
    public void visitIndexed(JCTree.JCArrayAccess jCArrayAccess) {
        Type type = this.types.createErrorType(jCArrayAccess.type);
        Type type2 = this.attribExpr(jCArrayAccess.indexed, this.env);
        this.attribExpr(jCArrayAccess.index, this.env, this.syms.intType);
        if (this.types.isArray(type2)) {
            type = this.types.elemtype(type2);
        } else if (!type2.hasTag(TypeTag.ERROR)) {
            this.log.error(jCArrayAccess.pos(), "array.req.but.found", type2);
        }
        if ((this.pkind() & 4) == 0) {
            type = this.capture(type);
        }
        this.result = this.check(jCArrayAccess, type, 4, this.resultInfo);
    }

    @Override
    public void visitIdent(JCTree.JCIdent jCIdent) {
        Env env;
        Symbol symbol;
        if (this.pt().hasTag(TypeTag.METHOD) || this.pt().hasTag(TypeTag.FORALL)) {
            ((AttrContext)this.env.info).pendingResolutionPhase = null;
            symbol = this.rs.resolveMethod(jCIdent.pos(), this.env, jCIdent.name, this.pt().getParameterTypes(), this.pt().getTypeArguments());
        } else {
            symbol = jCIdent.sym != null && jCIdent.sym.kind != 4 ? jCIdent.sym : this.rs.resolveIdent(jCIdent.pos(), this.env, jCIdent.name, this.pkind());
        }
        jCIdent.sym = symbol;
        Env<AttrContext> env2 = this.env;
        boolean bl = false;
        if (this.env.enclClass.sym.owner.kind != 1 && (symbol.kind & 0x16) != 0 && symbol.owner.kind == 2 && jCIdent.name != this.names._this && jCIdent.name != this.names._super) {
            while (env2.outer != null && !symbol.isMemberOf(env2.enclClass.sym, this.types)) {
                if ((env2.enclClass.sym.flags() & 0x400000L) != 0L) {
                    bl = !this.allowAnonOuterThis;
                }
                env2 = env2.outer;
            }
        }
        if (symbol.kind == 4) {
            env = (Symbol.VarSymbol)symbol;
            this.checkInit(jCIdent, this.env, (Symbol.VarSymbol)((Object)env), false);
            if (this.pkind() == 4) {
                this.checkAssignable(jCIdent.pos(), (Symbol.VarSymbol)((Object)env), null, this.env);
            }
        }
        if ((((AttrContext)env2.info).isSelfCall || bl) && (symbol.kind & 0x14) != 0 && symbol.owner.kind == 2 && (symbol.flags() & 8L) == 0L) {
            this.chk.earlyRefError(jCIdent.pos(), symbol.kind == 4 ? symbol : this.thisSym(jCIdent.pos(), this.env));
        }
        env = this.env;
        if (symbol.kind != 63 && symbol.kind != 2 && symbol.owner != null && symbol.owner != env.enclClass.sym) {
            while (env.outer != null && !this.rs.isAccessible(this.env, env.enclClass.sym.type, symbol)) {
                env = env.outer;
            }
        }
        if (((AttrContext)this.env.info).isSerializable) {
            this.chk.checkElemAccessFromSerializableLambda(jCIdent);
        }
        this.result = this.checkId(jCIdent, env.enclClass.sym.type, symbol, this.env, this.resultInfo);
    }

    @Override
    public void visitSelect(JCTree.JCFieldAccess jCFieldAccess) {
        AnnoConstruct annoConstruct;
        AnnoConstruct annoConstruct2;
        int n = 0;
        if (jCFieldAccess.name == this.names._this || jCFieldAccess.name == this.names._super || jCFieldAccess.name == this.names._class) {
            n = 2;
        } else {
            if ((this.pkind() & 1) != 0) {
                n |= 1;
            }
            if ((this.pkind() & 2) != 0) {
                n = n | 2 | 1;
            }
            if ((this.pkind() & 0x1C) != 0) {
                n = n | 0xC | 2;
            }
        }
        AnnoConstruct annoConstruct3 = this.attribTree(jCFieldAccess.selected, this.env, new ResultInfo(n, Infer.anyPoly));
        if ((this.pkind() & 3) == 0) {
            annoConstruct3 = this.capture((Type)annoConstruct3);
        }
        if (n == 2) {
            annoConstruct2 = annoConstruct3;
            while (((Type)annoConstruct2).hasTag(TypeTag.ARRAY)) {
                annoConstruct2 = ((Type.ArrayType)((Type)annoConstruct2).unannotatedType()).elemtype;
            }
            if (((Type)annoConstruct2).hasTag(TypeTag.TYPEVAR)) {
                this.log.error(jCFieldAccess.pos(), "type.var.cant.be.deref", new Object[0]);
                this.result = jCFieldAccess.type = this.types.createErrorType(jCFieldAccess.name, annoConstruct3.tsym, (Type)annoConstruct3);
                jCFieldAccess.sym = jCFieldAccess.type.tsym;
                return;
            }
        }
        annoConstruct2 = TreeInfo.symbol(jCFieldAccess.selected);
        boolean bl = ((AttrContext)this.env.info).selectSuper;
        ((AttrContext)this.env.info).selectSuper = annoConstruct2 != null && ((Symbol)annoConstruct2).name == this.names._super;
        ((AttrContext)this.env.info).pendingResolutionPhase = null;
        Symbol symbol = this.selectSym(jCFieldAccess, (Symbol)annoConstruct2, (Type)annoConstruct3, this.env, this.resultInfo);
        if (symbol.kind == 4 && symbol.name != this.names._super && ((AttrContext)this.env.info).defaultSuperCallSite != null) {
            this.log.error(jCFieldAccess.selected.pos(), "not.encl.class", annoConstruct3.tsym);
            symbol = this.syms.errSymbol;
        }
        if (symbol.exists() && !Attr.isType(symbol) && (this.pkind() & 3) != 0) {
            annoConstruct3 = this.capture((Type)annoConstruct3);
            symbol = this.selectSym(jCFieldAccess, (Symbol)annoConstruct2, (Type)annoConstruct3, this.env, this.resultInfo);
        }
        boolean bl2 = ((AttrContext)this.env.info).lastResolveVarargs();
        jCFieldAccess.sym = symbol;
        if (annoConstruct3.hasTag(TypeTag.TYPEVAR) && !Attr.isType(symbol) && symbol.kind != 63) {
            while (annoConstruct3.hasTag(TypeTag.TYPEVAR)) {
                annoConstruct3 = annoConstruct3.getUpperBound();
            }
            annoConstruct3 = this.capture((Type)annoConstruct3);
        }
        if (symbol.kind == 4) {
            annoConstruct = (Symbol.VarSymbol)symbol;
            this.checkInit(jCFieldAccess, this.env, (Symbol.VarSymbol)annoConstruct, true);
            if (this.pkind() == 4) {
                this.checkAssignable(jCFieldAccess.pos(), (Symbol.VarSymbol)annoConstruct, jCFieldAccess.selected, this.env);
            }
        }
        if (annoConstruct2 != null && ((Symbol)annoConstruct2).kind == 4 && ((Symbol.VarSymbol)annoConstruct2).isResourceVariable() && symbol.kind == 16 && symbol.name.equals(this.names.close) && symbol.overrides(this.syms.autoCloseableClose, ((Symbol)annoConstruct2).type.tsym, this.types, true) && ((AttrContext)this.env.info).lint.isEnabled(Lint.LintCategory.TRY)) {
            this.log.warning(Lint.LintCategory.TRY, jCFieldAccess, "try.explicit.close.call", new Object[0]);
        }
        if (Attr.isType(symbol) && (annoConstruct2 == null || (((Symbol)annoConstruct2).kind & 3) == 0)) {
            jCFieldAccess.type = this.check(jCFieldAccess.selected, this.pt(), annoConstruct2 == null ? 12 : ((Symbol)annoConstruct2).kind, new ResultInfo(3, this.pt()));
        }
        if (Attr.isType((Symbol)annoConstruct2)) {
            if (symbol.name == this.names._this) {
                if (((AttrContext)this.env.info).isSelfCall && annoConstruct3.tsym == this.env.enclClass.sym) {
                    this.chk.earlyRefError(jCFieldAccess.pos(), symbol);
                }
            } else if (!((symbol.flags() & 8L) != 0L || this.env.next.tree.hasTag(JCTree.Tag.REFERENCE) || symbol.name == this.names._super || symbol.kind != 4 && symbol.kind != 16)) {
                Resolve resolve = this.rs;
                resolve.getClass();
                this.rs.accessBase(new Resolve.StaticError(resolve, symbol), jCFieldAccess.pos(), (Type)annoConstruct3, symbol.name, true);
            }
            if (!this.allowStaticInterfaceMethods && ((Symbol)annoConstruct2).isInterface() && symbol.isStatic() && symbol.kind == 16) {
                this.log.error(jCFieldAccess.pos(), "static.intf.method.invoke.not.supported.in.source", this.sourceName);
            }
        } else if (symbol.kind != 63 && (symbol.flags() & 8L) != 0L && symbol.name != this.names._class) {
            this.chk.warnStatic(jCFieldAccess, "static.not.qualified.by.type", Kinds.kindName(symbol.kind), symbol.owner);
        }
        if (((AttrContext)this.env.info).selectSuper && (symbol.flags() & 8L) == 0L) {
            this.rs.checkNonAbstract(jCFieldAccess.pos(), symbol);
            if (annoConstruct3.isRaw() && (annoConstruct = this.types.asSuper(this.env.enclClass.sym.type, annoConstruct3.tsym)) != null) {
                annoConstruct3 = annoConstruct;
            }
        }
        if (((AttrContext)this.env.info).isSerializable) {
            this.chk.checkElemAccessFromSerializableLambda(jCFieldAccess);
        }
        ((AttrContext)this.env.info).selectSuper = bl;
        this.result = this.checkId(jCFieldAccess, (Type)annoConstruct3, symbol, this.env, this.resultInfo);
    }

    private Symbol selectSym(JCTree.JCFieldAccess jCFieldAccess, Symbol symbol, Type type, Env<AttrContext> env, ResultInfo resultInfo) {
        JCDiagnostic.DiagnosticPosition diagnosticPosition = jCFieldAccess.pos();
        Name name = jCFieldAccess.name;
        switch (type.getTag()) {
            case PACKAGE: {
                return this.rs.accessBase(this.rs.findIdentInPackage(env, type.tsym, name, resultInfo.pkind), diagnosticPosition, symbol, type, name, true);
            }
            case ARRAY: 
            case CLASS: {
                if (resultInfo.pt.hasTag(TypeTag.METHOD) || resultInfo.pt.hasTag(TypeTag.FORALL)) {
                    return this.rs.resolveQualifiedMethod(diagnosticPosition, env, symbol, type, name, resultInfo.pt.getParameterTypes(), resultInfo.pt.getTypeArguments());
                }
                if (name == this.names._this || name == this.names._super) {
                    return this.rs.resolveSelf(diagnosticPosition, env, type.tsym, name);
                }
                if (name == this.names._class) {
                    Type type2 = this.syms.classType;
                    List<Type> list = this.allowGenerics ? List.of(this.types.erasure(type)) : List.nil();
                    type2 = new Type.ClassType(type2.getEnclosingType(), list, type2.tsym);
                    return new Symbol.VarSymbol(25L, this.names._class, type2, type.tsym);
                }
                Symbol symbol2 = this.rs.findIdentInType(env, type, name, resultInfo.pkind);
                if ((resultInfo.pkind & 0x80) == 0) {
                    symbol2 = this.rs.accessBase(symbol2, diagnosticPosition, symbol, type, name, true);
                }
                return symbol2;
            }
            case WILDCARD: {
                throw new AssertionError(jCFieldAccess);
            }
            case TYPEVAR: {
                Symbol symbol3;
                Symbol symbol4;
                Symbol symbol5 = symbol4 = type.getUpperBound() != null ? this.selectSym(jCFieldAccess, symbol, this.capture(type.getUpperBound()), env, resultInfo) : null;
                if (symbol4 == null) {
                    this.log.error(diagnosticPosition, "type.var.cant.be.deref", new Object[0]);
                    return this.syms.errSymbol;
                }
                if ((symbol4.flags() & 2L) != 0L) {
                    Resolve resolve = this.rs;
                    resolve.getClass();
                    symbol3 = new Resolve.AccessError(resolve, env, type, symbol4);
                } else {
                    symbol3 = symbol4;
                }
                Symbol symbol6 = symbol3;
                this.rs.accessBase(symbol6, diagnosticPosition, symbol, type, name, true);
                return symbol4;
            }
            case ERROR: {
                return this.types.createErrorType((Name)name, (Symbol.TypeSymbol)type.tsym, (Type)type).tsym;
            }
        }
        if (name == this.names._class) {
            Type type3 = this.syms.classType;
            Type type4 = this.types.boxedClass((Type)type).type;
            type3 = new Type.ClassType(type3.getEnclosingType(), List.of(type4), type3.tsym);
            return new Symbol.VarSymbol(25L, this.names._class, type3, type.tsym);
        }
        this.log.error(diagnosticPosition, "cant.deref", type);
        return this.syms.errSymbol;
    }

    Type checkId(JCTree jCTree, Type type, Symbol symbol, Env<AttrContext> env, ResultInfo resultInfo) {
        return resultInfo.pt.hasTag(TypeTag.FORALL) || resultInfo.pt.hasTag(TypeTag.METHOD) ? this.checkMethodId(jCTree, type, symbol, env, resultInfo) : this.checkIdInternal(jCTree, type, symbol, resultInfo.pt, env, resultInfo);
    }

    Type checkMethodId(JCTree jCTree, Type type, Symbol symbol, Env<AttrContext> env, ResultInfo resultInfo) {
        boolean bl = (symbol.baseSymbol().flags() & 0x400000000000L) != 0L;
        return bl ? this.checkSigPolyMethodId(jCTree, type, symbol, env, resultInfo) : this.checkMethodIdInternal(jCTree, type, symbol, env, resultInfo);
    }

    Type checkSigPolyMethodId(JCTree jCTree, Type type, Symbol symbol, Env<AttrContext> env, ResultInfo resultInfo) {
        this.checkMethodIdInternal(jCTree, type, symbol.baseSymbol(), env, resultInfo);
        ((AttrContext)env.info).pendingResolutionPhase = Resolve.MethodResolutionPhase.BASIC;
        return symbol.type;
    }

    Type checkMethodIdInternal(JCTree jCTree, Type type, Symbol symbol, Env<AttrContext> env, ResultInfo resultInfo) {
        if ((resultInfo.pkind & 0x20) != 0) {
            Type type2 = resultInfo.pt;
            DeferredAttr deferredAttr = this.deferredAttr;
            deferredAttr.getClass();
            Type type3 = type2.map(new DeferredAttr.RecoveryDeferredTypeMap(deferredAttr, DeferredAttr.AttrMode.SPECULATIVE, symbol, ((AttrContext)env.info).pendingResolutionPhase));
            Type type4 = this.checkIdInternal(jCTree, type, symbol, type3, env, resultInfo);
            Type type5 = resultInfo.pt;
            DeferredAttr deferredAttr2 = this.deferredAttr;
            deferredAttr2.getClass();
            type5.map(new DeferredAttr.RecoveryDeferredTypeMap(deferredAttr2, DeferredAttr.AttrMode.CHECK, symbol, ((AttrContext)env.info).pendingResolutionPhase));
            return type4;
        }
        return this.checkIdInternal(jCTree, type, symbol, resultInfo.pt, env, resultInfo);
    }

    Type checkIdInternal(JCTree jCTree, Type type, Symbol symbol, Type type2, Env<AttrContext> env, ResultInfo resultInfo) {
        Type type3;
        if (type2.isErroneous()) {
            return this.types.createErrorType(type);
        }
        switch (symbol.kind) {
            case 2: {
                type3 = symbol.type;
                if (!type3.hasTag(TypeTag.CLASS)) break;
                this.chk.checkForBadAuxiliaryClassAccess(jCTree.pos(), env, (Symbol.ClassSymbol)symbol);
                Type type4 = type3.getEnclosingType();
                if (type3.tsym.type.getTypeArguments().nonEmpty()) {
                    type3 = this.types.erasure(type3);
                    break;
                }
                if (!type4.hasTag(TypeTag.CLASS) || type == type4) break;
                Type type5 = type;
                if (type5.hasTag(TypeTag.CLASS)) {
                    type5 = this.types.asEnclosingSuper(type, type4.tsym);
                }
                if (type5 == null) {
                    type5 = this.types.erasure(type4);
                }
                if (type5 == type4) break;
                type3 = new Type.ClassType(type5, List.nil(), type3.tsym);
                break;
            }
            case 4: {
                Type type6;
                Symbol.VarSymbol varSymbol = (Symbol.VarSymbol)symbol;
                if (this.allowGenerics && resultInfo.pkind == 4 && varSymbol.owner.kind == 2 && (varSymbol.flags() & 8L) == 0L && (type.hasTag(TypeTag.CLASS) || type.hasTag(TypeTag.TYPEVAR)) && (type6 = this.types.asOuterSuper(type, varSymbol.owner)) != null && type6.isRaw() && !this.types.isSameType(varSymbol.type, varSymbol.erasure(this.types))) {
                    this.chk.warnUnchecked(jCTree.pos(), "unchecked.assign.to.var", varSymbol, type6);
                }
                Type type7 = type3 = symbol.owner.kind == 2 && symbol.name != this.names._this && symbol.name != this.names._super ? this.types.memberType(type, symbol) : symbol.type;
                if (varSymbol.getConstValue() != null && this.isStaticReference(jCTree)) {
                    type3 = type3.constType(varSymbol.getConstValue());
                }
                if (resultInfo.pkind != 12) break;
                type3 = this.capture(type3);
                break;
            }
            case 16: {
                type3 = this.checkMethod(type, symbol, new ResultInfo(resultInfo.pkind, resultInfo.pt.getReturnType(), resultInfo.checkContext), env, TreeInfo.args(env.tree), resultInfo.pt.getParameterTypes(), resultInfo.pt.getTypeArguments());
                break;
            }
            case 1: 
            case 63: {
                type3 = symbol.type;
                break;
            }
            default: {
                throw new AssertionError((Object)("unexpected kind: " + symbol.kind + " in tree " + jCTree));
            }
        }
        if (symbol.name != this.names.init) {
            this.chk.checkDeprecated(jCTree.pos(), ((AttrContext)env.info).scope.owner, symbol);
            this.chk.checkSunAPI(jCTree.pos(), symbol);
            this.chk.checkProfile(jCTree.pos(), symbol);
        }
        return this.check(jCTree, type3, symbol.kind, resultInfo);
    }

    private void checkInit(JCTree jCTree, Env<AttrContext> env, Symbol.VarSymbol varSymbol, boolean bl) {
        if (!(((AttrContext)env.info).enclVar != varSymbol && varSymbol.pos <= jCTree.pos || varSymbol.owner.kind != 2 || this.enclosingInitEnv(env) == null || varSymbol.owner != ((AttrContext)env.info).scope.owner.enclClass() || (varSymbol.flags() & 8L) != 0L != Resolve.isStatic(env) || env.tree.hasTag(JCTree.Tag.ASSIGN) && TreeInfo.skipParens(((JCTree.JCAssign)env.tree).lhs) == jCTree)) {
            String string;
            String string2 = string = ((AttrContext)env.info).enclVar == varSymbol ? "self.ref" : "forward.ref";
            if (!bl || this.isStaticEnumField(varSymbol)) {
                this.log.error(jCTree.pos(), "illegal." + string, new Object[0]);
            } else if (this.useBeforeDeclarationWarning) {
                this.log.warning(jCTree.pos(), string, varSymbol);
            }
        }
        varSymbol.getConstValue();
        this.checkEnumInitializer(jCTree, env, varSymbol);
    }

    Env<AttrContext> enclosingInitEnv(Env<AttrContext> env) {
        while (true) {
            switch (env.tree.getTag()) {
                case VARDEF: {
                    JCTree.JCVariableDecl jCVariableDecl = (JCTree.JCVariableDecl)env.tree;
                    if (jCVariableDecl.sym.owner.kind != 2) break;
                    return env;
                }
                case BLOCK: {
                    if (!env.next.tree.hasTag(JCTree.Tag.CLASSDEF)) break;
                    return env;
                }
                case METHODDEF: 
                case CLASSDEF: 
                case TOPLEVEL: {
                    return null;
                }
            }
            Assert.checkNonNull(env.next);
            env = env.next;
        }
    }

    private void checkEnumInitializer(JCTree jCTree, Env<AttrContext> env, Symbol.VarSymbol varSymbol) {
        if (this.isStaticEnumField(varSymbol)) {
            Symbol.ClassSymbol classSymbol = ((AttrContext)env.info).scope.owner.enclClass();
            if (classSymbol == null || classSymbol.owner == null) {
                return;
            }
            if (varSymbol.owner != classSymbol && !this.types.isSubtype(classSymbol.type, varSymbol.owner.type)) {
                return;
            }
            if (!Resolve.isInitializer(env)) {
                return;
            }
            this.log.error(jCTree.pos(), "illegal.enum.static.ref", new Object[0]);
        }
    }

    private boolean isStaticEnumField(Symbol.VarSymbol varSymbol) {
        return Flags.isEnum(varSymbol.owner) && Flags.isStatic(varSymbol) && !Flags.isConstant(varSymbol) && varSymbol.name != this.names._class;
    }

    public Type checkMethod(Type type, final Symbol symbol, ResultInfo resultInfo, Env<AttrContext> env, List<JCTree.JCExpression> list, List<Type> list2, List<Type> list3) {
        Object object;
        Object object3;
        if (this.allowGenerics && (symbol.flags() & 8L) == 0L && (type.hasTag(TypeTag.CLASS) || type.hasTag(TypeTag.TYPEVAR)) && (object3 = this.types.asOuterSuper(type, symbol.owner)) != null && ((Type)object3).isRaw() && !this.types.isSameTypes(symbol.type.getParameterTypes(), symbol.erasure(this.types).getParameterTypes())) {
            this.chk.warnUnchecked(env.tree.pos(), "unchecked.call.mbr.of.raw.type", symbol, object3);
        }
        if (((AttrContext)env.info).defaultSuperCallSite != null) {
            for (Type object22 : this.types.interfaces(env.enclClass.type).prepend(this.types.supertype(env.enclClass.type))) {
                if (!object22.tsym.isSubClass(symbol.enclClass(), this.types) || this.types.isSameType(object22, ((AttrContext)env.info).defaultSuperCallSite) || !((List)(object = this.types.interfaceCandidates(object22, (Symbol.MethodSymbol)symbol))).nonEmpty() || ((List)object).head == symbol || !((Symbol.MethodSymbol)((List)object).head).overrides(symbol, ((Symbol.MethodSymbol)((List)object).head).enclClass(), this.types, true)) continue;
                this.log.error(env.tree.pos(), "illegal.default.super.call", ((AttrContext)env.info).defaultSuperCallSite, this.diags.fragment("overridden.default", symbol, object22));
                break;
            }
            ((AttrContext)env.info).defaultSuperCallSite = null;
        }
        if (symbol.isStatic() && type.isInterface() && env.tree.hasTag(JCTree.Tag.APPLY)) {
            object3 = (JCTree.JCMethodInvocation)env.tree;
            if (((JCTree.JCMethodInvocation)object3).meth.hasTag(JCTree.Tag.SELECT) && !TreeInfo.isStaticSelector(((JCTree.JCFieldAccess)((JCTree.JCMethodInvocation)object3).meth).selected, this.names)) {
                this.log.error(env.tree.pos(), "illegal.static.intf.meth.call", type);
            }
        }
        this.noteWarner.clear();
        try {
            object3 = this.rs.checkMethod(env, type, symbol, resultInfo, list2, list3, this.noteWarner);
            DeferredAttr deferredAttr = this.deferredAttr;
            deferredAttr.getClass();
            DeferredAttr.DeferredTypeMap deferredTypeMap = new DeferredAttr.DeferredTypeMap(deferredAttr, DeferredAttr.AttrMode.CHECK, symbol, ((AttrContext)env.info).pendingResolutionPhase);
            list2 = Type.map(list2, deferredTypeMap);
            if (this.noteWarner.hasNonSilentLint(Lint.LintCategory.UNCHECKED)) {
                this.chk.warnUnchecked(env.tree.pos(), "unchecked.meth.invocation.applied", Kinds.kindName(symbol), symbol.name, this.rs.methodArguments(symbol.type.getParameterTypes()), this.rs.methodArguments(Type.map(list2, deferredTypeMap)), Kinds.kindName(symbol.location()), symbol.location());
                object3 = new Type.MethodType(((Type)object3).getParameterTypes(), this.types.erasure(((Type)object3).getReturnType()), this.types.erasure(((Type)object3).getThrownTypes()), this.syms.methodClass);
            }
            return this.chk.checkMethod((Type)object3, symbol, env, list, list2, ((AttrContext)env.info).lastResolveVarargs(), resultInfo.checkContext.inferenceContext());
        } catch (Infer.InferenceException inferenceException) {
            resultInfo.checkContext.report(env.tree.pos(), inferenceException.getDiagnostic());
            return this.types.createErrorType(type);
        } catch (Resolve.InapplicableMethodException inapplicableMethodException) {
            final JCDiagnostic jCDiagnostic = inapplicableMethodException.getDiagnostic();
            Resolve resolve = this.rs;
            resolve.getClass();
            object = new Resolve.InapplicableSymbolError(resolve, null){
                {
                    Resolve resolve2 = resolve;
                    resolve2.getClass();
                    super(resolve2, methodResolutionContext);
                }

                @Override
                protected Pair<Symbol, JCDiagnostic> errCandidate() {
                    return new Pair<Symbol, JCDiagnostic>(symbol, jCDiagnostic);
                }
            };
            Resolve resolve2 = this.rs;
            resolve2.getClass();
            List<Type> list4 = Type.map(list2, new Resolve.ResolveDeferredRecoveryMap(resolve2, DeferredAttr.AttrMode.CHECK, symbol, ((AttrContext)env.info).pendingResolutionPhase));
            JCDiagnostic jCDiagnostic2 = ((Resolve.InapplicableSymbolError)object).getDiagnostic(JCDiagnostic.DiagnosticType.ERROR, env.tree, symbol, type, symbol.name, list4, list3);
            this.log.report(jCDiagnostic2);
            return this.types.createErrorType(type);
        }
    }

    @Override
    public void visitLiteral(JCTree.JCLiteral jCLiteral) {
        this.result = this.check(jCLiteral, this.litType(jCLiteral.typetag).constType(jCLiteral.value), 12, this.resultInfo);
    }

    Type litType(TypeTag typeTag) {
        return typeTag == TypeTag.CLASS ? this.syms.stringType : this.syms.typeOfTag[typeTag.ordinal()];
    }

    @Override
    public void visitTypeIdent(JCTree.JCPrimitiveTypeTree jCPrimitiveTypeTree) {
        this.result = this.check(jCPrimitiveTypeTree, this.syms.typeOfTag[jCPrimitiveTypeTree.typetag.ordinal()], 2, this.resultInfo);
    }

    @Override
    public void visitTypeArray(JCTree.JCArrayTypeTree jCArrayTypeTree) {
        Type type = this.attribType((JCTree)jCArrayTypeTree.elemtype, this.env);
        Type.ArrayType arrayType = new Type.ArrayType(type, this.syms.arrayClass);
        this.result = this.check(jCArrayTypeTree, arrayType, 2, this.resultInfo);
    }

    @Override
    public void visitTypeApply(JCTree.JCTypeApply jCTypeApply) {
        Type type = this.types.createErrorType(jCTypeApply.type);
        Type type2 = this.chk.checkClassType(jCTypeApply.clazz.pos(), this.attribType((JCTree)jCTypeApply.clazz, this.env));
        List<Type> list = this.attribTypes(jCTypeApply.arguments, this.env);
        if (type2.hasTag(TypeTag.CLASS)) {
            List<Type> list2 = type2.tsym.type.getTypeArguments();
            if (list.isEmpty()) {
                list = list2;
            }
            if (list.length() == list2.length()) {
                List<Type> list3 = list;
                List<Type> list4 = list2;
                while (list3.nonEmpty()) {
                    list3.head = ((Type)list3.head).withTypeVar((Type)list4.head);
                    list3 = list3.tail;
                    list4 = list4.tail;
                }
                Type type3 = type2.getEnclosingType();
                if (type3.hasTag(TypeTag.CLASS)) {
                    Type type4;
                    JCTree.JCExpression jCExpression = TreeInfo.typeIn(jCTypeApply.clazz);
                    if (jCExpression.hasTag(JCTree.Tag.IDENT)) {
                        type4 = this.env.enclClass.sym.type;
                    } else if (jCExpression.hasTag(JCTree.Tag.SELECT)) {
                        type4 = ((JCTree.JCFieldAccess)jCExpression).selected.type;
                    } else {
                        throw new AssertionError((Object)("" + jCTypeApply));
                    }
                    if (type3.hasTag(TypeTag.CLASS) && type4 != type3) {
                        if (type4.hasTag(TypeTag.CLASS)) {
                            type4 = this.types.asOuterSuper(type4, type3.tsym);
                        }
                        if (type4 == null) {
                            type4 = this.types.erasure(type3);
                        }
                        type3 = type4;
                    }
                }
                type = new Type.ClassType(type3, list, type2.tsym);
            } else {
                if (list2.length() != 0) {
                    this.log.error(jCTypeApply.pos(), "wrong.number.type.args", Integer.toString(list2.length()));
                } else {
                    this.log.error(jCTypeApply.pos(), "type.doesnt.take.params", type2.tsym);
                }
                type = this.types.createErrorType(jCTypeApply.type);
            }
        }
        this.result = this.check(jCTypeApply, type, 2, this.resultInfo);
    }

    @Override
    public void visitTypeUnion(JCTree.JCTypeUnion jCTypeUnion) {
        ListBuffer<Type> listBuffer = new ListBuffer<Type>();
        ListBuffer<Type> listBuffer2 = null;
        for (JCTree.JCExpression object2 : jCTypeUnion.alternatives) {
            Type type = this.attribType((JCTree)object2, this.env);
            type = this.chk.checkType(object2.pos(), this.chk.checkClassType(object2.pos(), type), this.syms.throwableType);
            if (!type.isErroneous()) {
                if (this.chk.intersects(type, listBuffer.toList())) {
                    for (Type type2 : listBuffer) {
                        boolean bl = this.types.isSubtype(type, type2);
                        boolean bl2 = this.types.isSubtype(type2, type);
                        if (!bl && !bl2) continue;
                        Type type3 = bl ? type : type2;
                        Type type4 = bl ? type2 : type;
                        this.log.error(object2.pos(), "multicatch.types.must.be.disjoint", type3, type4);
                    }
                }
                listBuffer.append(type);
                if (listBuffer2 == null) continue;
                listBuffer2.append(type);
                continue;
            }
            if (listBuffer2 == null) {
                listBuffer2 = new ListBuffer<Type>();
                listBuffer2.appendList(listBuffer);
            }
            listBuffer2.append(type);
        }
        Object object = this.check(this.noCheckTree, this.types.lub(listBuffer.toList()), 2, this.resultInfo);
        if (((Type)object).hasTag(TypeTag.CLASS)) {
            List list = (listBuffer2 == null ? listBuffer : listBuffer2).toList();
            object = new Type.UnionClassType((Type.ClassType)object, list);
        }
        jCTypeUnion.type = this.result = object;
    }

    @Override
    public void visitTypeIntersection(JCTree.JCTypeIntersection jCTypeIntersection) {
        this.attribTypes(jCTypeIntersection.bounds, this.env);
        jCTypeIntersection.type = this.result = this.checkIntersection(jCTypeIntersection, jCTypeIntersection.bounds);
    }

    @Override
    public void visitTypeParameter(JCTree.JCTypeParameter jCTypeParameter) {
        Type.TypeVar typeVar = (Type.TypeVar)jCTypeParameter.type;
        if (jCTypeParameter.annotations != null && jCTypeParameter.annotations.nonEmpty()) {
            this.annotateType(jCTypeParameter, jCTypeParameter.annotations);
        }
        if (!typeVar.bound.isErroneous()) {
            typeVar.bound = this.checkIntersection(jCTypeParameter, jCTypeParameter.bounds);
        }
    }

    Type checkIntersection(JCTree jCTree, List<JCTree.JCExpression> list) {
        List<JCTree.JCExpression> list2;
        JCTree.JCExpression jCExpression2;
        HashSet<Type> hashSet = new HashSet<Type>();
        if (list.nonEmpty()) {
            ((JCTree.JCExpression)list.head).type = this.checkBase(((JCTree.JCExpression)list.head).type, (JCTree)list.head, this.env, false, false, false);
            hashSet.add(this.types.erasure(((JCTree.JCExpression)list.head).type));
            if (((JCTree.JCExpression)list.head).type.isErroneous()) {
                return ((JCTree.JCExpression)list.head).type;
            }
            if (((JCTree.JCExpression)list.head).type.hasTag(TypeTag.TYPEVAR)) {
                if (list.tail.nonEmpty()) {
                    this.log.error(((JCTree.JCExpression)list.tail.head).pos(), "type.var.may.not.be.followed.by.other.bounds", new Object[0]);
                    return ((JCTree.JCExpression)list.head).type;
                }
            } else {
                for (JCTree.JCExpression jCExpression2 : list.tail) {
                    jCExpression2.type = this.checkBase(jCExpression2.type, jCExpression2, this.env, false, true, false);
                    if (jCExpression2.type.isErroneous()) {
                        list = List.of(jCExpression2);
                        continue;
                    }
                    if (!jCExpression2.type.hasTag(TypeTag.CLASS)) continue;
                    this.chk.checkNotRepeated(jCExpression2.pos(), this.types.erasure(jCExpression2.type), hashSet);
                }
            }
        }
        if (list.length() == 0) {
            return this.syms.objectType;
        }
        if (list.length() == 1) {
            return ((JCTree.JCExpression)list.head).type;
        }
        Type.IntersectionClassType intersectionClassType = this.types.makeIntersectionType(TreeInfo.types(list));
        if (!((JCTree.JCExpression)list.head).type.isInterface()) {
            jCExpression2 = (JCTree.JCExpression)list.head;
            list2 = list.tail;
        } else {
            jCExpression2 = null;
            list2 = list;
        }
        JCTree.JCClassDecl jCClassDecl = this.make.at(jCTree).ClassDef(this.make.Modifiers(1025L), this.names.empty, List.nil(), jCExpression2, list2, List.nil());
        Symbol.ClassSymbol classSymbol = (Symbol.ClassSymbol)intersectionClassType.tsym;
        Assert.check((classSymbol.flags() & 0x1000000L) != 0L);
        jCClassDecl.sym = classSymbol;
        classSymbol.sourcefile = this.env.toplevel.sourcefile;
        classSymbol.flags_field |= 0x10000000L;
        Env<AttrContext> env = this.enter.classEnv(jCClassDecl, this.env);
        this.typeEnvs.put(classSymbol, env);
        this.attribClass(classSymbol);
        return intersectionClassType;
    }

    @Override
    public void visitWildcard(JCTree.JCWildcard jCWildcard) {
        Type type = jCWildcard.kind.kind == BoundKind.UNBOUND ? this.syms.objectType : this.attribType(jCWildcard.inner, this.env);
        this.result = this.check(jCWildcard, new Type.WildcardType(this.chk.checkRefType(jCWildcard.pos(), type), jCWildcard.kind.kind, this.syms.boundClass), 2, this.resultInfo);
    }

    @Override
    public void visitAnnotation(JCTree.JCAnnotation jCAnnotation) {
        Assert.error("should be handled in Annotate");
    }

    @Override
    public void visitAnnotatedType(JCTree.JCAnnotatedType jCAnnotatedType) {
        Type type = this.attribType((JCTree)jCAnnotatedType.getUnderlyingType(), this.env);
        this.attribAnnotationTypes(jCAnnotatedType.annotations, this.env);
        this.annotateType(jCAnnotatedType, jCAnnotatedType.annotations);
        this.result = jCAnnotatedType.type = type;
    }

    public void annotateType(final JCTree jCTree, final List<JCTree.JCAnnotation> list) {
        this.annotate.typeAnnotation(new Annotate.Worker(){

            @Override
            public String toString() {
                return "annotate " + list + " onto " + jCTree;
            }

            @Override
            public void run() {
                List list2 = Attr.fromAnnotations(list);
                if (list.size() == list2.size()) {
                    jCTree.type = jCTree.type.unannotatedType().annotatedType(list2);
                }
            }
        });
    }

    private static List<Attribute.TypeCompound> fromAnnotations(List<JCTree.JCAnnotation> list) {
        if (list.isEmpty()) {
            return List.nil();
        }
        ListBuffer<Attribute.TypeCompound> listBuffer = new ListBuffer<Attribute.TypeCompound>();
        for (JCTree.JCAnnotation jCAnnotation : list) {
            if (jCAnnotation.attribute == null) continue;
            listBuffer.append((Attribute.TypeCompound)jCAnnotation.attribute);
        }
        return listBuffer.toList();
    }

    @Override
    public void visitErroneous(JCTree.JCErroneous jCErroneous) {
        if (jCErroneous.errs != null) {
            for (JCTree jCTree : jCErroneous.errs) {
                this.attribTree(jCTree, this.env, new ResultInfo(63, this.pt()));
            }
        }
        this.result = jCErroneous.type = this.syms.errType;
    }

    @Override
    public void visitTree(JCTree jCTree) {
        throw new AssertionError();
    }

    public void attrib(Env<AttrContext> env) {
        if (env.tree.hasTag(JCTree.Tag.TOPLEVEL)) {
            this.attribTopLevel(env);
        } else {
            this.attribClass(env.tree.pos(), env.enclClass.sym);
        }
    }

    public void attribTopLevel(Env<AttrContext> env) {
        JCTree.JCCompilationUnit jCCompilationUnit = env.toplevel;
        try {
            this.annotate.flush();
        } catch (Symbol.CompletionFailure completionFailure) {
            this.chk.completionError(jCCompilationUnit.pos(), completionFailure);
        }
    }

    public void attribClass(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol.ClassSymbol classSymbol) {
        try {
            this.annotate.flush();
            this.attribClass(classSymbol);
        } catch (Symbol.CompletionFailure completionFailure) {
            this.chk.completionError(diagnosticPosition, completionFailure);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void attribClass(Symbol.ClassSymbol classSymbol) throws Symbol.CompletionFailure {
        if (classSymbol.type.hasTag(TypeTag.ERROR)) {
            return;
        }
        this.chk.checkNonCyclic(null, classSymbol.type);
        Type type = this.types.supertype(classSymbol.type);
        if ((classSymbol.flags_field & 0x1000000L) == 0L) {
            if (type.hasTag(TypeTag.CLASS)) {
                this.attribClass((Symbol.ClassSymbol)type.tsym);
            }
            if (classSymbol.owner.kind == 2 && classSymbol.owner.type.hasTag(TypeTag.CLASS)) {
                this.attribClass((Symbol.ClassSymbol)classSymbol.owner);
            }
        }
        if ((classSymbol.flags_field & 0x10000000L) != 0L) {
            Env<AttrContext> env;
            classSymbol.flags_field &= 0xFFFFFFFFEFFFFFFFL;
            Env<AttrContext> env2 = env = this.typeEnvs.get(classSymbol);
            while (((AttrContext)env2.info).lint == null) {
                env2 = env2.next;
            }
            ((AttrContext)env.info).lint = ((AttrContext)env2.info).lint.augment(classSymbol);
            Lint lint = this.chk.setLint(((AttrContext)env.info).lint);
            JavaFileObject javaFileObject = this.log.useSource(classSymbol.sourcefile);
            ResultInfo resultInfo = ((AttrContext)env.info).returnResult;
            try {
                this.deferredLintHandler.flush(env.tree);
                ((AttrContext)env.info).returnResult = null;
                if (type.tsym == this.syms.enumSym && (classSymbol.flags_field & 0x1004000L) == 0L) {
                    this.log.error(env.tree.pos(), "enum.no.subclassing", new Object[0]);
                }
                if (type.tsym != null && (type.tsym.flags_field & 0x4000L) != 0L && (classSymbol.flags_field & 0x1004000L) == 0L) {
                    this.log.error(env.tree.pos(), "enum.types.not.extensible", new Object[0]);
                }
                if (this.isSerializable(classSymbol.type)) {
                    ((AttrContext)env.info).isSerializable = true;
                }
                this.attribClassBody(env, classSymbol);
                this.chk.checkDeprecatedAnnotation(env.tree.pos(), classSymbol);
                this.chk.checkClassOverrideEqualsAndHashIfNeeded(env.tree.pos(), classSymbol);
                this.chk.checkFunctionalInterface((JCTree.JCClassDecl)env.tree, classSymbol);
            } finally {
                ((AttrContext)env.info).returnResult = resultInfo;
                this.log.useSource(javaFileObject);
                this.chk.setLint(lint);
            }
        }
    }

    @Override
    public void visitImport(JCTree.JCImport jCImport) {
    }

    private void attribClassBody(Env<AttrContext> env, Symbol.ClassSymbol classSymbol) {
        Object object;
        List<Object> list;
        JCTree.JCClassDecl jCClassDecl = (JCTree.JCClassDecl)env.tree;
        Assert.check(classSymbol == jCClassDecl.sym);
        this.attribStats(jCClassDecl.typarams, env);
        if (!classSymbol.isAnonymous()) {
            this.chk.validate(jCClassDecl.typarams, env);
            this.chk.validate(jCClassDecl.extending, env);
            this.chk.validate(jCClassDecl.implementing, env);
        }
        classSymbol.markAbstractIfNeeded(this.types);
        if ((classSymbol.flags() & 0x600L) == 0L && !this.relax) {
            this.chk.checkAllDefined(jCClassDecl.pos(), classSymbol);
        }
        if ((classSymbol.flags() & 0x2000L) != 0L) {
            if (jCClassDecl.implementing.nonEmpty()) {
                this.log.error(((JCTree.JCExpression)jCClassDecl.implementing.head).pos(), "cant.extend.intf.annotation", new Object[0]);
            }
            if (jCClassDecl.typarams.nonEmpty()) {
                this.log.error(((JCTree.JCTypeParameter)jCClassDecl.typarams.head).pos(), "intf.annotation.cant.have.type.params", new Object[0]);
            }
            if ((list = classSymbol.attribute(this.syms.repeatableType.tsym)) != null) {
                object = this.getDiagnosticPosition(jCClassDecl, ((Attribute.Compound)((Object)list)).type);
                Assert.checkNonNull(object);
                this.chk.validateRepeatable(classSymbol, (Attribute.Compound)((Object)list), (JCDiagnostic.DiagnosticPosition)object);
            }
        } else {
            this.chk.checkCompatibleSupertypes(jCClassDecl.pos(), classSymbol.type);
            if (this.allowDefaultMethods) {
                this.chk.checkDefaultMethodClashes(jCClassDecl.pos(), classSymbol.type);
            }
        }
        this.chk.checkClassBounds(jCClassDecl.pos(), classSymbol.type);
        jCClassDecl.type = classSymbol.type;
        list = jCClassDecl.typarams;
        while (list.nonEmpty()) {
            Assert.checkNonNull(((AttrContext)env.info).scope.lookup((Name)((JCTree.JCTypeParameter)list.head).name).scope);
            list = list.tail;
        }
        if (!classSymbol.type.allparams().isEmpty() && this.types.isSubtype(classSymbol.type, this.syms.throwableType)) {
            this.log.error(jCClassDecl.extending.pos(), "generic.throwable", new Object[0]);
        }
        this.chk.checkImplementations(jCClassDecl);
        this.checkAutoCloseable(jCClassDecl.pos(), env, classSymbol.type);
        list = jCClassDecl.defs;
        while (list.nonEmpty()) {
            this.attribStat((JCTree)list.head, env);
            if (classSymbol.owner.kind != 1 && ((classSymbol.flags() & 8L) == 0L || classSymbol.name == this.names.empty) && (TreeInfo.flags((JCTree)list.head) & 0x208L) != 0L) {
                object = null;
                if (((JCTree)list.head).hasTag(JCTree.Tag.VARDEF)) {
                    object = ((JCTree.JCVariableDecl)list.head).sym;
                }
                if (object == null || ((Symbol)object).kind != 4 || ((Symbol.VarSymbol)object).getConstValue() == null) {
                    this.log.error(((JCTree)list.head).pos(), "icls.cant.have.static.decl", classSymbol);
                }
            }
            list = list.tail;
        }
        this.chk.checkCyclicConstructors(jCClassDecl);
        this.chk.checkNonCyclicElements(jCClassDecl);
        if (((AttrContext)env.info).lint.isEnabled(Lint.LintCategory.SERIAL) && this.isSerializable(classSymbol.type) && (classSymbol.flags() & 0x4000L) == 0L && this.checkForSerial(classSymbol)) {
            this.checkSerialVersionUID(jCClassDecl, classSymbol);
        }
        if (this.allowTypeAnnos) {
            this.typeAnnotations.organizeTypeAnnotationsBodies(jCClassDecl);
            this.validateTypeAnnotations(jCClassDecl, false);
        }
    }

    boolean checkForSerial(Symbol.ClassSymbol classSymbol) {
        if ((classSymbol.flags() & 0x400L) == 0L) {
            return true;
        }
        return classSymbol.members().anyMatch(anyNonAbstractOrDefaultMethod);
    }

    private JCDiagnostic.DiagnosticPosition getDiagnosticPosition(JCTree.JCClassDecl jCClassDecl, Type type) {
        List<JCTree.JCAnnotation> list = jCClassDecl.mods.annotations;
        while (!list.isEmpty()) {
            if (this.types.isSameType(((JCTree.JCAnnotation)list.head).annotationType.type, type)) {
                return ((JCTree.JCAnnotation)list.head).pos();
            }
            list = list.tail;
        }
        return null;
    }

    boolean isSerializable(Type type) {
        try {
            this.syms.serializableType.complete();
        } catch (Symbol.CompletionFailure completionFailure) {
            return false;
        }
        return this.types.isSubtype(type, this.syms.serializableType);
    }

    private void checkSerialVersionUID(JCTree.JCClassDecl jCClassDecl, Symbol.ClassSymbol classSymbol) {
        Scope.Entry entry = classSymbol.members().lookup(this.names.serialVersionUID);
        while (entry.scope != null && entry.sym.kind != 4) {
            entry = entry.next();
        }
        if (entry.scope == null) {
            this.log.warning(Lint.LintCategory.SERIAL, jCClassDecl.pos(), "missing.SVUID", classSymbol);
            return;
        }
        Symbol.VarSymbol varSymbol = (Symbol.VarSymbol)entry.sym;
        if ((varSymbol.flags() & 0x18L) != 24L) {
            this.log.warning(Lint.LintCategory.SERIAL, TreeInfo.diagnosticPositionFor(varSymbol, jCClassDecl), "improper.SVUID", classSymbol);
        } else if (!varSymbol.type.hasTag(TypeTag.LONG)) {
            this.log.warning(Lint.LintCategory.SERIAL, TreeInfo.diagnosticPositionFor(varSymbol, jCClassDecl), "long.SVUID", classSymbol);
        } else if (varSymbol.getConstValue() == null) {
            this.log.warning(Lint.LintCategory.SERIAL, TreeInfo.diagnosticPositionFor(varSymbol, jCClassDecl), "constant.SVUID", classSymbol);
        }
    }

    private Type capture(Type type) {
        return this.types.capture(type);
    }

    public void validateTypeAnnotations(JCTree jCTree, boolean bl) {
        jCTree.accept(new TypeAnnotationsValidator(bl));
    }

    public void postAttr(JCTree jCTree) {
        new PostAttrAnalyzer().scan(jCTree);
    }

    private static class BreakAttr
    extends RuntimeException {
        static final long serialVersionUID = -6924771130405446405L;
        private Env<AttrContext> env;

        private BreakAttr(Env<AttrContext> env) {
            this.env = env;
        }
    }

    class ExpressionLambdaReturnContext
    extends FunctionalReturnContext {
        JCTree.JCExpression expr;

        ExpressionLambdaReturnContext(JCTree.JCExpression jCExpression, Check.CheckContext checkContext) {
            super(checkContext);
            this.expr = jCExpression;
        }

        @Override
        public boolean compatible(Type type, Type type2, Warner warner) {
            return TreeInfo.isExpressionStatement(this.expr) && type2.hasTag(TypeTag.VOID) || super.compatible(type, type2, warner);
        }
    }

    class FunctionalReturnContext
    extends Check.NestedCheckContext {
        FunctionalReturnContext(Check.CheckContext checkContext) {
            super(checkContext);
        }

        @Override
        public boolean compatible(Type type, Type type2, Warner warner) {
            return Attr.this.chk.basicHandler.compatible(type, this.inferenceContext().asUndetVar(type2), warner);
        }

        @Override
        public void report(JCDiagnostic.DiagnosticPosition diagnosticPosition, JCDiagnostic jCDiagnostic) {
            this.enclosingContext.report(diagnosticPosition, Attr.this.diags.fragment("incompatible.ret.type.in.lambda", jCDiagnostic));
        }
    }

    private class IdentAttributer
    extends SimpleTreeVisitor<Symbol, Env<AttrContext>> {
        private IdentAttributer() {
        }

        @Override
        public Symbol visitMemberSelect(MemberSelectTree memberSelectTree, Env<AttrContext> env) {
            Symbol symbol = (Symbol)this.visit(memberSelectTree.getExpression(), env);
            if (symbol.kind == 63 || symbol.kind == 137) {
                return symbol;
            }
            Name name = (Name)memberSelectTree.getIdentifier();
            if (symbol.kind == 1) {
                env.toplevel.packge = (Symbol.PackageSymbol)symbol;
                return Attr.this.rs.findIdentInPackage(env, (Symbol.TypeSymbol)symbol, name, 3);
            }
            env.enclClass.sym = (Symbol.ClassSymbol)symbol;
            return Attr.this.rs.findMemberType(env, symbol.asType(), name, (Symbol.TypeSymbol)symbol);
        }

        @Override
        public Symbol visitIdentifier(IdentifierTree identifierTree, Env<AttrContext> env) {
            return Attr.this.rs.findIdent(env, (Name)identifierTree.getName(), 3);
        }
    }

    class PostAttrAnalyzer
    extends TreeScanner {
        PostAttrAnalyzer() {
        }

        private void initTypeIfNeeded(JCTree jCTree) {
            if (jCTree.type == null) {
                jCTree.type = jCTree.hasTag(JCTree.Tag.METHODDEF) ? this.dummyMethodType((JCTree.JCMethodDecl)jCTree) : Attr.this.syms.unknownType;
            }
        }

        private Type dummyMethodType(JCTree.JCMethodDecl jCMethodDecl) {
            Type type = Attr.this.syms.unknownType;
            if (jCMethodDecl != null && jCMethodDecl.restype.hasTag(JCTree.Tag.TYPEIDENT)) {
                JCTree.JCPrimitiveTypeTree jCPrimitiveTypeTree = (JCTree.JCPrimitiveTypeTree)jCMethodDecl.restype;
                if (jCPrimitiveTypeTree.typetag == TypeTag.VOID) {
                    type = Attr.this.syms.voidType;
                }
            }
            return new Type.MethodType(List.nil(), type, List.nil(), Attr.this.syms.methodClass);
        }

        private Type dummyMethodType() {
            return this.dummyMethodType(null);
        }

        @Override
        public void scan(JCTree jCTree) {
            if (jCTree == null) {
                return;
            }
            if (jCTree instanceof JCTree.JCExpression) {
                this.initTypeIfNeeded(jCTree);
            }
            super.scan(jCTree);
        }

        @Override
        public void visitIdent(JCTree.JCIdent jCIdent) {
            if (jCIdent.sym == null) {
                jCIdent.sym = Attr.this.syms.unknownSymbol;
            }
        }

        @Override
        public void visitSelect(JCTree.JCFieldAccess jCFieldAccess) {
            if (jCFieldAccess.sym == null) {
                jCFieldAccess.sym = Attr.this.syms.unknownSymbol;
            }
            super.visitSelect(jCFieldAccess);
        }

        @Override
        public void visitClassDef(JCTree.JCClassDecl jCClassDecl) {
            this.initTypeIfNeeded(jCClassDecl);
            if (jCClassDecl.sym == null) {
                jCClassDecl.sym = new Symbol.ClassSymbol(0L, jCClassDecl.name, jCClassDecl.type, Attr.this.syms.noSymbol);
            }
            super.visitClassDef(jCClassDecl);
        }

        @Override
        public void visitMethodDef(JCTree.JCMethodDecl jCMethodDecl) {
            this.initTypeIfNeeded(jCMethodDecl);
            if (jCMethodDecl.sym == null) {
                jCMethodDecl.sym = new Symbol.MethodSymbol(0L, jCMethodDecl.name, jCMethodDecl.type, Attr.this.syms.noSymbol);
            }
            super.visitMethodDef(jCMethodDecl);
        }

        @Override
        public void visitVarDef(JCTree.JCVariableDecl jCVariableDecl) {
            this.initTypeIfNeeded(jCVariableDecl);
            if (jCVariableDecl.sym == null) {
                jCVariableDecl.sym = new Symbol.VarSymbol(0L, jCVariableDecl.name, jCVariableDecl.type, Attr.this.syms.noSymbol);
                jCVariableDecl.sym.adr = 0;
            }
            super.visitVarDef(jCVariableDecl);
        }

        @Override
        public void visitNewClass(JCTree.JCNewClass jCNewClass) {
            if (jCNewClass.constructor == null) {
                jCNewClass.constructor = new Symbol.MethodSymbol(0L, Attr.this.names.init, this.dummyMethodType(), Attr.this.syms.noSymbol);
            }
            if (jCNewClass.constructorType == null) {
                jCNewClass.constructorType = Attr.this.syms.unknownType;
            }
            super.visitNewClass(jCNewClass);
        }

        @Override
        public void visitAssignop(JCTree.JCAssignOp jCAssignOp) {
            if (jCAssignOp.operator == null) {
                jCAssignOp.operator = new Symbol.OperatorSymbol(Attr.this.names.empty, this.dummyMethodType(), -1, (Symbol)Attr.this.syms.noSymbol);
            }
            super.visitAssignop(jCAssignOp);
        }

        @Override
        public void visitBinary(JCTree.JCBinary jCBinary) {
            if (jCBinary.operator == null) {
                jCBinary.operator = new Symbol.OperatorSymbol(Attr.this.names.empty, this.dummyMethodType(), -1, (Symbol)Attr.this.syms.noSymbol);
            }
            super.visitBinary(jCBinary);
        }

        @Override
        public void visitUnary(JCTree.JCUnary jCUnary) {
            if (jCUnary.operator == null) {
                jCUnary.operator = new Symbol.OperatorSymbol(Attr.this.names.empty, this.dummyMethodType(), -1, (Symbol)Attr.this.syms.noSymbol);
            }
            super.visitUnary(jCUnary);
        }

        @Override
        public void visitLambda(JCTree.JCLambda jCLambda) {
            super.visitLambda(jCLambda);
            if (jCLambda.targets == null) {
                jCLambda.targets = List.nil();
            }
        }

        @Override
        public void visitReference(JCTree.JCMemberReference jCMemberReference) {
            super.visitReference(jCMemberReference);
            if (jCMemberReference.sym == null) {
                jCMemberReference.sym = new Symbol.MethodSymbol(0L, Attr.this.names.empty, this.dummyMethodType(), Attr.this.syms.noSymbol);
            }
            if (jCMemberReference.targets == null) {
                jCMemberReference.targets = List.nil();
            }
        }
    }

    class RecoveryInfo
    extends ResultInfo {
        public RecoveryInfo(final DeferredAttr.DeferredAttrContext deferredAttrContext) {
            super(12, Type.recoveryType, new Check.NestedCheckContext(Attr.this.chk.basicHandler){

                @Override
                public DeferredAttr.DeferredAttrContext deferredAttrContext() {
                    return deferredAttrContext;
                }

                @Override
                public boolean compatible(Type type, Type type2, Warner warner) {
                    return true;
                }

                @Override
                public void report(JCDiagnostic.DiagnosticPosition diagnosticPosition, JCDiagnostic jCDiagnostic) {
                    Attr.this.chk.basicHandler.report(diagnosticPosition, jCDiagnostic);
                }
            });
        }
    }

    class ResultInfo {
        final int pkind;
        final Type pt;
        final Check.CheckContext checkContext;

        ResultInfo(int n, Type type) {
            this(n, type, attr.chk.basicHandler);
        }

        protected ResultInfo(int n, Type type, Check.CheckContext checkContext) {
            this.pkind = n;
            this.pt = type;
            this.checkContext = checkContext;
        }

        protected Type check(JCDiagnostic.DiagnosticPosition diagnosticPosition, Type type) {
            return Attr.this.chk.checkType(diagnosticPosition, type, this.pt, this.checkContext);
        }

        protected ResultInfo dup(Type type) {
            return new ResultInfo(this.pkind, type, this.checkContext);
        }

        protected ResultInfo dup(Check.CheckContext checkContext) {
            return new ResultInfo(this.pkind, this.pt, checkContext);
        }

        protected ResultInfo dup(Type type, Check.CheckContext checkContext) {
            return new ResultInfo(this.pkind, type, checkContext);
        }

        public String toString() {
            if (this.pt != null) {
                return this.pt.toString();
            }
            return "";
        }
    }

    private final class TypeAnnotationsValidator
    extends TreeScanner {
        private final boolean sigOnly;

        public TypeAnnotationsValidator(boolean bl) {
            this.sigOnly = bl;
        }

        @Override
        public void visitAnnotation(JCTree.JCAnnotation jCAnnotation) {
            Attr.this.chk.validateTypeAnnotation(jCAnnotation, false);
            super.visitAnnotation(jCAnnotation);
        }

        @Override
        public void visitAnnotatedType(JCTree.JCAnnotatedType jCAnnotatedType) {
            if (!jCAnnotatedType.underlyingType.type.isErroneous()) {
                super.visitAnnotatedType(jCAnnotatedType);
            }
        }

        @Override
        public void visitTypeParameter(JCTree.JCTypeParameter jCTypeParameter) {
            Attr.this.chk.validateTypeAnnotations(jCTypeParameter.annotations, true);
            this.scan(jCTypeParameter.bounds);
        }

        @Override
        public void visitMethodDef(JCTree.JCMethodDecl jCMethodDecl) {
            if (jCMethodDecl.recvparam != null && !jCMethodDecl.recvparam.vartype.type.isErroneous()) {
                this.checkForDeclarationAnnotations(jCMethodDecl.recvparam.mods.annotations, jCMethodDecl.recvparam.vartype.type.tsym);
            }
            if (jCMethodDecl.restype != null && jCMethodDecl.restype.type != null) {
                this.validateAnnotatedType(jCMethodDecl.restype, jCMethodDecl.restype.type);
            }
            if (this.sigOnly) {
                this.scan(jCMethodDecl.mods);
                this.scan(jCMethodDecl.restype);
                this.scan(jCMethodDecl.typarams);
                this.scan(jCMethodDecl.recvparam);
                this.scan(jCMethodDecl.params);
                this.scan(jCMethodDecl.thrown);
            } else {
                this.scan(jCMethodDecl.defaultValue);
                this.scan(jCMethodDecl.body);
            }
        }

        @Override
        public void visitVarDef(JCTree.JCVariableDecl jCVariableDecl) {
            if (jCVariableDecl.sym != null && jCVariableDecl.sym.type != null) {
                this.validateAnnotatedType(jCVariableDecl.vartype, jCVariableDecl.sym.type);
            }
            this.scan(jCVariableDecl.mods);
            this.scan(jCVariableDecl.vartype);
            if (!this.sigOnly) {
                this.scan(jCVariableDecl.init);
            }
        }

        @Override
        public void visitTypeCast(JCTree.JCTypeCast jCTypeCast) {
            if (jCTypeCast.clazz != null && jCTypeCast.clazz.type != null) {
                this.validateAnnotatedType(jCTypeCast.clazz, jCTypeCast.clazz.type);
            }
            super.visitTypeCast(jCTypeCast);
        }

        @Override
        public void visitTypeTest(JCTree.JCInstanceOf jCInstanceOf) {
            if (jCInstanceOf.clazz != null && jCInstanceOf.clazz.type != null) {
                this.validateAnnotatedType(jCInstanceOf.clazz, jCInstanceOf.clazz.type);
            }
            super.visitTypeTest(jCInstanceOf);
        }

        @Override
        public void visitNewClass(JCTree.JCNewClass jCNewClass) {
            if (jCNewClass.clazz != null && jCNewClass.clazz.type != null) {
                if (jCNewClass.clazz.hasTag(JCTree.Tag.ANNOTATED_TYPE)) {
                    this.checkForDeclarationAnnotations(((JCTree.JCAnnotatedType)jCNewClass.clazz).annotations, jCNewClass.clazz.type.tsym);
                }
                if (jCNewClass.def != null) {
                    this.checkForDeclarationAnnotations(jCNewClass.def.mods.annotations, jCNewClass.clazz.type.tsym);
                }
                this.validateAnnotatedType(jCNewClass.clazz, jCNewClass.clazz.type);
            }
            super.visitNewClass(jCNewClass);
        }

        @Override
        public void visitNewArray(JCTree.JCNewArray jCNewArray) {
            if (jCNewArray.elemtype != null && jCNewArray.elemtype.type != null) {
                if (jCNewArray.elemtype.hasTag(JCTree.Tag.ANNOTATED_TYPE)) {
                    this.checkForDeclarationAnnotations(((JCTree.JCAnnotatedType)jCNewArray.elemtype).annotations, jCNewArray.elemtype.type.tsym);
                }
                this.validateAnnotatedType(jCNewArray.elemtype, jCNewArray.elemtype.type);
            }
            super.visitNewArray(jCNewArray);
        }

        @Override
        public void visitClassDef(JCTree.JCClassDecl jCClassDecl) {
            if (this.sigOnly) {
                this.scan(jCClassDecl.mods);
                this.scan(jCClassDecl.typarams);
                this.scan(jCClassDecl.extending);
                this.scan(jCClassDecl.implementing);
            }
            for (JCTree jCTree : jCClassDecl.defs) {
                if (jCTree.hasTag(JCTree.Tag.CLASSDEF)) continue;
                this.scan(jCTree);
            }
        }

        @Override
        public void visitBlock(JCTree.JCBlock jCBlock) {
            if (!this.sigOnly) {
                this.scan(jCBlock.stats);
            }
        }

        private void validateAnnotatedType(JCTree jCTree, Type type) {
            if (type.isPrimitiveOrVoid()) {
                return;
            }
            JCTree jCTree2 = jCTree;
            Type type2 = type;
            boolean bl = true;
            while (bl) {
                Object object;
                Object object2;
                if (jCTree2.hasTag(JCTree.Tag.TYPEAPPLY)) {
                    object2 = type2.getTypeArguments();
                    object = ((JCTree.JCTypeApply)jCTree2).getTypeArguments();
                    if (((List)object).length() > 0 && ((List)object2).length() == ((List)object).length()) {
                        for (int i = 0; i < ((List)object2).length(); ++i) {
                            this.validateAnnotatedType((JCTree)((List)object).get(i), (Type)((List)object2).get(i));
                        }
                    }
                    jCTree2 = ((JCTree.JCTypeApply)jCTree2).clazz;
                }
                if (jCTree2.hasTag(JCTree.Tag.SELECT)) {
                    jCTree2 = ((JCTree.JCFieldAccess)jCTree2).getExpression();
                    if (type2 == null || type2.hasTag(TypeTag.NONE)) continue;
                    type2 = type2.getEnclosingType();
                    continue;
                }
                if (jCTree2.hasTag(JCTree.Tag.ANNOTATED_TYPE)) {
                    object2 = (JCTree.JCAnnotatedType)jCTree2;
                    if (type2 == null || type2.hasTag(TypeTag.NONE)) {
                        if (((List)((JCTree.JCAnnotatedType)object2).getAnnotations()).size() == 1) {
                            Attr.this.log.error(((JCTree.JCAnnotatedType)object2).underlyingType.pos(), "cant.type.annotate.scoping.1", ((JCTree.JCAnnotation)((List)((JCTree.JCAnnotatedType)object2).getAnnotations()).head).attribute);
                        } else {
                            object = new ListBuffer();
                            for (JCTree.JCAnnotation jCAnnotation : ((JCTree.JCAnnotatedType)object2).getAnnotations()) {
                                ((ListBuffer)object).add((Attribute.Compound)jCAnnotation.attribute);
                            }
                            Attr.this.log.error(((JCTree.JCAnnotatedType)object2).underlyingType.pos(), "cant.type.annotate.scoping", ((ListBuffer)object).toList());
                        }
                        bl = false;
                    }
                    jCTree2 = ((JCTree.JCAnnotatedType)object2).underlyingType;
                    continue;
                }
                if (jCTree2.hasTag(JCTree.Tag.IDENT)) {
                    bl = false;
                    continue;
                }
                if (jCTree2.hasTag(JCTree.Tag.WILDCARD)) {
                    object2 = (JCTree.JCWildcard)jCTree2;
                    if (((JCTree.JCWildcard)object2).getKind() == Tree.Kind.EXTENDS_WILDCARD) {
                        this.validateAnnotatedType(((JCTree.JCWildcard)object2).getBound(), ((Type.WildcardType)type2.unannotatedType()).getExtendsBound());
                    } else if (((JCTree.JCWildcard)object2).getKind() == Tree.Kind.SUPER_WILDCARD) {
                        this.validateAnnotatedType(((JCTree.JCWildcard)object2).getBound(), ((Type.WildcardType)type2.unannotatedType()).getSuperBound());
                    }
                    bl = false;
                    continue;
                }
                if (jCTree2.hasTag(JCTree.Tag.TYPEARRAY)) {
                    object2 = (JCTree.JCArrayTypeTree)jCTree2;
                    this.validateAnnotatedType(((JCTree.JCArrayTypeTree)object2).getType(), ((Type.ArrayType)type2.unannotatedType()).getComponentType());
                    bl = false;
                    continue;
                }
                if (jCTree2.hasTag(JCTree.Tag.TYPEUNION)) {
                    object2 = (JCTree.JCTypeUnion)jCTree2;
                    for (JCTree jCTree3 : ((JCTree.JCTypeUnion)object2).getTypeAlternatives()) {
                        this.validateAnnotatedType(jCTree3, jCTree3.type);
                    }
                    bl = false;
                    continue;
                }
                if (jCTree2.hasTag(JCTree.Tag.TYPEINTERSECTION)) {
                    object2 = (JCTree.JCTypeIntersection)jCTree2;
                    for (JCTree jCTree4 : ((JCTree.JCTypeIntersection)object2).getBounds()) {
                        this.validateAnnotatedType(jCTree4, jCTree4.type);
                    }
                    bl = false;
                    continue;
                }
                if (jCTree2.getKind() == Tree.Kind.PRIMITIVE_TYPE || jCTree2.getKind() == Tree.Kind.ERRONEOUS) {
                    bl = false;
                    continue;
                }
                Assert.error("Unexpected tree: " + jCTree2 + " with kind: " + (Object)((Object)jCTree2.getKind()) + " within: " + jCTree + " with kind: " + (Object)((Object)jCTree.getKind()));
            }
        }

        private void checkForDeclarationAnnotations(List<? extends JCTree.JCAnnotation> list, Symbol symbol) {
            for (JCTree.JCAnnotation jCAnnotation : list) {
                if (jCAnnotation.type.isErroneous() || Attr.this.typeAnnotations.annotationType(jCAnnotation.attribute, symbol) != TypeAnnotations.AnnotationType.DECLARATION) continue;
                Attr.this.log.error(jCAnnotation.pos(), "annotation.type.not.applicable", new Object[0]);
            }
        }
    }
}

