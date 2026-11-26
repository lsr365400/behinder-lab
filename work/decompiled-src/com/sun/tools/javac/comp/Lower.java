/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.comp;

import com.sun.tools.javac.code.Attribute;
import com.sun.tools.javac.code.Scope;
import com.sun.tools.javac.code.Source;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.code.Symtab;
import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.code.TypeTag;
import com.sun.tools.javac.code.Types;
import com.sun.tools.javac.comp.Attr;
import com.sun.tools.javac.comp.AttrContext;
import com.sun.tools.javac.comp.Check;
import com.sun.tools.javac.comp.ConstFold;
import com.sun.tools.javac.comp.Env;
import com.sun.tools.javac.comp.Resolve;
import com.sun.tools.javac.comp.TypeEnvs;
import com.sun.tools.javac.jvm.ClassReader;
import com.sun.tools.javac.jvm.ClassWriter;
import com.sun.tools.javac.jvm.Target;
import com.sun.tools.javac.main.Option;
import com.sun.tools.javac.tree.EndPosTable;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.tree.TreeInfo;
import com.sun.tools.javac.tree.TreeMaker;
import com.sun.tools.javac.tree.TreeScanner;
import com.sun.tools.javac.tree.TreeTranslator;
import com.sun.tools.javac.util.Assert;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.Convert;
import com.sun.tools.javac.util.JCDiagnostic;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.ListBuffer;
import com.sun.tools.javac.util.Log;
import com.sun.tools.javac.util.Name;
import com.sun.tools.javac.util.Names;
import com.sun.tools.javac.util.Options;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public class Lower
extends TreeTranslator {
    protected static final Context.Key<Lower> lowerKey = new Context.Key();
    private Names names;
    private Log log;
    private Symtab syms;
    private Resolve rs;
    private Check chk;
    private Attr attr;
    private TreeMaker make;
    private JCDiagnostic.DiagnosticPosition make_pos;
    private ClassWriter writer;
    private ClassReader reader;
    private ConstFold cfolder;
    private Target target;
    private Source source;
    private final TypeEnvs typeEnvs;
    private boolean allowEnums;
    private final Name dollarAssertionsDisabled;
    private final Name classDollar;
    private Types types;
    private boolean debugLower;
    private Option.PkgInfo pkginfoOpt;
    Symbol.ClassSymbol currentClass;
    ListBuffer<JCTree> translated;
    Env<AttrContext> attrEnv;
    EndPosTable endPosTable;
    Map<Symbol.ClassSymbol, JCTree.JCClassDecl> classdefs;
    public Map<Symbol.ClassSymbol, List<JCTree>> prunedTree = new WeakHashMap<Symbol.ClassSymbol, List<JCTree>>();
    Map<Symbol, Symbol> actualSymbols;
    JCTree.JCMethodDecl currentMethodDef;
    Symbol.MethodSymbol currentMethodSym;
    JCTree.JCClassDecl outermostClassDef;
    JCTree outermostMemberDef;
    Map<Symbol, Symbol> lambdaTranslationMap = null;
    ClassMap classMap = new ClassMap();
    Map<Symbol.ClassSymbol, List<Symbol.VarSymbol>> freevarCache;
    Map<Symbol.TypeSymbol, EnumMapping> enumSwitchMap = new LinkedHashMap<Symbol.TypeSymbol, EnumMapping>();
    JCTree.Visitor conflictsChecker = new TreeScanner(){
        Symbol.TypeSymbol currentClass;

        @Override
        public void visitMethodDef(JCTree.JCMethodDecl jCMethodDecl) {
            Lower.this.chk.checkConflicts(jCMethodDecl.pos(), jCMethodDecl.sym, this.currentClass);
            super.visitMethodDef(jCMethodDecl);
        }

        @Override
        public void visitVarDef(JCTree.JCVariableDecl jCVariableDecl) {
            if (jCVariableDecl.sym.owner.kind == 2) {
                Lower.this.chk.checkConflicts(jCVariableDecl.pos(), jCVariableDecl.sym, this.currentClass);
            }
            super.visitVarDef(jCVariableDecl);
        }

        @Override
        public void visitClassDef(JCTree.JCClassDecl jCClassDecl) {
            Symbol.TypeSymbol typeSymbol = this.currentClass;
            this.currentClass = jCClassDecl.sym;
            try {
                super.visitClassDef(jCClassDecl);
            } finally {
                this.currentClass = typeSymbol;
            }
        }
    };
    private static final int DEREFcode = 0;
    private static final int ASSIGNcode = 2;
    private static final int PREINCcode = 4;
    private static final int PREDECcode = 6;
    private static final int POSTINCcode = 8;
    private static final int POSTDECcode = 10;
    private static final int FIRSTASGOPcode = 12;
    private static final int NCODES = Lower.accessCode(275) + 2;
    private Map<Symbol, Integer> accessNums;
    private Map<Symbol, Symbol.MethodSymbol[]> accessSyms;
    private Map<Symbol, Symbol.MethodSymbol> accessConstrs;
    private List<Symbol.ClassSymbol> accessConstrTags;
    private ListBuffer<Symbol> accessed;
    Scope proxies;
    Scope twrVars;
    List<Symbol.VarSymbol> outerThisStack;
    private Symbol.ClassSymbol assertionsDisabledClassCache;
    private JCTree.JCExpression enclOp;
    private Symbol.MethodSymbol systemArraycopyMethod;

    public static Lower instance(Context context) {
        Lower lower = context.get(lowerKey);
        if (lower == null) {
            lower = new Lower(context);
        }
        return lower;
    }

    protected Lower(Context context) {
        context.put(lowerKey, this);
        this.names = Names.instance(context);
        this.log = Log.instance(context);
        this.syms = Symtab.instance(context);
        this.rs = Resolve.instance(context);
        this.chk = Check.instance(context);
        this.attr = Attr.instance(context);
        this.make = TreeMaker.instance(context);
        this.writer = ClassWriter.instance(context);
        this.reader = ClassReader.instance(context);
        this.cfolder = ConstFold.instance(context);
        this.target = Target.instance(context);
        this.source = Source.instance(context);
        this.typeEnvs = TypeEnvs.instance(context);
        this.allowEnums = this.source.allowEnums();
        this.dollarAssertionsDisabled = this.names.fromString(this.target.syntheticNameChar() + "assertionsDisabled");
        this.classDollar = this.names.fromString("class" + this.target.syntheticNameChar());
        this.types = Types.instance(context);
        Options options = Options.instance(context);
        this.debugLower = options.isSet("debuglower");
        this.pkginfoOpt = Option.PkgInfo.get(options);
    }

    JCTree.JCClassDecl classDef(Symbol.ClassSymbol classSymbol) {
        JCTree.JCClassDecl jCClassDecl = this.classdefs.get(classSymbol);
        if (jCClassDecl == null && this.outermostMemberDef != null) {
            this.classMap.scan(this.outermostMemberDef);
            jCClassDecl = this.classdefs.get(classSymbol);
        }
        if (jCClassDecl == null) {
            this.classMap.scan(this.outermostClassDef);
            jCClassDecl = this.classdefs.get(classSymbol);
        }
        return jCClassDecl;
    }

    Symbol.ClassSymbol ownerToCopyFreeVarsFrom(Symbol.ClassSymbol classSymbol) {
        if (!classSymbol.isLocal()) {
            return null;
        }
        Symbol symbol = classSymbol.owner;
        while ((symbol.owner.kind & 2) != 0 && symbol.isLocal()) {
            symbol = symbol.owner;
        }
        if ((symbol.owner.kind & 0x14) != 0 && classSymbol.isSubClass(symbol, this.types)) {
            return (Symbol.ClassSymbol)symbol;
        }
        return null;
    }

    List<Symbol.VarSymbol> freevars(Symbol.ClassSymbol classSymbol) {
        List<Symbol.VarSymbol> list = this.freevarCache.get(classSymbol);
        if (list != null) {
            return list;
        }
        if ((classSymbol.owner.kind & 0x14) != 0) {
            FreeVarCollector freeVarCollector = new FreeVarCollector(classSymbol);
            freeVarCollector.scan(this.classDef(classSymbol));
            list = freeVarCollector.fvs;
            this.freevarCache.put(classSymbol, list);
            return list;
        }
        Symbol.ClassSymbol classSymbol2 = this.ownerToCopyFreeVarsFrom(classSymbol);
        if (classSymbol2 != null) {
            list = this.freevarCache.get(classSymbol2);
            this.freevarCache.put(classSymbol, list);
            return list;
        }
        return List.nil();
    }

    EnumMapping mapForEnum(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol.TypeSymbol typeSymbol) {
        EnumMapping enumMapping = this.enumSwitchMap.get(typeSymbol);
        if (enumMapping == null) {
            enumMapping = new EnumMapping(diagnosticPosition, typeSymbol);
            this.enumSwitchMap.put(typeSymbol, enumMapping);
        }
        return enumMapping;
    }

    TreeMaker make_at(JCDiagnostic.DiagnosticPosition diagnosticPosition) {
        this.make_pos = diagnosticPosition;
        return this.make.at(diagnosticPosition);
    }

    JCTree.JCExpression makeLit(Type type, Object object) {
        return this.make.Literal(type.getTag(), object).setType(type.constType(object));
    }

    JCTree.JCExpression makeNull() {
        return this.makeLit(this.syms.botType, null);
    }

    JCTree.JCNewClass makeNewClass(Type type, List<JCTree.JCExpression> list) {
        JCTree.JCNewClass jCNewClass = this.make.NewClass(null, null, this.make.QualIdent(type.tsym), list, null);
        jCNewClass.constructor = this.rs.resolveConstructor(this.make_pos, this.attrEnv, type, TreeInfo.types(list), List.nil());
        jCNewClass.type = type;
        return jCNewClass;
    }

    JCTree.JCUnary makeUnary(JCTree.Tag tag, JCTree.JCExpression jCExpression) {
        JCTree.JCUnary jCUnary = this.make.Unary(tag, jCExpression);
        jCUnary.operator = this.rs.resolveUnaryOperator(this.make_pos, tag, this.attrEnv, jCExpression.type);
        jCUnary.type = jCUnary.operator.type.getReturnType();
        return jCUnary;
    }

    JCTree.JCBinary makeBinary(JCTree.Tag tag, JCTree.JCExpression jCExpression, JCTree.JCExpression jCExpression2) {
        JCTree.JCBinary jCBinary = this.make.Binary(tag, jCExpression, jCExpression2);
        jCBinary.operator = this.rs.resolveBinaryOperator(this.make_pos, tag, this.attrEnv, jCExpression.type, jCExpression2.type);
        jCBinary.type = jCBinary.operator.type.getReturnType();
        return jCBinary;
    }

    JCTree.JCAssignOp makeAssignop(JCTree.Tag tag, JCTree jCTree, JCTree jCTree2) {
        JCTree.JCAssignOp jCAssignOp = this.make.Assignop(tag, jCTree, jCTree2);
        jCAssignOp.operator = this.rs.resolveBinaryOperator(this.make_pos, jCAssignOp.getTag().noAssignOp(), this.attrEnv, jCTree.type, jCTree2.type);
        jCAssignOp.type = jCTree.type;
        return jCAssignOp;
    }

    JCTree.JCExpression makeString(JCTree.JCExpression jCExpression) {
        if (!jCExpression.type.isPrimitiveOrVoid()) {
            return jCExpression;
        }
        Symbol.MethodSymbol methodSymbol = this.lookupMethod(jCExpression.pos(), this.names.valueOf, this.syms.stringType, List.of(jCExpression.type));
        return this.make.App(this.make.QualIdent(methodSymbol), List.of(jCExpression));
    }

    JCTree.JCClassDecl makeEmptyClass(long l, Symbol.ClassSymbol classSymbol) {
        return this.makeEmptyClass(l, classSymbol, null, true);
    }

    JCTree.JCClassDecl makeEmptyClass(long l, Symbol.ClassSymbol classSymbol, Name name, boolean bl) {
        Symbol.ClassSymbol classSymbol2 = this.reader.defineClass(this.names.empty, classSymbol);
        classSymbol2.flatname = name != null ? name : this.chk.localClassName(classSymbol2);
        classSymbol2.sourcefile = classSymbol.sourcefile;
        classSymbol2.completer = null;
        classSymbol2.members_field = new Scope(classSymbol2);
        classSymbol2.flags_field = l;
        Type.ClassType classType = (Type.ClassType)classSymbol2.type;
        classType.supertype_field = this.syms.objectType;
        classType.interfaces_field = List.nil();
        JCTree.JCClassDecl jCClassDecl = this.classDef(classSymbol);
        this.enterSynthetic(jCClassDecl.pos(), classSymbol2, classSymbol.members());
        this.chk.compiled.put(classSymbol2.flatname, classSymbol2);
        JCTree.JCClassDecl jCClassDecl2 = this.make.ClassDef(this.make.Modifiers(l), this.names.empty, List.nil(), null, List.nil(), List.nil());
        jCClassDecl2.sym = classSymbol2;
        jCClassDecl2.type = classSymbol2.type;
        if (bl) {
            jCClassDecl.defs = jCClassDecl.defs.prepend(jCClassDecl2);
        }
        return jCClassDecl2;
    }

    private void enterSynthetic(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol symbol, Scope scope) {
        scope.enter(symbol);
    }

    private Name makeSyntheticName(Name name, Scope scope) {
        while (this.lookupSynthetic(name = name.append(this.target.syntheticNameChar(), this.names.empty), scope) != null) {
        }
        return name;
    }

    void checkConflicts(List<JCTree> list) {
        for (JCTree jCTree : list) {
            jCTree.accept(this.conflictsChecker);
        }
    }

    private Symbol lookupSynthetic(Name name, Scope scope) {
        Symbol symbol = scope.lookup((Name)name).sym;
        return symbol == null || (symbol.flags() & 0x1000L) == 0L ? null : symbol;
    }

    private Symbol.MethodSymbol lookupMethod(JCDiagnostic.DiagnosticPosition diagnosticPosition, Name name, Type type, List<Type> list) {
        return this.rs.resolveInternalMethod(diagnosticPosition, this.attrEnv, type, name, list, List.nil());
    }

    private Symbol.MethodSymbol lookupConstructor(JCDiagnostic.DiagnosticPosition diagnosticPosition, Type type, List<Type> list) {
        return this.rs.resolveInternalConstructor(diagnosticPosition, this.attrEnv, type, list, null);
    }

    private Symbol.VarSymbol lookupField(JCDiagnostic.DiagnosticPosition diagnosticPosition, Type type, Name name) {
        return this.rs.resolveInternalField(diagnosticPosition, this.attrEnv, type, name);
    }

    private void checkAccessConstructorTags() {
        List<Symbol.ClassSymbol> list = this.accessConstrTags;
        while (list.nonEmpty()) {
            Symbol.ClassSymbol classSymbol = (Symbol.ClassSymbol)list.head;
            if (!this.isTranslatedClassAvailable(classSymbol)) {
                JCTree.JCClassDecl jCClassDecl = this.makeEmptyClass(4104L, classSymbol.outermostClass(), classSymbol.flatname, false);
                this.swapAccessConstructorTag(classSymbol, jCClassDecl.sym);
                this.translated.append(jCClassDecl);
            }
            list = list.tail;
        }
    }

    private boolean isTranslatedClassAvailable(Symbol.ClassSymbol classSymbol) {
        for (JCTree jCTree : this.translated) {
            if (!jCTree.hasTag(JCTree.Tag.CLASSDEF) || ((JCTree.JCClassDecl)jCTree).sym != classSymbol) continue;
            return true;
        }
        return false;
    }

    void swapAccessConstructorTag(Symbol.ClassSymbol classSymbol, Symbol.ClassSymbol classSymbol2) {
        for (Symbol.MethodSymbol methodSymbol : this.accessConstrs.values()) {
            Assert.check(methodSymbol.type.hasTag(TypeTag.METHOD));
            Type.MethodType methodType = (Type.MethodType)methodSymbol.type;
            if (((Type)methodType.argtypes.head).tsym != classSymbol) continue;
            methodSymbol.type = this.types.createMethodTypeWithParameters(methodType, ((List)methodType.getParameterTypes()).tail.prepend(classSymbol2.erasure(this.types)));
        }
    }

    private static int accessCode(int n) {
        if (96 <= n && n <= 131) {
            return (n - 96) * 2 + 12;
        }
        if (n == 256) {
            return 84;
        }
        if (270 <= n && n <= 275) {
            return (n - 270 + 131 + 2 - 96) * 2 + 12;
        }
        return -1;
    }

    private static int accessCode(JCTree jCTree, JCTree jCTree2) {
        if (jCTree2 == null) {
            return 0;
        }
        if (jCTree2.hasTag(JCTree.Tag.ASSIGN) && jCTree == TreeInfo.skipParens(((JCTree.JCAssign)jCTree2).lhs)) {
            return 2;
        }
        if (jCTree2.getTag().isIncOrDecUnaryOp() && jCTree == TreeInfo.skipParens(((JCTree.JCUnary)jCTree2).arg)) {
            return Lower.mapTagToUnaryOpCode(jCTree2.getTag());
        }
        if (jCTree2.getTag().isAssignop() && jCTree == TreeInfo.skipParens(((JCTree.JCAssignOp)jCTree2).lhs)) {
            return Lower.accessCode(((Symbol.OperatorSymbol)((JCTree.JCAssignOp)jCTree2).operator).opcode);
        }
        return 0;
    }

    private Symbol.OperatorSymbol binaryAccessOperator(int n) {
        Scope.Entry entry = this.syms.predefClass.members().elems;
        while (entry != null) {
            if (entry.sym instanceof Symbol.OperatorSymbol) {
                Symbol.OperatorSymbol operatorSymbol = (Symbol.OperatorSymbol)entry.sym;
                if (Lower.accessCode(operatorSymbol.opcode) == n) {
                    return operatorSymbol;
                }
            }
            entry = entry.sibling;
        }
        return null;
    }

    private static JCTree.Tag treeTag(Symbol.OperatorSymbol operatorSymbol) {
        switch (operatorSymbol.opcode) {
            case 128: 
            case 129: {
                return JCTree.Tag.BITOR_ASG;
            }
            case 130: 
            case 131: {
                return JCTree.Tag.BITXOR_ASG;
            }
            case 126: 
            case 127: {
                return JCTree.Tag.BITAND_ASG;
            }
            case 120: 
            case 121: 
            case 270: 
            case 271: {
                return JCTree.Tag.SL_ASG;
            }
            case 122: 
            case 123: 
            case 272: 
            case 273: {
                return JCTree.Tag.SR_ASG;
            }
            case 124: 
            case 125: 
            case 274: 
            case 275: {
                return JCTree.Tag.USR_ASG;
            }
            case 96: 
            case 97: 
            case 98: 
            case 99: 
            case 256: {
                return JCTree.Tag.PLUS_ASG;
            }
            case 100: 
            case 101: 
            case 102: 
            case 103: {
                return JCTree.Tag.MINUS_ASG;
            }
            case 104: 
            case 105: 
            case 106: 
            case 107: {
                return JCTree.Tag.MUL_ASG;
            }
            case 108: 
            case 109: 
            case 110: 
            case 111: {
                return JCTree.Tag.DIV_ASG;
            }
            case 112: 
            case 113: 
            case 114: 
            case 115: {
                return JCTree.Tag.MOD_ASG;
            }
        }
        throw new AssertionError();
    }

    Name accessName(int n, int n2) {
        return this.names.fromString("access" + this.target.syntheticNameChar() + n + n2 / 10 + n2 % 10);
    }

    Symbol.MethodSymbol accessSymbol(Symbol symbol, JCTree jCTree, JCTree jCTree2, boolean bl, boolean bl2) {
        Symbol.MethodSymbol methodSymbol;
        List<Type> list;
        Type type;
        List<Type> list2;
        Symbol.MethodSymbol[] methodSymbolArray;
        int n;
        Integer n2;
        Symbol.ClassSymbol classSymbol = bl2 && bl ? (Symbol.ClassSymbol)((JCTree.JCFieldAccess)jCTree).selected.type.tsym : this.accessClass(symbol, bl, jCTree);
        Symbol symbol2 = symbol;
        if (symbol.owner != classSymbol) {
            symbol2 = symbol.clone(classSymbol);
            this.actualSymbols.put(symbol2, symbol);
        }
        if ((n2 = this.accessNums.get(symbol2)) == null) {
            n2 = this.accessed.length();
            this.accessNums.put(symbol2, n2);
            this.accessSyms.put(symbol2, new Symbol.MethodSymbol[NCODES]);
            this.accessed.append(symbol2);
        }
        switch (symbol2.kind) {
            case 4: {
                n = Lower.accessCode(jCTree, jCTree2);
                if (n >= 12) {
                    methodSymbolArray = this.binaryAccessOperator(n);
                    list2 = methodSymbolArray.opcode == 256 ? List.of(this.syms.objectType) : methodSymbolArray.type.getParameterTypes().tail;
                } else {
                    list2 = n == 2 ? List.of(symbol2.erasure(this.types)) : List.nil();
                }
                type = symbol2.erasure(this.types);
                list = List.nil();
                break;
            }
            case 16: {
                n = 0;
                list2 = symbol2.erasure(this.types).getParameterTypes();
                type = symbol2.erasure(this.types).getReturnType();
                list = symbol2.type.getThrownTypes();
                break;
            }
            default: {
                throw new AssertionError();
            }
        }
        if (bl && bl2) {
            ++n;
        }
        if ((symbol2.flags() & 8L) == 0L) {
            list2 = list2.prepend(symbol2.owner.erasure(this.types));
        }
        if ((methodSymbol = (methodSymbolArray = this.accessSyms.get(symbol2))[n]) == null) {
            methodSymbol = new Symbol.MethodSymbol(4104L, this.accessName(n2, n), new Type.MethodType(list2, type, list, this.syms.methodClass), classSymbol);
            this.enterSynthetic(jCTree.pos(), methodSymbol, classSymbol.members());
            methodSymbolArray[n] = methodSymbol;
        }
        return methodSymbol;
    }

    JCTree.JCExpression accessBase(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol symbol) {
        return (symbol.flags() & 8L) != 0L ? this.access(this.make.at(diagnosticPosition.getStartPosition()).QualIdent(symbol.owner)) : this.makeOwnerThis(diagnosticPosition, symbol, true);
    }

    boolean needsPrivateAccess(Symbol symbol) {
        if ((symbol.flags() & 2L) == 0L || symbol.owner == this.currentClass) {
            return false;
        }
        if (symbol.name == this.names.init && symbol.owner.isLocal()) {
            symbol.flags_field &= 0xFFFFFFFFFFFFFFFDL;
            return false;
        }
        return true;
    }

    boolean needsProtectedAccess(Symbol symbol, JCTree jCTree) {
        if ((symbol.flags() & 4L) == 0L || symbol.owner.owner == this.currentClass.owner || symbol.packge() == this.currentClass.packge()) {
            return false;
        }
        if (!this.currentClass.isSubClass(symbol.owner, this.types)) {
            return true;
        }
        if ((symbol.flags() & 8L) != 0L || !jCTree.hasTag(JCTree.Tag.SELECT) || TreeInfo.name(((JCTree.JCFieldAccess)jCTree).selected) == this.names._super) {
            return false;
        }
        return !((JCTree.JCFieldAccess)jCTree).selected.type.tsym.isSubClass(this.currentClass, this.types);
    }

    Symbol.ClassSymbol accessClass(Symbol symbol, boolean bl, JCTree jCTree) {
        if (bl) {
            Symbol.TypeSymbol typeSymbol = null;
            Symbol.ClassSymbol classSymbol = this.currentClass;
            if (jCTree.hasTag(JCTree.Tag.SELECT) && (symbol.flags() & 8L) == 0L) {
                typeSymbol = ((JCTree.JCFieldAccess)jCTree).selected.type.tsym;
                while (!typeSymbol.isSubClass(classSymbol, this.types)) {
                    classSymbol = classSymbol.owner.enclClass();
                }
                return classSymbol;
            }
            while (!classSymbol.isSubClass(symbol.owner, this.types)) {
                classSymbol = classSymbol.owner.enclClass();
            }
            return classSymbol;
        }
        return symbol.owner.enclClass();
    }

    private void addPrunedInfo(JCTree jCTree) {
        List<JCTree> list = this.prunedTree.get(this.currentClass);
        list = list == null ? List.of(jCTree) : list.prepend(jCTree);
        this.prunedTree.put(this.currentClass, list);
    }

    JCTree.JCExpression access(Symbol symbol, JCTree.JCExpression jCExpression, JCTree.JCExpression jCExpression2, boolean bl) {
        Object object;
        while (symbol.kind == 4 && symbol.owner.kind == 16 && symbol.owner.enclClass() != this.currentClass) {
            object = ((Symbol.VarSymbol)symbol).getConstValue();
            if (object != null) {
                this.make.at(jCExpression.pos);
                return this.makeLit(symbol.type, object);
            }
            symbol = this.proxies.lookup((Name)this.proxyName((Name)symbol.name)).sym;
            Assert.check(symbol != null && (symbol.flags_field & 0x10L) != 0L);
            jCExpression = this.make.at(jCExpression.pos).Ident(symbol);
        }
        object = jCExpression.hasTag(JCTree.Tag.SELECT) ? ((JCTree.JCFieldAccess)jCExpression).selected : null;
        switch (symbol.kind) {
            case 2: {
                if (symbol.owner.kind == 1) break;
                Name name = Convert.shortName(symbol.flatName());
                while (object != null && TreeInfo.symbol((JCTree)object) != null && TreeInfo.symbol((JCTree)object).kind != 1) {
                    object = ((JCTree)object).hasTag(JCTree.Tag.SELECT) ? ((JCTree.JCFieldAccess)object).selected : null;
                }
                if (jCExpression.hasTag(JCTree.Tag.IDENT)) {
                    ((JCTree.JCIdent)jCExpression).name = name;
                    break;
                }
                if (object == null) {
                    jCExpression = this.make.at(jCExpression.pos).Ident(symbol);
                    ((JCTree.JCIdent)jCExpression).name = name;
                    break;
                }
                ((JCTree.JCFieldAccess)jCExpression).selected = object;
                ((JCTree.JCFieldAccess)jCExpression).name = name;
                break;
            }
            case 4: 
            case 16: {
                Symbol symbol2;
                if (symbol.owner.kind == 2) {
                    List<JCTree.JCExpression> list;
                    boolean bl2;
                    boolean bl3 = bl && !this.needsPrivateAccess(symbol) || this.needsProtectedAccess(symbol, jCExpression);
                    boolean bl4 = bl3 || this.needsPrivateAccess(symbol);
                    boolean bl5 = bl2 = object == null && symbol.owner != this.syms.predefClass && !symbol.isMemberOf(this.currentClass, this.types);
                    if (!bl4 && !bl2) break;
                    this.make.at(jCExpression.pos);
                    if (symbol.kind == 4 && (list = ((Symbol.VarSymbol)symbol).getConstValue()) != null) {
                        this.addPrunedInfo(jCExpression);
                        return this.makeLit(symbol.type, list);
                    }
                    if (bl4) {
                        list = List.nil();
                        if ((symbol.flags() & 8L) == 0L) {
                            if (object == null) {
                                object = this.makeOwnerThis(jCExpression.pos(), symbol, true);
                            }
                            list = list.prepend((JCTree.JCExpression)object);
                            object = null;
                        }
                        Symbol.MethodSymbol methodSymbol = this.accessSymbol(symbol, jCExpression, jCExpression2, bl3, bl);
                        JCTree.JCExpression jCExpression3 = this.make.Select((JCTree.JCExpression)(object != null ? object : this.make.QualIdent(methodSymbol.owner)), methodSymbol);
                        return this.make.App(jCExpression3, list);
                    }
                    if (!bl2) break;
                    return this.make.at(jCExpression.pos).Select(this.accessBase(jCExpression.pos(), symbol), symbol).setType(jCExpression.type);
                }
                if (symbol.owner.kind != 16 || this.lambdaTranslationMap == null || (symbol2 = this.lambdaTranslationMap.get(symbol)) == null) break;
                jCExpression = this.make.at(jCExpression.pos).Ident(symbol2);
            }
        }
        return jCExpression;
    }

    JCTree.JCExpression access(JCTree.JCExpression jCExpression) {
        Symbol symbol = TreeInfo.symbol(jCExpression);
        return symbol == null ? jCExpression : this.access(symbol, jCExpression, null, false);
    }

    Symbol accessConstructor(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol symbol) {
        if (this.needsPrivateAccess(symbol)) {
            Symbol.ClassSymbol classSymbol = symbol.owner.enclClass();
            Symbol.MethodSymbol methodSymbol = this.accessConstrs.get(symbol);
            if (methodSymbol == null) {
                List<Type> list = symbol.type.getParameterTypes();
                if ((classSymbol.flags_field & 0x4000L) != 0L) {
                    list = list.prepend(this.syms.intType).prepend(this.syms.stringType);
                }
                methodSymbol = new Symbol.MethodSymbol(4096L, this.names.init, new Type.MethodType(list.append(this.accessConstructorTag().erasure(this.types)), symbol.type.getReturnType(), symbol.type.getThrownTypes(), this.syms.methodClass), classSymbol);
                this.enterSynthetic(diagnosticPosition, methodSymbol, classSymbol.members());
                this.accessConstrs.put(symbol, methodSymbol);
                this.accessed.append(symbol);
            }
            return methodSymbol;
        }
        return symbol;
    }

    Symbol.ClassSymbol accessConstructorTag() {
        Symbol.ClassSymbol classSymbol = this.currentClass.outermostClass();
        Name name = this.names.fromString("" + classSymbol.getQualifiedName() + this.target.syntheticNameChar() + "1");
        Symbol.ClassSymbol classSymbol2 = this.chk.compiled.get(name);
        if (classSymbol2 == null) {
            classSymbol2 = this.makeEmptyClass((long)4104L, (Symbol.ClassSymbol)classSymbol).sym;
        }
        this.accessConstrTags = this.accessConstrTags.prepend(classSymbol2);
        return classSymbol2;
    }

    void makeAccessible(Symbol symbol) {
        JCTree.JCClassDecl jCClassDecl = this.classDef(symbol.owner.enclClass());
        if (jCClassDecl == null) {
            Assert.error("class def not found: " + symbol + " in " + symbol.owner);
        }
        if (symbol.name == this.names.init) {
            jCClassDecl.defs = jCClassDecl.defs.prepend(this.accessConstructorDef(jCClassDecl.pos, symbol, this.accessConstrs.get(symbol)));
        } else {
            Symbol.MethodSymbol[] methodSymbolArray = this.accessSyms.get(symbol);
            for (int i = 0; i < NCODES; ++i) {
                if (methodSymbolArray[i] == null) continue;
                jCClassDecl.defs = jCClassDecl.defs.prepend(this.accessDef(jCClassDecl.pos, symbol, methodSymbolArray[i], i));
            }
        }
    }

    private static JCTree.Tag mapUnaryOpCodeToTag(int n) {
        switch (n) {
            case 4: {
                return JCTree.Tag.PREINC;
            }
            case 6: {
                return JCTree.Tag.PREDEC;
            }
            case 8: {
                return JCTree.Tag.POSTINC;
            }
            case 10: {
                return JCTree.Tag.POSTDEC;
            }
        }
        return JCTree.Tag.NO_TAG;
    }

    private static int mapTagToUnaryOpCode(JCTree.Tag tag) {
        switch (tag) {
            case PREINC: {
                return 4;
            }
            case PREDEC: {
                return 6;
            }
            case POSTINC: {
                return 8;
            }
            case POSTDEC: {
                return 10;
            }
        }
        return -1;
    }

    JCTree accessDef(int n, Symbol symbol, Symbol.MethodSymbol methodSymbol, int n2) {
        JCTree jCTree;
        List<JCTree.JCExpression> list;
        JCTree.JCExpression jCExpression;
        this.currentClass = symbol.owner.enclClass();
        this.make.at(n);
        JCTree.JCMethodDecl jCMethodDecl = this.make.MethodDef(methodSymbol, null);
        Symbol symbol2 = this.actualSymbols.get(symbol);
        if (symbol2 == null) {
            symbol2 = symbol;
        }
        if ((symbol2.flags() & 8L) != 0L) {
            jCExpression = this.make.Ident(symbol2);
            list = this.make.Idents(jCMethodDecl.params);
        } else {
            jCTree = this.make.Ident((JCTree.JCVariableDecl)jCMethodDecl.params.head);
            if (n2 % 2 != 0) {
                jCTree.setType(this.types.erasure(this.types.supertype(symbol.owner.enclClass().type)));
            }
            jCExpression = this.make.Select((JCTree.JCExpression)jCTree, symbol2);
            list = this.make.Idents(jCMethodDecl.params.tail);
        }
        if (symbol2.kind == 4) {
            JCTree.JCExpression jCExpression2;
            int n3 = n2 - (n2 & 1);
            switch (n3) {
                case 0: {
                    jCExpression2 = jCExpression;
                    break;
                }
                case 2: {
                    jCExpression2 = this.make.Assign(jCExpression, (JCTree.JCExpression)list.head);
                    break;
                }
                case 4: 
                case 6: 
                case 8: 
                case 10: {
                    jCExpression2 = this.makeUnary(Lower.mapUnaryOpCodeToTag(n3), jCExpression);
                    break;
                }
                default: {
                    jCExpression2 = this.make.Assignop(Lower.treeTag(this.binaryAccessOperator(n3)), jCExpression, (JCTree)list.head);
                    ((JCTree.JCAssignOp)jCExpression2).operator = this.binaryAccessOperator(n3);
                }
            }
            jCTree = this.make.Return(jCExpression2.setType(symbol2.type));
        } else {
            jCTree = this.make.Call(this.make.App(jCExpression, list));
        }
        jCMethodDecl.body = this.make.Block(0L, List.of(jCTree));
        List<JCTree> list2 = jCMethodDecl.params;
        while (list2.nonEmpty()) {
            ((JCTree.JCVariableDecl)list2.head).vartype = this.access(((JCTree.JCVariableDecl)list2.head).vartype);
            list2 = list2.tail;
        }
        jCMethodDecl.restype = this.access(jCMethodDecl.restype);
        list2 = jCMethodDecl.thrown;
        while (list2.nonEmpty()) {
            list2.head = this.access((JCTree.JCExpression)list2.head);
            list2 = list2.tail;
        }
        return jCMethodDecl;
    }

    JCTree accessConstructorDef(int n, Symbol symbol, Symbol.MethodSymbol methodSymbol) {
        this.make.at(n);
        JCTree.JCMethodDecl jCMethodDecl = this.make.MethodDef(methodSymbol, methodSymbol.externalType(this.types), null);
        JCTree.JCIdent jCIdent = this.make.Ident(this.names._this);
        jCIdent.sym = symbol;
        jCIdent.type = symbol.type;
        jCMethodDecl.body = this.make.Block(0L, List.of(this.make.Call(this.make.App(jCIdent, this.make.Idents(jCMethodDecl.params.reverse().tail.reverse())))));
        return jCMethodDecl;
    }

    Name proxyName(Name name) {
        return this.names.fromString("val" + this.target.syntheticNameChar() + name);
    }

    List<JCTree.JCVariableDecl> freevarDefs(int n, List<Symbol.VarSymbol> list, Symbol symbol) {
        return this.freevarDefs(n, list, symbol, 0L);
    }

    List<JCTree.JCVariableDecl> freevarDefs(int n, List<Symbol.VarSymbol> list, Symbol symbol, long l) {
        long l2 = 0x1010L | l;
        if (symbol.kind == 2 && this.target.usePrivateSyntheticFields()) {
            l2 |= 2L;
        }
        List<JCTree.JCVariableDecl> list2 = List.nil();
        List<Symbol.VarSymbol> list3 = list;
        while (list3.nonEmpty()) {
            Symbol.VarSymbol varSymbol = (Symbol.VarSymbol)list3.head;
            Symbol.VarSymbol varSymbol2 = new Symbol.VarSymbol(l2, this.proxyName(varSymbol.name), varSymbol.erasure(this.types), symbol);
            this.proxies.enter(varSymbol2);
            JCTree.JCVariableDecl jCVariableDecl = this.make.at(n).VarDef(varSymbol2, null);
            jCVariableDecl.vartype = this.access(jCVariableDecl.vartype);
            list2 = list2.prepend(jCVariableDecl);
            list3 = list3.tail;
        }
        return list2;
    }

    Name outerThisName(Type type, Symbol symbol) {
        Type type2 = type.getEnclosingType();
        int n = 0;
        while (type2.hasTag(TypeTag.CLASS)) {
            type2 = type2.getEnclosingType();
            ++n;
        }
        Name name = this.names.fromString("this" + this.target.syntheticNameChar() + n);
        while (symbol.kind == 2 && ((Symbol.ClassSymbol)symbol).members().lookup((Name)name).scope != null) {
            name = this.names.fromString(name.toString() + this.target.syntheticNameChar());
        }
        return name;
    }

    private Symbol.VarSymbol makeOuterThisVarSymbol(Symbol symbol, long l) {
        if (symbol.kind == 2 && this.target.usePrivateSyntheticFields()) {
            l |= 2L;
        }
        Type type = this.types.erasure(symbol.enclClass().type.getEnclosingType());
        Symbol.VarSymbol varSymbol = new Symbol.VarSymbol(l, this.outerThisName(type, symbol), type, symbol);
        this.outerThisStack = this.outerThisStack.prepend(varSymbol);
        return varSymbol;
    }

    private JCTree.JCVariableDecl makeOuterThisVarDecl(int n, Symbol.VarSymbol varSymbol) {
        JCTree.JCVariableDecl jCVariableDecl = this.make.at(n).VarDef(varSymbol, null);
        jCVariableDecl.vartype = this.access(jCVariableDecl.vartype);
        return jCVariableDecl;
    }

    JCTree.JCVariableDecl outerThisDef(int n, Symbol.MethodSymbol methodSymbol) {
        Symbol.ClassSymbol classSymbol = methodSymbol.enclClass();
        boolean bl = methodSymbol.isConstructor() && methodSymbol.isAnonymous() || methodSymbol.isConstructor() && classSymbol.isInner() && !classSymbol.isPrivate() && !classSymbol.isStatic();
        long l = (long)(0x10 | (bl ? 32768 : 4096)) | 0x200000000L;
        Symbol.VarSymbol varSymbol = this.makeOuterThisVarSymbol(methodSymbol, l);
        methodSymbol.extraParams = methodSymbol.extraParams.prepend(varSymbol);
        return this.makeOuterThisVarDecl(n, varSymbol);
    }

    JCTree.JCVariableDecl outerThisDef(int n, Symbol.ClassSymbol classSymbol) {
        Symbol.VarSymbol varSymbol = this.makeOuterThisVarSymbol(classSymbol, 4112L);
        return this.makeOuterThisVarDecl(n, varSymbol);
    }

    List<JCTree.JCExpression> loadFreevars(JCDiagnostic.DiagnosticPosition diagnosticPosition, List<Symbol.VarSymbol> list) {
        List<JCTree.JCExpression> list2 = List.nil();
        List<Symbol.VarSymbol> list3 = list;
        while (list3.nonEmpty()) {
            list2 = list2.prepend(this.loadFreevar(diagnosticPosition, (Symbol.VarSymbol)list3.head));
            list3 = list3.tail;
        }
        return list2;
    }

    JCTree.JCExpression loadFreevar(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol.VarSymbol varSymbol) {
        return this.access(varSymbol, this.make.at(diagnosticPosition).Ident(varSymbol), null, false);
    }

    JCTree.JCExpression makeThis(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol.TypeSymbol typeSymbol) {
        if (this.currentClass == typeSymbol) {
            return this.make.at(diagnosticPosition).This(typeSymbol.erasure(this.types));
        }
        return this.makeOuterThis(diagnosticPosition, typeSymbol);
    }

    JCTree makeTwrTry(JCTree.JCTry jCTry) {
        this.make_at(jCTry.pos());
        this.twrVars = this.twrVars.dup();
        JCTree.JCBlock jCBlock = this.makeTwrBlock(jCTry.resources, jCTry.body, jCTry.finallyCanCompleteNormally, 0);
        this.result = jCTry.catchers.isEmpty() && jCTry.finalizer == null ? this.translate(jCBlock) : this.translate(this.make.Try(jCBlock, jCTry.catchers, jCTry.finalizer));
        this.twrVars = this.twrVars.leave();
        return this.result;
    }

    private JCTree.JCBlock makeTwrBlock(List<JCTree> list, JCTree.JCBlock jCBlock, boolean bl, int n) {
        JCTree.JCVariableDecl jCVariableDecl;
        Object object;
        if (list.isEmpty()) {
            return jCBlock;
        }
        ListBuffer<JCTree.JCStatement> listBuffer = new ListBuffer<JCTree.JCStatement>();
        JCTree jCTree = (JCTree)list.head;
        JCTree.JCExpression jCExpression = null;
        if (jCTree instanceof JCTree.JCVariableDecl) {
            object = (JCTree.JCVariableDecl)jCTree;
            jCExpression = this.make.Ident(((JCTree.JCVariableDecl)object).sym).setType(jCTree.type);
            listBuffer.add((JCTree.JCStatement)object);
        } else {
            Assert.check(jCTree instanceof JCTree.JCExpression);
            object = new Symbol.VarSymbol(4112L, this.makeSyntheticName(this.names.fromString("twrVar" + n), this.twrVars), jCTree.type.hasTag(TypeTag.BOT) ? this.syms.autoCloseableType : jCTree.type, this.currentMethodSym);
            this.twrVars.enter((Symbol)object);
            jCVariableDecl = this.make.VarDef((Symbol.VarSymbol)object, (JCTree.JCExpression)jCTree);
            jCExpression = this.make.Ident((Symbol)object);
            listBuffer.add(jCVariableDecl);
        }
        object = new Symbol.VarSymbol(4096L, this.makeSyntheticName(this.names.fromString("primaryException" + n), this.twrVars), this.syms.throwableType, this.currentMethodSym);
        this.twrVars.enter((Symbol)object);
        jCVariableDecl = this.make.VarDef((Symbol.VarSymbol)object, this.makeNull());
        listBuffer.add(jCVariableDecl);
        Symbol.VarSymbol varSymbol = new Symbol.VarSymbol(4112L, this.names.fromString("t" + this.target.syntheticNameChar()), this.syms.throwableType, this.currentMethodSym);
        JCTree.JCVariableDecl jCVariableDecl2 = this.make.VarDef(varSymbol, null);
        JCTree.JCStatement jCStatement = this.make.Assignment((Symbol)object, this.make.Ident(varSymbol));
        JCTree.JCThrow jCThrow = this.make.Throw(this.make.Ident(varSymbol));
        JCTree.JCBlock jCBlock2 = this.make.Block(0L, List.of(jCStatement, jCThrow));
        JCTree.JCCatch jCCatch = this.make.Catch(jCVariableDecl2, jCBlock2);
        int n2 = this.make.pos;
        this.make.at(TreeInfo.endPos(jCBlock));
        JCTree.JCBlock jCBlock3 = this.makeTwrFinallyClause((Symbol)object, jCExpression);
        this.make.at(n2);
        JCTree.JCTry jCTry = this.make.Try(this.makeTwrBlock(list.tail, jCBlock, bl, n + 1), List.of(jCCatch), jCBlock3);
        jCTry.finallyCanCompleteNormally = bl;
        listBuffer.add(jCTry);
        JCTree.JCBlock jCBlock4 = this.make.Block(0L, listBuffer.toList());
        return jCBlock4;
    }

    private JCTree.JCBlock makeTwrFinallyClause(Symbol symbol, JCTree.JCExpression jCExpression) {
        Symbol.VarSymbol varSymbol = new Symbol.VarSymbol(4096L, this.make.paramName(2), this.syms.throwableType, this.currentMethodSym);
        JCTree.JCExpressionStatement jCExpressionStatement = this.make.Exec(this.makeCall(this.make.Ident(symbol), this.names.addSuppressed, List.of(this.make.Ident(varSymbol))));
        JCTree.JCBlock jCBlock = this.make.Block(0L, List.of(this.makeResourceCloseInvocation(jCExpression)));
        JCTree.JCVariableDecl jCVariableDecl = this.make.VarDef(varSymbol, null);
        JCTree.JCBlock jCBlock2 = this.make.Block(0L, List.of(jCExpressionStatement));
        List<JCTree.JCCatch> list = List.of(this.make.Catch(jCVariableDecl, jCBlock2));
        JCTree.JCTry jCTry = this.make.Try(jCBlock, list, null);
        jCTry.finallyCanCompleteNormally = true;
        JCTree.JCIf jCIf = this.make.If(this.makeNonNullCheck(this.make.Ident(symbol)), jCTry, this.makeResourceCloseInvocation(jCExpression));
        return this.make.Block(0L, List.of(this.make.If(this.makeNonNullCheck(jCExpression), jCIf, null)));
    }

    private JCTree.JCStatement makeResourceCloseInvocation(JCTree.JCExpression jCExpression) {
        if (this.types.asSuper(jCExpression.type, this.syms.autoCloseableType.tsym) == null) {
            jCExpression = (JCTree.JCExpression)this.convert(jCExpression, this.syms.autoCloseableType);
        }
        JCTree.JCMethodInvocation jCMethodInvocation = this.makeCall(jCExpression, this.names.close, List.nil());
        return this.make.Exec(jCMethodInvocation);
    }

    private JCTree.JCExpression makeNonNullCheck(JCTree.JCExpression jCExpression) {
        return this.makeBinary(JCTree.Tag.NE, jCExpression, this.makeNull());
    }

    JCTree.JCExpression makeOuterThis(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol.TypeSymbol typeSymbol) {
        List<Symbol.VarSymbol> list = this.outerThisStack;
        if (list.isEmpty()) {
            this.log.error(diagnosticPosition, "no.encl.instance.of.type.in.scope", typeSymbol);
            Assert.error();
            return this.makeNull();
        }
        Symbol.VarSymbol varSymbol = (Symbol.VarSymbol)list.head;
        JCTree.JCExpression jCExpression = this.access(this.make.at(diagnosticPosition).Ident(varSymbol));
        Symbol.TypeSymbol typeSymbol2 = varSymbol.type.tsym;
        while (typeSymbol2 != typeSymbol) {
            do {
                if ((list = list.tail).isEmpty()) {
                    this.log.error(diagnosticPosition, "no.encl.instance.of.type.in.scope", typeSymbol);
                    Assert.error();
                    return jCExpression;
                }
                varSymbol = (Symbol.VarSymbol)list.head;
            } while (varSymbol.owner != typeSymbol2);
            if (typeSymbol2.owner.kind != 1 && !typeSymbol2.hasOuterInstance()) {
                this.chk.earlyRefError(diagnosticPosition, typeSymbol);
                Assert.error();
                return this.makeNull();
            }
            jCExpression = this.access(this.make.at(diagnosticPosition).Select(jCExpression, varSymbol));
            typeSymbol2 = varSymbol.type.tsym;
        }
        return jCExpression;
    }

    JCTree.JCExpression makeOwnerThis(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol symbol, boolean bl) {
        Symbol symbol2 = symbol.owner;
        if (bl ? symbol.isMemberOf(this.currentClass, this.types) : this.currentClass.isSubClass(symbol.owner, this.types)) {
            return this.make.at(diagnosticPosition).This(symbol2.erasure(this.types));
        }
        return this.makeOwnerThisN(diagnosticPosition, symbol, bl);
    }

    JCTree.JCExpression makeOwnerThisN(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol symbol, boolean bl) {
        Symbol symbol2 = symbol.owner;
        List<Symbol.VarSymbol> list = this.outerThisStack;
        if (list.isEmpty()) {
            this.log.error(diagnosticPosition, "no.encl.instance.of.type.in.scope", symbol2);
            Assert.error();
            return this.makeNull();
        }
        Symbol.VarSymbol varSymbol = (Symbol.VarSymbol)list.head;
        JCTree.JCExpression jCExpression = this.access(this.make.at(diagnosticPosition).Ident(varSymbol));
        Symbol.TypeSymbol typeSymbol = varSymbol.type.tsym;
        while (!(!bl ? typeSymbol.isSubClass(symbol.owner, this.types) : symbol.isMemberOf(typeSymbol, this.types))) {
            do {
                if ((list = list.tail).isEmpty()) {
                    this.log.error(diagnosticPosition, "no.encl.instance.of.type.in.scope", symbol2);
                    Assert.error();
                    return jCExpression;
                }
                varSymbol = (Symbol.VarSymbol)list.head;
            } while (varSymbol.owner != typeSymbol);
            jCExpression = this.access(this.make.at(diagnosticPosition).Select(jCExpression, varSymbol));
            typeSymbol = varSymbol.type.tsym;
        }
        return jCExpression;
    }

    JCTree.JCStatement initField(int n, Name name) {
        Scope.Entry entry = this.proxies.lookup(name);
        Symbol symbol = entry.sym;
        Assert.check(symbol.owner.kind == 16);
        Symbol symbol2 = entry.next().sym;
        Assert.check(symbol.owner.owner == symbol2.owner);
        this.make.at(n);
        return this.make.Exec(this.make.Assign(this.make.Select(this.make.This(symbol2.owner.erasure(this.types)), symbol2), this.make.Ident(symbol)).setType(symbol2.erasure(this.types)));
    }

    JCTree.JCStatement initOuterThis(int n) {
        Symbol.VarSymbol varSymbol = (Symbol.VarSymbol)this.outerThisStack.head;
        Assert.check(varSymbol.owner.kind == 16);
        Symbol.VarSymbol varSymbol2 = (Symbol.VarSymbol)this.outerThisStack.tail.head;
        Assert.check(varSymbol.owner.owner == varSymbol2.owner);
        this.make.at(n);
        return this.make.Exec(this.make.Assign(this.make.Select(this.make.This(varSymbol2.owner.erasure(this.types)), varSymbol2), this.make.Ident(varSymbol)).setType(varSymbol2.erasure(this.types)));
    }

    private Symbol.ClassSymbol outerCacheClass() {
        Symbol.ClassSymbol classSymbol = this.outermostClassDef.sym;
        if ((classSymbol.flags() & 0x200L) == 0L && !this.target.useInnerCacheClass()) {
            return classSymbol;
        }
        Scope scope = classSymbol.members();
        Scope.Entry entry = scope.elems;
        while (entry != null) {
            if (entry.sym.kind == 2 && entry.sym.name == this.names.empty && (entry.sym.flags() & 0x200L) == 0L) {
                return (Symbol.ClassSymbol)entry.sym;
            }
            entry = entry.sibling;
        }
        return this.makeEmptyClass((long)4104L, (Symbol.ClassSymbol)classSymbol).sym;
    }

    private Symbol.MethodSymbol classDollarSym(JCDiagnostic.DiagnosticPosition diagnosticPosition) {
        Symbol.ClassSymbol classSymbol = this.outerCacheClass();
        Symbol.MethodSymbol methodSymbol = (Symbol.MethodSymbol)this.lookupSynthetic(this.classDollar, classSymbol.members());
        if (methodSymbol == null) {
            methodSymbol = new Symbol.MethodSymbol(4104L, this.classDollar, new Type.MethodType(List.of(this.syms.stringType), this.types.erasure(this.syms.classType), List.nil(), this.syms.methodClass), classSymbol);
            this.enterSynthetic(diagnosticPosition, methodSymbol, classSymbol.members());
            JCTree.JCMethodDecl jCMethodDecl = this.make.MethodDef(methodSymbol, null);
            try {
                jCMethodDecl.body = this.classDollarSymBody(diagnosticPosition, jCMethodDecl);
            } catch (Symbol.CompletionFailure completionFailure) {
                jCMethodDecl.body = this.make.Block(0L, List.nil());
                this.chk.completionError(diagnosticPosition, completionFailure);
            }
            JCTree.JCClassDecl jCClassDecl = this.classDef(classSymbol);
            jCClassDecl.defs = jCClassDecl.defs.prepend(jCMethodDecl);
        }
        return methodSymbol;
    }

    JCTree.JCBlock classDollarSymBody(JCDiagnostic.DiagnosticPosition diagnosticPosition, JCTree.JCMethodDecl jCMethodDecl) {
        JCTree.JCBlock jCBlock;
        Object object;
        JCTree jCTree;
        Object object2;
        JCTree.JCStatement jCStatement;
        Symbol symbol;
        Symbol.MethodSymbol methodSymbol = jCMethodDecl.sym;
        Symbol.ClassSymbol classSymbol = (Symbol.ClassSymbol)methodSymbol.owner;
        if (this.target.classLiteralsNoInit()) {
            symbol = new Symbol.VarSymbol(4104L, this.names.fromString("cl" + this.target.syntheticNameChar()), this.syms.classLoaderType, classSymbol);
            this.enterSynthetic(diagnosticPosition, symbol, classSymbol.members());
            jCStatement = this.make.VarDef((Symbol.VarSymbol)symbol, null);
            object2 = this.classDef(classSymbol);
            ((JCTree.JCClassDecl)object2).defs = ((JCTree.JCClassDecl)object2).defs.prepend(jCStatement);
            jCTree = this.make.NewArray(this.make.Type(classSymbol.type), List.of(this.make.Literal(TypeTag.INT, 0).setType(this.syms.intType)), null);
            jCTree.type = new Type.ArrayType(this.types.erasure(classSymbol.type), this.syms.arrayClass);
            object = this.lookupMethod(this.make_pos, this.names.forName, this.types.erasure(this.syms.classType), List.of(this.syms.stringType, this.syms.booleanType, this.syms.classLoaderType));
            JCTree.JCExpression jCExpression = this.make.Conditional(this.makeBinary(JCTree.Tag.EQ, this.make.Ident(symbol), this.makeNull()), this.make.Assign(this.make.Ident(symbol), this.makeCall(this.makeCall(this.makeCall((JCTree.JCExpression)jCTree, this.names.getClass, List.nil()), this.names.getComponentType, List.nil()), this.names.getClassLoader, List.nil())).setType(this.syms.classLoaderType), this.make.Ident(symbol)).setType(this.syms.classLoaderType);
            List<JCTree.JCExpression> list = List.of(this.make.Ident(((JCTree.JCVariableDecl)jCMethodDecl.params.head).sym), this.makeLit(this.syms.booleanType, 0), jCExpression);
            jCBlock = this.make.Block(0L, List.of(this.make.Call(this.make.App(this.make.Ident((Symbol)object), list))));
        } else {
            symbol = this.lookupMethod(this.make_pos, this.names.forName, this.types.erasure(this.syms.classType), List.of(this.syms.stringType));
            jCBlock = this.make.Block(0L, List.of(this.make.Call(this.make.App(this.make.QualIdent(symbol), List.of(this.make.Ident(((JCTree.JCVariableDecl)jCMethodDecl.params.head).sym))))));
        }
        symbol = new Symbol.VarSymbol(4096L, this.make.paramName(1), this.syms.classNotFoundExceptionType, methodSymbol);
        if (this.target.hasInitCause()) {
            object2 = this.makeCall(this.makeNewClass(this.syms.noClassDefFoundErrorType, List.nil()), this.names.initCause, List.of(this.make.Ident(symbol)));
            jCStatement = this.make.Throw((JCTree.JCExpression)object2);
        } else {
            object2 = this.lookupMethod(this.make_pos, this.names.getMessage, this.syms.classNotFoundExceptionType, List.nil());
            jCStatement = this.make.Throw(this.makeNewClass(this.syms.noClassDefFoundErrorType, List.of(this.make.App(this.make.Select((JCTree.JCExpression)this.make.Ident(symbol), (Symbol)object2), List.nil()))));
        }
        object2 = this.make.Block(0L, List.of(jCStatement));
        jCTree = this.make.Catch(this.make.VarDef((Symbol.VarSymbol)symbol, null), (JCTree.JCBlock)object2);
        object = this.make.Try(jCBlock, List.of(jCTree), null);
        return this.make.Block(0L, List.of(object));
    }

    private JCTree.JCMethodInvocation makeCall(JCTree.JCExpression jCExpression, Name name, List<JCTree.JCExpression> list) {
        Assert.checkNonNull(jCExpression.type);
        Symbol.MethodSymbol methodSymbol = this.lookupMethod(this.make_pos, name, jCExpression.type, TreeInfo.types(list));
        return this.make.App(this.make.Select(jCExpression, methodSymbol), list);
    }

    private Name cacheName(String string) {
        StringBuilder stringBuilder = new StringBuilder();
        if (string.startsWith("[")) {
            stringBuilder = stringBuilder.append("array");
            while (string.startsWith("[")) {
                stringBuilder = stringBuilder.append(this.target.syntheticNameChar());
                string = string.substring(1);
            }
            if (string.startsWith("L")) {
                string = string.substring(0, string.length() - 1);
            }
        } else {
            stringBuilder = stringBuilder.append("class" + this.target.syntheticNameChar());
        }
        stringBuilder = stringBuilder.append(string.replace('.', this.target.syntheticNameChar()));
        return this.names.fromString(stringBuilder.toString());
    }

    private Symbol.VarSymbol cacheSym(JCDiagnostic.DiagnosticPosition diagnosticPosition, String string) {
        Symbol.ClassSymbol classSymbol = this.outerCacheClass();
        Name name = this.cacheName(string);
        Symbol.VarSymbol varSymbol = (Symbol.VarSymbol)this.lookupSynthetic(name, classSymbol.members());
        if (varSymbol == null) {
            varSymbol = new Symbol.VarSymbol(4104L, name, this.types.erasure(this.syms.classType), classSymbol);
            this.enterSynthetic(diagnosticPosition, varSymbol, classSymbol.members());
            JCTree.JCVariableDecl jCVariableDecl = this.make.VarDef(varSymbol, null);
            JCTree.JCClassDecl jCClassDecl = this.classDef(classSymbol);
            jCClassDecl.defs = jCClassDecl.defs.prepend(jCVariableDecl);
        }
        return varSymbol;
    }

    private JCTree.JCExpression classOf(JCTree jCTree) {
        return this.classOfType(jCTree.type, jCTree.pos());
    }

    private JCTree.JCExpression classOfType(Type type, JCDiagnostic.DiagnosticPosition diagnosticPosition) {
        switch (type.getTag()) {
            case BYTE: 
            case SHORT: 
            case CHAR: 
            case INT: 
            case LONG: 
            case FLOAT: 
            case DOUBLE: 
            case BOOLEAN: 
            case VOID: {
                Symbol.ClassSymbol classSymbol = this.types.boxedClass(type);
                Symbol symbol = this.rs.accessBase(this.rs.findIdentInType(this.attrEnv, classSymbol.type, this.names.TYPE, 4), diagnosticPosition, classSymbol.type, this.names.TYPE, true);
                if (symbol.kind == 4) {
                    ((Symbol.VarSymbol)symbol).getConstValue();
                }
                return this.make.QualIdent(symbol);
            }
            case CLASS: 
            case ARRAY: {
                if (this.target.hasClassLiterals()) {
                    Symbol.VarSymbol varSymbol = new Symbol.VarSymbol(25L, this.names._class, this.syms.classType, type.tsym);
                    return this.make_at(diagnosticPosition).Select(this.make.Type(type), varSymbol);
                }
                String string = this.writer.xClassName(type).toString().replace('/', '.');
                Symbol.VarSymbol varSymbol = this.cacheSym(diagnosticPosition, string);
                return this.make_at(diagnosticPosition).Conditional(this.makeBinary(JCTree.Tag.EQ, this.make.Ident(varSymbol), this.makeNull()), this.make.Assign(this.make.Ident(varSymbol), this.make.App(this.make.Ident(this.classDollarSym(diagnosticPosition)), List.of(this.make.Literal(TypeTag.CLASS, string).setType(this.syms.stringType)))).setType(this.types.erasure(this.syms.classType)), this.make.Ident(varSymbol)).setType(this.types.erasure(this.syms.classType));
            }
        }
        throw new AssertionError();
    }

    private Symbol.ClassSymbol assertionsDisabledClass() {
        if (this.assertionsDisabledClassCache != null) {
            return this.assertionsDisabledClassCache;
        }
        this.assertionsDisabledClassCache = this.makeEmptyClass((long)4104L, (Symbol.ClassSymbol)this.outermostClassDef.sym).sym;
        return this.assertionsDisabledClassCache;
    }

    private JCTree.JCExpression assertFlagTest(JCDiagnostic.DiagnosticPosition diagnosticPosition) {
        Symbol.ClassSymbol classSymbol = this.outermostClassDef.sym;
        Symbol.ClassSymbol classSymbol2 = !this.currentClass.isInterface() ? this.currentClass : this.assertionsDisabledClass();
        Symbol.VarSymbol varSymbol = (Symbol.VarSymbol)this.lookupSynthetic(this.dollarAssertionsDisabled, classSymbol2.members());
        if (varSymbol == null) {
            varSymbol = new Symbol.VarSymbol(4120L, this.dollarAssertionsDisabled, this.syms.booleanType, classSymbol2);
            this.enterSynthetic(diagnosticPosition, varSymbol, classSymbol2.members());
            Symbol.MethodSymbol methodSymbol = this.lookupMethod(diagnosticPosition, this.names.desiredAssertionStatus, this.types.erasure(this.syms.classType), List.nil());
            JCTree.JCClassDecl jCClassDecl = this.classDef(classSymbol2);
            this.make_at(jCClassDecl.pos());
            JCTree.JCUnary jCUnary = this.makeUnary(JCTree.Tag.NOT, this.make.App(this.make.Select(this.classOfType(this.types.erasure(classSymbol.type), jCClassDecl.pos()), methodSymbol)));
            JCTree.JCVariableDecl jCVariableDecl = this.make.VarDef(varSymbol, jCUnary);
            jCClassDecl.defs = jCClassDecl.defs.prepend(jCVariableDecl);
            if (this.currentClass.isInterface()) {
                JCTree.JCClassDecl jCClassDecl2 = this.classDef(this.currentClass);
                this.make_at(jCClassDecl2.pos());
                JCTree.JCIf jCIf = this.make.If(this.make.QualIdent(varSymbol), this.make.Skip(), null);
                JCTree.JCBlock jCBlock = this.make.Block(8L, List.of(jCIf));
                jCClassDecl2.defs = jCClassDecl2.defs.prepend(jCBlock);
            }
        }
        this.make_at(diagnosticPosition);
        return this.makeUnary(JCTree.Tag.NOT, this.make.Ident(varSymbol));
    }

    JCTree abstractRval(JCTree jCTree, Type type, TreeBuilder treeBuilder) {
        Object object;
        jCTree = TreeInfo.skipParens(jCTree);
        switch (jCTree.getTag()) {
            case LITERAL: {
                return treeBuilder.build(jCTree);
            }
            case IDENT: {
                object = (JCTree.JCIdent)jCTree;
                if ((((JCTree.JCIdent)object).sym.flags() & 0x10L) == 0L || ((JCTree.JCIdent)object).sym.owner.kind != 16) break;
                return treeBuilder.build(jCTree);
            }
        }
        object = new Symbol.VarSymbol(4112L, this.names.fromString(this.target.syntheticNameChar() + "" + jCTree.hashCode()), type, this.currentMethodSym);
        jCTree = this.convert(jCTree, type);
        JCTree.JCVariableDecl jCVariableDecl = this.make.VarDef((Symbol.VarSymbol)object, (JCTree.JCExpression)jCTree);
        JCTree jCTree2 = treeBuilder.build(this.make.Ident((Symbol)object));
        JCTree.LetExpr letExpr = this.make.LetExpr(jCVariableDecl, jCTree2);
        letExpr.type = jCTree2.type;
        return letExpr;
    }

    JCTree abstractRval(JCTree jCTree, TreeBuilder treeBuilder) {
        return this.abstractRval(jCTree, jCTree.type, treeBuilder);
    }

    JCTree abstractLval(JCTree jCTree, final TreeBuilder treeBuilder) {
        jCTree = TreeInfo.skipParens(jCTree);
        switch (jCTree.getTag()) {
            case IDENT: {
                return treeBuilder.build(jCTree);
            }
            case SELECT: {
                final JCTree.JCFieldAccess jCFieldAccess = (JCTree.JCFieldAccess)jCTree;
                JCTree.JCExpression jCExpression = TreeInfo.skipParens(jCFieldAccess.selected);
                Symbol symbol = TreeInfo.symbol(jCFieldAccess.selected);
                if (symbol != null && symbol.kind == 2) {
                    return treeBuilder.build(jCTree);
                }
                return this.abstractRval(jCFieldAccess.selected, new TreeBuilder(){

                    @Override
                    public JCTree build(JCTree jCTree) {
                        return treeBuilder.build(Lower.this.make.Select((JCTree.JCExpression)jCTree, jCFieldAccess.sym));
                    }
                });
            }
            case INDEXED: {
                final JCTree.JCArrayAccess jCArrayAccess = (JCTree.JCArrayAccess)jCTree;
                return this.abstractRval(jCArrayAccess.indexed, new TreeBuilder(){

                    @Override
                    public JCTree build(final JCTree jCTree) {
                        return Lower.this.abstractRval(jCArrayAccess.index, ((Lower)Lower.this).syms.intType, new TreeBuilder(){

                            @Override
                            public JCTree build(JCTree jCTree2) {
                                JCTree.JCArrayAccess jCArrayAccess = Lower.this.make.Indexed((JCTree.JCExpression)jCTree, (JCTree.JCExpression)jCTree2);
                                ((JCTree)jCArrayAccess).setType(jCArrayAccess.type);
                                return treeBuilder.build(jCArrayAccess);
                            }
                        });
                    }
                });
            }
            case TYPECAST: {
                return this.abstractLval(((JCTree.JCTypeCast)jCTree).expr, treeBuilder);
            }
        }
        throw new AssertionError(jCTree);
    }

    JCTree makeComma(JCTree jCTree, final JCTree jCTree2) {
        return this.abstractRval(jCTree, new TreeBuilder(){

            @Override
            public JCTree build(JCTree jCTree) {
                return jCTree2;
            }
        });
    }

    @Override
    public <T extends JCTree> T translate(T t2) {
        if (t2 == null) {
            return null;
        }
        this.make_at(t2.pos());
        T t3 = super.translate(t2);
        if (this.endPosTable != null && t3 != t2) {
            this.endPosTable.replaceTree(t2, t3);
        }
        return t3;
    }

    public <T extends JCTree> T translate(T t2, Type type) {
        return t2 == null ? null : (T)this.boxIfNeeded(this.translate(t2), type);
    }

    public <T extends JCTree> T translate(T t2, JCTree.JCExpression jCExpression) {
        JCTree.JCExpression jCExpression2 = this.enclOp;
        this.enclOp = jCExpression;
        T t3 = this.translate(t2);
        this.enclOp = jCExpression2;
        return t3;
    }

    public <T extends JCTree> List<T> translate(List<T> list, JCTree.JCExpression jCExpression) {
        JCTree.JCExpression jCExpression2 = this.enclOp;
        this.enclOp = jCExpression;
        List<T> list2 = this.translate((T)((Object)list));
        this.enclOp = jCExpression2;
        return list2;
    }

    public <T extends JCTree> List<T> translate(List<T> list, Type type) {
        if (list == null) {
            return null;
        }
        List<Object> list2 = list;
        while (list2.nonEmpty()) {
            list2.head = this.translate((JCTree)list2.head, type);
            list2 = list2.tail;
        }
        return list;
    }

    @Override
    public void visitTopLevel(JCTree.JCCompilationUnit jCCompilationUnit) {
        if (this.needPackageInfoClass(jCCompilationUnit)) {
            Name name = this.names.package_info;
            long l = 1536L;
            if (this.target.isPackageInfoSynthetic()) {
                l |= 0x1000L;
            }
            JCTree.JCClassDecl jCClassDecl = this.make.ClassDef(this.make.Modifiers(l, jCCompilationUnit.packageAnnotations), name, List.nil(), null, List.nil(), List.nil());
            Symbol.ClassSymbol classSymbol = jCCompilationUnit.packge.package_info;
            classSymbol.flags_field |= l;
            classSymbol.setAttributes(jCCompilationUnit.packge);
            Type.ClassType classType = (Type.ClassType)classSymbol.type;
            classType.supertype_field = this.syms.objectType;
            classType.interfaces_field = List.nil();
            jCClassDecl.sym = classSymbol;
            this.translated.append(jCClassDecl);
        }
    }

    private boolean needPackageInfoClass(JCTree.JCCompilationUnit jCCompilationUnit) {
        switch (this.pkginfoOpt) {
            case ALWAYS: {
                return true;
            }
            case LEGACY: {
                return jCCompilationUnit.packageAnnotations.nonEmpty();
            }
            case NONEMPTY: {
                for (Attribute.Compound compound : jCCompilationUnit.packge.getDeclarationAttributes()) {
                    Attribute.RetentionPolicy retentionPolicy = this.types.getRetention(compound);
                    if (retentionPolicy == Attribute.RetentionPolicy.SOURCE) continue;
                    return true;
                }
                return false;
            }
        }
        throw new AssertionError();
    }

    @Override
    public void visitClassDef(JCTree.JCClassDecl jCClassDecl) {
        List<JCTree> list;
        List<JCTree> list2;
        Env<AttrContext> env = this.attrEnv;
        Symbol.ClassSymbol classSymbol = this.currentClass;
        Symbol.MethodSymbol methodSymbol = this.currentMethodSym;
        this.currentClass = jCClassDecl.sym;
        this.currentMethodSym = null;
        this.attrEnv = this.typeEnvs.remove(this.currentClass);
        if (this.attrEnv == null) {
            this.attrEnv = env;
        }
        this.classdefs.put(this.currentClass, jCClassDecl);
        this.proxies = this.proxies.dup(this.currentClass);
        List<Symbol.VarSymbol> list3 = this.outerThisStack;
        if ((jCClassDecl.mods.flags & 0x4000L) != 0L && (this.types.supertype((Type)this.currentClass.type).tsym.flags() & 0x4000L) == 0L) {
            this.visitEnumDef(jCClassDecl);
        }
        JCTree.JCVariableDecl jCVariableDecl = null;
        if (this.currentClass.hasOuterInstance()) {
            jCVariableDecl = this.outerThisDef(jCClassDecl.pos, this.currentClass);
        }
        List<JCTree.JCVariableDecl> list4 = this.freevarDefs(jCClassDecl.pos, this.freevars(this.currentClass), this.currentClass);
        jCClassDecl.extending = this.translate(jCClassDecl.extending);
        jCClassDecl.implementing = this.translate((JCTree)((Object)jCClassDecl.implementing));
        if (this.currentClass.isLocal()) {
            list2 = this.currentClass.owner.enclClass();
            if (((Symbol.ClassSymbol)((Object)list2)).trans_local == null) {
                ((Symbol.ClassSymbol)((Object)list2)).trans_local = List.nil();
            }
            ((Symbol.ClassSymbol)((Object)list2)).trans_local = ((Symbol.ClassSymbol)((Object)list2)).trans_local.prepend(this.currentClass);
        }
        list2 = List.nil();
        while (jCClassDecl.defs != list2) {
            List<JCTree> list5 = list = jCClassDecl.defs;
            while (list5.nonEmpty() && list5 != list2) {
                JCTree jCTree = this.outermostMemberDef;
                if (jCTree == null) {
                    this.outermostMemberDef = (JCTree)list5.head;
                }
                list5.head = this.translate((JCTree)list5.head);
                this.outermostMemberDef = jCTree;
                list5 = list5.tail;
            }
            list2 = list;
        }
        if ((jCClassDecl.mods.flags & 4L) != 0L) {
            jCClassDecl.mods.flags |= 1L;
        }
        jCClassDecl.mods.flags &= 0x7E11L;
        jCClassDecl.name = Convert.shortName(this.currentClass.flatName());
        list = list4;
        while (list.nonEmpty()) {
            jCClassDecl.defs = jCClassDecl.defs.prepend((JCTree)list.head);
            this.enterSynthetic(jCClassDecl.pos(), ((JCTree.JCVariableDecl)list.head).sym, this.currentClass.members());
            list = list.tail;
        }
        if (this.currentClass.hasOuterInstance()) {
            jCClassDecl.defs = jCClassDecl.defs.prepend(jCVariableDecl);
            this.enterSynthetic(jCClassDecl.pos(), jCVariableDecl.sym, this.currentClass.members());
        }
        this.proxies = this.proxies.leave();
        this.outerThisStack = list3;
        this.translated.append(jCClassDecl);
        this.attrEnv = env;
        this.currentClass = classSymbol;
        this.currentMethodSym = methodSymbol;
        this.result = this.make_at(jCClassDecl.pos()).Block(4096L, List.nil());
    }

    private void visitEnumDef(JCTree.JCClassDecl jCClassDecl) {
        JCTree jCTree;
        JCTree.JCStatement jCStatement;
        JCTree jCTree2;
        Object object;
        Symbol symbol;
        List<JCTree> list;
        Object object2;
        Object object3;
        this.make_at(jCClassDecl.pos());
        if (jCClassDecl.extending == null) {
            jCClassDecl.extending = this.make.Type(this.types.supertype(jCClassDecl.type));
        }
        JCTree.JCExpression jCExpression = this.classOfType(jCClassDecl.sym.type, jCClassDecl.pos()).setType(this.types.erasure(this.syms.classType));
        int n = 0;
        ListBuffer<JCTree.JCExpression> listBuffer = new ListBuffer<JCTree.JCExpression>();
        ListBuffer<Object> listBuffer2 = new ListBuffer<Object>();
        ListBuffer listBuffer3 = new ListBuffer();
        Object object4 = jCClassDecl.defs;
        while (((List)object4).nonEmpty()) {
            if (((JCTree)((List)object4).head).hasTag(JCTree.Tag.VARDEF) && (((JCTree.JCVariableDecl)((List)object4).head).mods.flags & 0x4000L) != 0L) {
                object3 = (JCTree.JCVariableDecl)((List)object4).head;
                this.visitEnumConstantDef((JCTree.JCVariableDecl)object3, n++);
                listBuffer.append(this.make.QualIdent(((JCTree.JCVariableDecl)object3).sym));
                listBuffer2.append(object3);
            } else {
                listBuffer3.append(((List)object4).head);
            }
            object4 = ((List)object4).tail;
        }
        object4 = this.names.fromString(this.target.syntheticNameChar() + "VALUES");
        while (jCClassDecl.sym.members().lookup((Name)object4).scope != null) {
            object4 = this.names.fromString(object4 + "" + this.target.syntheticNameChar());
        }
        object3 = new Type.ArrayType(this.types.erasure(jCClassDecl.type), this.syms.arrayClass);
        Symbol.VarSymbol varSymbol = new Symbol.VarSymbol(4122L, (Name)object4, (Type)object3, jCClassDecl.type.tsym);
        JCTree.JCNewArray jCNewArray = this.make.NewArray(this.make.Type(this.types.erasure(jCClassDecl.type)), List.nil(), listBuffer.toList());
        jCNewArray.type = object3;
        listBuffer2.append(this.make.VarDef(varSymbol, jCNewArray));
        jCClassDecl.sym.members().enter(varSymbol);
        Symbol.MethodSymbol methodSymbol = this.lookupMethod(jCClassDecl.pos(), this.names.values, jCClassDecl.type, List.nil());
        if (this.useClone()) {
            object2 = this.make.TypeCast(methodSymbol.type.getReturnType(), (JCTree.JCExpression)this.make.App(this.make.Select((JCTree.JCExpression)this.make.Ident(varSymbol), this.syms.arrayCloneMethod)));
            list = List.of(this.make.Return((JCTree.JCExpression)object2));
        } else {
            object2 = this.names.fromString(this.target.syntheticNameChar() + "result");
            while (jCClassDecl.sym.members().lookup((Name)object2).scope != null) {
                object2 = this.names.fromString(object2 + "" + this.target.syntheticNameChar());
            }
            symbol = new Symbol.VarSymbol(4112L, (Name)object2, (Type)object3, methodSymbol);
            object = this.make.NewArray(this.make.Type(this.types.erasure(jCClassDecl.type)), List.of(this.make.Select((JCTree.JCExpression)this.make.Ident(varSymbol), this.syms.lengthVar)), null);
            ((JCTree.JCNewArray)object).type = object3;
            jCTree2 = this.make.VarDef((Symbol.VarSymbol)symbol, (JCTree.JCExpression)object);
            if (this.systemArraycopyMethod == null) {
                this.systemArraycopyMethod = new Symbol.MethodSymbol(9L, this.names.fromString("arraycopy"), new Type.MethodType(List.of(this.syms.objectType, this.syms.intType, this.syms.objectType, this.syms.intType, this.syms.intType), this.syms.voidType, List.nil(), this.syms.methodClass), this.syms.systemType.tsym);
            }
            jCStatement = this.make.Exec(this.make.App(this.make.Select((JCTree.JCExpression)this.make.Ident(this.syms.systemType.tsym), this.systemArraycopyMethod), List.of(this.make.Ident(varSymbol), this.make.Literal(0), this.make.Ident(symbol), this.make.Literal(0), this.make.Select((JCTree.JCExpression)this.make.Ident(varSymbol), this.syms.lengthVar))));
            jCTree = this.make.Return(this.make.Ident(symbol));
            list = List.of(jCTree2, jCStatement, jCTree);
        }
        object2 = this.make.MethodDef(methodSymbol, this.make.Block(0L, list));
        listBuffer2.append(object2);
        if (this.debugLower) {
            System.err.println(jCClassDecl.sym + ".valuesDef = " + object2);
        }
        Assert.check(((symbol = this.lookupMethod(jCClassDecl.pos(), this.names.valueOf, jCClassDecl.sym.type, List.of(this.syms.stringType))).flags() & 8L) != 0L);
        object = (Symbol.VarSymbol)((Symbol.MethodSymbol)symbol).params.head;
        jCTree2 = this.make.Ident((Symbol)object);
        jCStatement = this.make.Return(this.make.TypeCast(jCClassDecl.sym.type, (JCTree.JCExpression)this.makeCall(this.make.Ident(this.syms.enumSym), this.names.valueOf, List.of(jCExpression, jCTree2))));
        jCTree = this.make.MethodDef((Symbol.MethodSymbol)symbol, this.make.Block(0L, List.of(jCStatement)));
        ((JCTree.JCIdent)jCTree2).sym = ((JCTree.JCVariableDecl)jCTree.params.head).sym;
        if (this.debugLower) {
            System.err.println(jCClassDecl.sym + ".valueOf = " + jCTree);
        }
        listBuffer2.append(jCTree);
        listBuffer2.appendList(listBuffer3.toList());
        jCClassDecl.defs = listBuffer2.toList();
    }

    private boolean useClone() {
        try {
            Scope.Entry entry = this.syms.objectType.tsym.members().lookup(this.names.clone);
            return entry.sym != null;
        } catch (Symbol.CompletionFailure completionFailure) {
            return false;
        }
    }

    private void visitEnumConstantDef(JCTree.JCVariableDecl jCVariableDecl, int n) {
        JCTree.JCNewClass jCNewClass = (JCTree.JCNewClass)jCVariableDecl.init;
        jCNewClass.args = jCNewClass.args.prepend(this.makeLit(this.syms.intType, n)).prepend(this.makeLit(this.syms.stringType, jCVariableDecl.name.toString()));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void visitMethodDef(JCTree.JCMethodDecl jCMethodDecl) {
        Object object;
        JCTree jCTree;
        if (jCMethodDecl.name == this.names.init && (this.currentClass.flags_field & 0x4000L) != 0L) {
            jCTree = this.make_at(jCMethodDecl.pos()).Param(this.names.fromString(this.target.syntheticNameChar() + "enum" + this.target.syntheticNameChar() + "name"), this.syms.stringType, jCMethodDecl.sym);
            ((JCTree.JCVariableDecl)jCTree).mods.flags |= 0x1000L;
            ((JCTree.JCVariableDecl)jCTree).sym.flags_field |= 0x1000L;
            object = this.make.Param(this.names.fromString(this.target.syntheticNameChar() + "enum" + this.target.syntheticNameChar() + "ordinal"), this.syms.intType, jCMethodDecl.sym);
            ((JCTree.JCVariableDecl)object).mods.flags |= 0x1000L;
            ((JCTree.JCVariableDecl)object).sym.flags_field |= 0x1000L;
            jCMethodDecl.params = jCMethodDecl.params.prepend((JCTree.JCVariableDecl)object).prepend((JCTree.JCVariableDecl)jCTree);
            Symbol.MethodSymbol methodSymbol = jCMethodDecl.sym;
            methodSymbol.extraParams = methodSymbol.extraParams.prepend(((JCTree.JCVariableDecl)object).sym);
            methodSymbol.extraParams = methodSymbol.extraParams.prepend(((JCTree.JCVariableDecl)jCTree).sym);
            Type type = methodSymbol.erasure(this.types);
            methodSymbol.erasure_field = new Type.MethodType(type.getParameterTypes().prepend(this.syms.intType).prepend(this.syms.stringType), type.getReturnType(), type.getThrownTypes(), this.syms.methodClass);
        }
        jCTree = this.currentMethodDef;
        object = this.currentMethodSym;
        try {
            this.currentMethodDef = jCMethodDecl;
            this.currentMethodSym = jCMethodDecl.sym;
            this.visitMethodDefInternal(jCMethodDecl);
        } finally {
            this.currentMethodDef = jCTree;
            this.currentMethodSym = object;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void visitMethodDefInternal(JCTree.JCMethodDecl jCMethodDecl) {
        if (jCMethodDecl.name == this.names.init && (this.currentClass.isInner() || this.currentClass.isLocal())) {
            List<Object> list;
            Symbol.MethodSymbol methodSymbol = jCMethodDecl.sym;
            this.proxies = this.proxies.dup(methodSymbol);
            List<Symbol.VarSymbol> list2 = this.outerThisStack;
            List<Symbol.VarSymbol> list3 = this.freevars(this.currentClass);
            JCTree.JCVariableDecl jCVariableDecl = null;
            if (this.currentClass.hasOuterInstance()) {
                jCVariableDecl = this.outerThisDef(jCMethodDecl.pos, methodSymbol);
            }
            List<JCTree.JCVariableDecl> list4 = this.freevarDefs(jCMethodDecl.pos, list3, methodSymbol, 0x200000000L);
            jCMethodDecl.restype = this.translate(jCMethodDecl.restype);
            jCMethodDecl.params = this.translateVarDefs(jCMethodDecl.params);
            jCMethodDecl.thrown = this.translate((JCTree)((Object)jCMethodDecl.thrown));
            if (jCMethodDecl.body == null) {
                this.result = jCMethodDecl;
                return;
            }
            jCMethodDecl.params = jCMethodDecl.params.appendList(list4);
            if (this.currentClass.hasOuterInstance()) {
                jCMethodDecl.params = jCMethodDecl.params.prepend(jCVariableDecl);
            }
            JCTree.JCStatement jCStatement = (JCTree.JCStatement)this.translate((JCTree)jCMethodDecl.body.stats.head);
            List<Object> list5 = List.nil();
            if (list3.nonEmpty()) {
                list = List.nil();
                List list6 = list3;
                while (list6.nonEmpty()) {
                    if (TreeInfo.isInitialConstructor(jCMethodDecl)) {
                        Name name = this.proxyName(((Symbol.VarSymbol)list6.head).name);
                        methodSymbol.capturedLocals = methodSymbol.capturedLocals.append((Symbol.VarSymbol)this.proxies.lookup((Name)name).sym);
                        list5 = list5.prepend(this.initField(jCMethodDecl.body.pos, name));
                    }
                    list = list.prepend(((Symbol.VarSymbol)list6.head).erasure(this.types));
                    list6 = list6.tail;
                }
                list6 = methodSymbol.erasure(this.types);
                methodSymbol.erasure_field = new Type.MethodType(((Type)((Object)list6)).getParameterTypes().appendList(list), ((Type)((Object)list6)).getReturnType(), ((Type)((Object)list6)).getThrownTypes(), this.syms.methodClass);
            }
            if (this.currentClass.hasOuterInstance() && TreeInfo.isInitialConstructor(jCMethodDecl)) {
                list5 = list5.prepend(this.initOuterThis(jCMethodDecl.body.pos));
            }
            this.proxies = this.proxies.leave();
            list = this.translate((JCTree)((Object)jCMethodDecl.body.stats.tail));
            jCMethodDecl.body.stats = this.target.initializeFieldsBeforeSuper() ? list.prepend(jCStatement).prependList(list5) : list.prependList(list5).prepend(jCStatement);
            this.outerThisStack = list2;
        } else {
            Map<Symbol, Symbol> map = this.lambdaTranslationMap;
            try {
                this.lambdaTranslationMap = (jCMethodDecl.sym.flags() & 0x1000L) != 0L && jCMethodDecl.sym.name.startsWith(this.names.lambda) ? this.makeTranslationMap(jCMethodDecl) : null;
                super.visitMethodDef(jCMethodDecl);
            } finally {
                this.lambdaTranslationMap = map;
            }
        }
        this.result = jCMethodDecl;
    }

    private Map<Symbol, Symbol> makeTranslationMap(JCTree.JCMethodDecl jCMethodDecl) {
        HashMap<Symbol, Symbol> hashMap = new HashMap<Symbol, Symbol>();
        for (JCTree.JCVariableDecl jCVariableDecl : jCMethodDecl.params) {
            Symbol.VarSymbol varSymbol = jCVariableDecl.sym;
            if (varSymbol == varSymbol.baseSymbol()) continue;
            hashMap.put(varSymbol.baseSymbol(), varSymbol);
        }
        return hashMap;
    }

    @Override
    public void visitAnnotatedType(JCTree.JCAnnotatedType jCAnnotatedType) {
        jCAnnotatedType.annotations = List.nil();
        jCAnnotatedType.underlyingType = this.translate(jCAnnotatedType.underlyingType);
        if (jCAnnotatedType.type.isAnnotated()) {
            jCAnnotatedType.type = jCAnnotatedType.underlyingType.type.unannotatedType().annotatedType((List<Attribute.TypeCompound>)jCAnnotatedType.type.getAnnotationMirrors());
        } else if (jCAnnotatedType.underlyingType.type.isAnnotated()) {
            jCAnnotatedType.type = jCAnnotatedType.underlyingType.type;
        }
        this.result = jCAnnotatedType;
    }

    @Override
    public void visitTypeCast(JCTree.JCTypeCast jCTypeCast) {
        jCTypeCast.clazz = this.translate(jCTypeCast.clazz);
        jCTypeCast.expr = jCTypeCast.type.isPrimitive() != jCTypeCast.expr.type.isPrimitive() ? this.translate(jCTypeCast.expr, jCTypeCast.type) : this.translate(jCTypeCast.expr);
        this.result = jCTypeCast;
    }

    @Override
    public void visitNewClass(JCTree.JCNewClass jCNewClass) {
        Symbol symbol;
        Symbol.ClassSymbol classSymbol = (Symbol.ClassSymbol)jCNewClass.constructor.owner;
        boolean bl = (jCNewClass.constructor.owner.flags() & 0x4000L) != 0L;
        List<Type> list = jCNewClass.constructor.type.getParameterTypes();
        if (bl) {
            list = list.prepend(this.syms.intType).prepend(this.syms.stringType);
        }
        jCNewClass.args = this.boxArgs(list, jCNewClass.args, jCNewClass.varargsElement);
        jCNewClass.varargsElement = null;
        if (classSymbol.isLocal()) {
            jCNewClass.args = jCNewClass.args.appendList(this.loadFreevars(jCNewClass.pos(), this.freevars(classSymbol)));
        }
        if ((symbol = this.accessConstructor(jCNewClass.pos(), jCNewClass.constructor)) != jCNewClass.constructor) {
            jCNewClass.args = jCNewClass.args.append(this.makeNull());
            jCNewClass.constructor = symbol;
        }
        if (classSymbol.hasOuterInstance()) {
            JCTree.JCExpression jCExpression;
            if (jCNewClass.encl != null) {
                jCExpression = this.attr.makeNullCheck(this.translate(jCNewClass.encl));
                jCExpression.type = jCNewClass.encl.type;
            } else {
                jCExpression = classSymbol.isLocal() ? this.makeThis(jCNewClass.pos(), classSymbol.type.getEnclosingType().tsym) : this.makeOwnerThis(jCNewClass.pos(), classSymbol, false);
            }
            jCNewClass.args = jCNewClass.args.prepend(jCExpression);
        }
        jCNewClass.encl = null;
        if (jCNewClass.def != null) {
            this.translate(jCNewClass.def);
            jCNewClass.clazz = this.access(this.make_at(jCNewClass.clazz.pos()).Ident(jCNewClass.def.sym));
            jCNewClass.def = null;
        } else {
            jCNewClass.clazz = this.access(classSymbol, jCNewClass.clazz, this.enclOp, false);
        }
        this.result = jCNewClass;
    }

    @Override
    public void visitConditional(JCTree.JCConditional jCConditional) {
        JCTree.JCExpression jCExpression = jCConditional.cond = this.translate(jCConditional.cond, (Type)this.syms.booleanType);
        if (jCExpression.type.isTrue()) {
            this.result = this.convert(this.translate(jCConditional.truepart, jCConditional.type), jCConditional.type);
            this.addPrunedInfo(jCExpression);
        } else if (jCExpression.type.isFalse()) {
            this.result = this.convert(this.translate(jCConditional.falsepart, jCConditional.type), jCConditional.type);
            this.addPrunedInfo(jCExpression);
        } else {
            jCConditional.truepart = this.translate(jCConditional.truepart, jCConditional.type);
            jCConditional.falsepart = this.translate(jCConditional.falsepart, jCConditional.type);
            this.result = jCConditional;
        }
    }

    private JCTree convert(JCTree jCTree, Type type) {
        if (jCTree.type == type || jCTree.type.hasTag(TypeTag.BOT)) {
            return jCTree;
        }
        JCTree.JCTypeCast jCTypeCast = this.make_at(jCTree.pos()).TypeCast(this.make.Type(type), (JCTree.JCExpression)jCTree);
        jCTypeCast.type = jCTree.type.constValue() != null ? this.cfolder.coerce(jCTree.type, type) : type;
        return jCTypeCast;
    }

    @Override
    public void visitIf(JCTree.JCIf jCIf) {
        JCTree.JCExpression jCExpression = jCIf.cond = this.translate(jCIf.cond, (Type)this.syms.booleanType);
        if (jCExpression.type.isTrue()) {
            this.result = this.translate(jCIf.thenpart);
            this.addPrunedInfo(jCExpression);
        } else if (jCExpression.type.isFalse()) {
            this.result = jCIf.elsepart != null ? this.translate(jCIf.elsepart) : this.make.Skip();
            this.addPrunedInfo(jCExpression);
        } else {
            jCIf.thenpart = this.translate(jCIf.thenpart);
            jCIf.elsepart = this.translate(jCIf.elsepart);
            this.result = jCIf;
        }
    }

    @Override
    public void visitAssert(JCTree.JCAssert jCAssert) {
        JCDiagnostic.DiagnosticPosition diagnosticPosition = jCAssert.detail == null ? jCAssert.pos() : jCAssert.detail.pos();
        jCAssert.cond = this.translate(jCAssert.cond, (Type)this.syms.booleanType);
        if (!jCAssert.cond.type.isTrue()) {
            List<JCTree.JCExpression> list;
            JCTree.JCExpression jCExpression = this.assertFlagTest(jCAssert.pos());
            List<JCTree.JCExpression> list2 = list = jCAssert.detail == null ? List.nil() : List.of(this.translate(jCAssert.detail));
            if (!jCAssert.cond.type.isFalse()) {
                jCExpression = this.makeBinary(JCTree.Tag.AND, jCExpression, this.makeUnary(JCTree.Tag.NOT, jCAssert.cond));
            }
            this.result = this.make.If(jCExpression, this.make_at(jCAssert).Throw(this.makeNewClass(this.syms.assertionErrorType, list)), null);
        } else {
            this.result = this.make.Skip();
        }
    }

    @Override
    public void visitApply(JCTree.JCMethodInvocation jCMethodInvocation) {
        Symbol symbol = TreeInfo.symbol(jCMethodInvocation.meth);
        List<Type> list = symbol.type.getParameterTypes();
        if (this.allowEnums && symbol.name == this.names.init && symbol.owner == this.syms.enumSym) {
            list = list.tail.tail;
        }
        jCMethodInvocation.args = this.boxArgs(list, jCMethodInvocation.args, jCMethodInvocation.varargsElement);
        jCMethodInvocation.varargsElement = null;
        Name name = TreeInfo.name(jCMethodInvocation.meth);
        if (symbol.name == this.names.init) {
            Object object;
            Symbol.ClassSymbol classSymbol;
            Symbol symbol2 = this.accessConstructor(jCMethodInvocation.pos(), symbol);
            if (symbol2 != symbol) {
                jCMethodInvocation.args = jCMethodInvocation.args.append(this.makeNull());
                TreeInfo.setSymbol(jCMethodInvocation.meth, symbol2);
            }
            if ((classSymbol = (Symbol.ClassSymbol)symbol2.owner).isLocal()) {
                jCMethodInvocation.args = jCMethodInvocation.args.appendList(this.loadFreevars(jCMethodInvocation.pos(), this.freevars(classSymbol)));
            }
            if ((classSymbol.flags_field & 0x4000L) != 0L || classSymbol.getQualifiedName() == this.names.java_lang_Enum) {
                object = this.currentMethodDef.params;
                if (this.currentMethodSym.owner.hasOuterInstance()) {
                    object = ((List)object).tail;
                }
                jCMethodInvocation.args = jCMethodInvocation.args.prepend(this.make_at(jCMethodInvocation.pos()).Ident(((JCTree.JCVariableDecl)((List)object).tail.head).sym)).prepend(this.make.Ident(((JCTree.JCVariableDecl)((List)object).head).sym));
            }
            if (classSymbol.hasOuterInstance()) {
                if (jCMethodInvocation.meth.hasTag(JCTree.Tag.SELECT)) {
                    object = this.attr.makeNullCheck(this.translate(((JCTree.JCFieldAccess)jCMethodInvocation.meth).selected));
                    jCMethodInvocation.meth = this.make.Ident(symbol2);
                    ((JCTree.JCIdent)jCMethodInvocation.meth).name = name;
                } else {
                    object = classSymbol.isLocal() || name == this.names._this ? this.makeThis(jCMethodInvocation.meth.pos(), classSymbol.type.getEnclosingType().tsym) : this.makeOwnerThisN(jCMethodInvocation.meth.pos(), classSymbol, false);
                }
                jCMethodInvocation.args = jCMethodInvocation.args.prepend((JCTree.JCExpression)object);
            }
        } else {
            jCMethodInvocation.meth = this.translate(jCMethodInvocation.meth);
            if (jCMethodInvocation.meth.hasTag(JCTree.Tag.APPLY)) {
                JCTree.JCMethodInvocation jCMethodInvocation2 = (JCTree.JCMethodInvocation)jCMethodInvocation.meth;
                jCMethodInvocation2.args = jCMethodInvocation.args.prependList(jCMethodInvocation2.args);
                this.result = jCMethodInvocation2;
                return;
            }
        }
        this.result = jCMethodInvocation;
    }

    List<JCTree.JCExpression> boxArgs(List<Type> list, List<JCTree.JCExpression> list2, Type type) {
        Object object;
        List<JCTree.JCExpression> list3 = list2;
        if (list.isEmpty()) {
            return list3;
        }
        boolean bl = false;
        ListBuffer<Object> listBuffer = new ListBuffer<Object>();
        while (list.tail.nonEmpty()) {
            object = (JCTree.JCExpression)this.translate((JCTree)list3.head, (Type)list.head);
            bl |= object != list3.head;
            listBuffer.append(object);
            list3 = list3.tail;
            list = list.tail;
        }
        object = (Type)list.head;
        if (type != null) {
            JCTree.JCExpression jCExpression;
            bl = true;
            ListBuffer<JCTree.JCExpression> listBuffer2 = new ListBuffer<JCTree.JCExpression>();
            while (list3.nonEmpty()) {
                jCExpression = (JCTree.JCExpression)this.translate((JCTree)list3.head, type);
                listBuffer2.append(jCExpression);
                list3 = list3.tail;
            }
            jCExpression = this.make.NewArray(this.make.Type(type), List.nil(), listBuffer2.toList());
            ((JCTree.JCNewArray)jCExpression).type = new Type.ArrayType(type, this.syms.arrayClass);
            listBuffer.append(jCExpression);
        } else {
            if (list3.length() != 1) {
                throw new AssertionError(list3);
            }
            JCTree.JCExpression jCExpression = (JCTree.JCExpression)this.translate((JCTree)list3.head, (Type)object);
            boolean bl2 = jCExpression != list3.head;
            listBuffer.append(jCExpression);
            if (!(bl |= bl2)) {
                return list2;
            }
        }
        return listBuffer.toList();
    }

    <T extends JCTree> T boxIfNeeded(T object, Type type) {
        boolean bl = object.type.isPrimitive();
        if (bl == type.isPrimitive()) {
            return object;
        }
        if (bl) {
            Type type2 = this.types.unboxedType(type);
            if (!type2.hasTag(TypeTag.NONE)) {
                if (!this.types.isSubtype(object.type, type2)) {
                    object.type = type2.constType(object.type.constValue());
                }
                return (T)this.boxPrimitive((JCTree.JCExpression)object, type);
            }
            object = this.boxPrimitive((JCTree.JCExpression)object);
        } else {
            object = this.unbox((JCTree.JCExpression)object, type);
        }
        return object;
    }

    JCTree.JCExpression boxPrimitive(JCTree.JCExpression jCExpression) {
        return this.boxPrimitive(jCExpression, this.types.boxedClass((Type)jCExpression.type).type);
    }

    JCTree.JCExpression boxPrimitive(JCTree.JCExpression jCExpression, Type type) {
        this.make_at(jCExpression.pos());
        if (this.target.boxWithConstructors()) {
            Symbol.MethodSymbol methodSymbol = this.lookupConstructor(jCExpression.pos(), type, List.nil().prepend(jCExpression.type));
            return this.make.Create(methodSymbol, List.of(jCExpression));
        }
        Symbol.MethodSymbol methodSymbol = this.lookupMethod(jCExpression.pos(), this.names.valueOf, type, List.nil().prepend(jCExpression.type));
        return this.make.App(this.make.QualIdent(methodSymbol), List.of(jCExpression));
    }

    JCTree.JCExpression unbox(JCTree.JCExpression jCExpression, Type type) {
        Type type2 = this.types.unboxedType(jCExpression.type);
        if (type2.hasTag(TypeTag.NONE)) {
            type2 = type;
            if (!type2.isPrimitive()) {
                throw new AssertionError(type2);
            }
            this.make_at(jCExpression.pos());
            jCExpression = this.make.TypeCast(this.types.boxedClass((Type)type2).type, jCExpression);
        } else if (!this.types.isSubtype(type2, type)) {
            throw new AssertionError(jCExpression);
        }
        this.make_at(jCExpression.pos());
        Symbol.MethodSymbol methodSymbol = this.lookupMethod(jCExpression.pos(), type2.tsym.name.append(this.names.Value), jCExpression.type, List.nil());
        return this.make.App(this.make.Select(jCExpression, methodSymbol));
    }

    @Override
    public void visitParens(JCTree.JCParens jCParens) {
        JCTree.JCExpression jCExpression = this.translate(jCParens.expr);
        this.result = jCExpression == jCParens.expr ? jCParens : jCExpression;
    }

    @Override
    public void visitIndexed(JCTree.JCArrayAccess jCArrayAccess) {
        jCArrayAccess.indexed = this.translate(jCArrayAccess.indexed);
        jCArrayAccess.index = this.translate(jCArrayAccess.index, (Type)this.syms.intType);
        this.result = jCArrayAccess;
    }

    @Override
    public void visitAssign(JCTree.JCAssign jCAssign) {
        jCAssign.lhs = this.translate(jCAssign.lhs, (JCTree.JCExpression)jCAssign);
        jCAssign.rhs = this.translate(jCAssign.rhs, jCAssign.lhs.type);
        if (jCAssign.lhs.hasTag(JCTree.Tag.APPLY)) {
            JCTree.JCMethodInvocation jCMethodInvocation = (JCTree.JCMethodInvocation)jCAssign.lhs;
            jCMethodInvocation.args = List.of(jCAssign.rhs).prependList(jCMethodInvocation.args);
            this.result = jCMethodInvocation;
        } else {
            this.result = jCAssign;
        }
    }

    @Override
    public void visitAssignop(final JCTree.JCAssignOp jCAssignOp) {
        boolean bl;
        JCTree.JCExpression jCExpression = this.access(TreeInfo.skipParens(jCAssignOp.lhs));
        boolean bl2 = bl = !jCAssignOp.lhs.type.isPrimitive() && jCAssignOp.operator.type.getReturnType().isPrimitive();
        if (bl || jCExpression.hasTag(JCTree.Tag.APPLY)) {
            JCTree jCTree = this.abstractLval(jCAssignOp.lhs, new TreeBuilder(){

                @Override
                public JCTree build(JCTree jCTree) {
                    JCTree.Tag tag = jCAssignOp.getTag().noAssignOp();
                    Symbol symbol = Lower.this.rs.resolveBinaryOperator(jCAssignOp.pos(), tag, Lower.this.attrEnv, jCAssignOp.type, jCAssignOp.rhs.type);
                    JCTree.JCExpression jCExpression = (JCTree.JCExpression)jCTree;
                    if (jCExpression.type != jCAssignOp.type) {
                        jCExpression = Lower.this.make.TypeCast(jCAssignOp.type, jCExpression);
                    }
                    JCTree.JCBinary jCBinary = Lower.this.make.Binary(tag, jCExpression, jCAssignOp.rhs);
                    jCBinary.operator = symbol;
                    jCBinary.type = symbol.type.getReturnType();
                    JCTree.JCBinary jCBinary2 = bl ? Lower.this.make.TypeCast(Lower.this.types.unboxedType(jCAssignOp.type), (JCTree.JCExpression)jCBinary) : jCBinary;
                    return Lower.this.make.Assign((JCTree.JCExpression)jCTree, jCBinary2).setType(jCAssignOp.type);
                }
            });
            this.result = this.translate(jCTree);
            return;
        }
        jCAssignOp.lhs = this.translate(jCAssignOp.lhs, (JCTree.JCExpression)jCAssignOp);
        jCAssignOp.rhs = this.translate(jCAssignOp.rhs, (Type)jCAssignOp.operator.type.getParameterTypes().tail.head);
        if (jCAssignOp.lhs.hasTag(JCTree.Tag.APPLY)) {
            JCTree.JCMethodInvocation jCMethodInvocation = (JCTree.JCMethodInvocation)jCAssignOp.lhs;
            JCTree.JCExpression jCExpression2 = ((Symbol.OperatorSymbol)jCAssignOp.operator).opcode == 256 ? this.makeString(jCAssignOp.rhs) : jCAssignOp.rhs;
            jCMethodInvocation.args = List.of(jCExpression2).prependList(jCMethodInvocation.args);
            this.result = jCMethodInvocation;
        } else {
            this.result = jCAssignOp;
        }
    }

    JCTree lowerBoxedPostop(final JCTree.JCUnary jCUnary) {
        final boolean bl = TreeInfo.skipParens(jCUnary.arg).hasTag(JCTree.Tag.TYPECAST);
        return this.abstractLval(jCUnary.arg, new TreeBuilder(){

            @Override
            public JCTree build(final JCTree jCTree) {
                return Lower.this.abstractRval(jCTree, jCUnary.arg.type, new TreeBuilder(){

                    @Override
                    public JCTree build(JCTree jCTree3) {
                        JCTree.Tag tag = jCUnary.hasTag(JCTree.Tag.POSTINC) ? JCTree.Tag.PLUS_ASG : JCTree.Tag.MINUS_ASG;
                        JCTree jCTree2 = bl ? Lower.this.make.TypeCast(jCUnary.arg.type, (JCTree.JCExpression)jCTree) : jCTree;
                        JCTree.JCAssignOp jCAssignOp = Lower.this.makeAssignop(tag, jCTree2, Lower.this.make.Literal(1));
                        return Lower.this.makeComma(jCAssignOp, jCTree3);
                    }
                });
            }
        });
    }

    @Override
    public void visitUnary(JCTree.JCUnary jCUnary) {
        boolean bl = jCUnary.getTag().isIncOrDecUnaryOp();
        if (bl && !jCUnary.arg.type.isPrimitive()) {
            switch (jCUnary.getTag()) {
                case PREINC: 
                case PREDEC: {
                    JCTree.Tag tag = jCUnary.hasTag(JCTree.Tag.PREINC) ? JCTree.Tag.PLUS_ASG : JCTree.Tag.MINUS_ASG;
                    JCTree.JCAssignOp jCAssignOp = this.makeAssignop(tag, jCUnary.arg, this.make.Literal(1));
                    this.result = this.translate(jCAssignOp, jCUnary.type);
                    return;
                }
                case POSTINC: 
                case POSTDEC: {
                    this.result = this.translate(this.lowerBoxedPostop(jCUnary), jCUnary.type);
                    return;
                }
            }
            throw new AssertionError(jCUnary);
        }
        jCUnary.arg = this.boxIfNeeded(this.translate(jCUnary.arg, (JCTree.JCExpression)jCUnary), jCUnary.type);
        if (jCUnary.hasTag(JCTree.Tag.NOT) && jCUnary.arg.type.constValue() != null) {
            jCUnary.type = this.cfolder.fold1(257, jCUnary.arg.type);
        }
        this.result = bl && jCUnary.arg.hasTag(JCTree.Tag.APPLY) ? jCUnary.arg : jCUnary;
    }

    @Override
    public void visitBinary(JCTree.JCBinary jCBinary) {
        List<Type> list = jCBinary.operator.type.getParameterTypes();
        JCTree.JCExpression jCExpression = jCBinary.lhs = this.translate(jCBinary.lhs, (Type)list.head);
        switch (jCBinary.getTag()) {
            case OR: {
                if (jCExpression.type.isTrue()) {
                    this.result = jCExpression;
                    return;
                }
                if (!jCExpression.type.isFalse()) break;
                this.result = this.translate(jCBinary.rhs, (Type)list.tail.head);
                return;
            }
            case AND: {
                if (jCExpression.type.isFalse()) {
                    this.result = jCExpression;
                    return;
                }
                if (!jCExpression.type.isTrue()) break;
                this.result = this.translate(jCBinary.rhs, (Type)list.tail.head);
                return;
            }
        }
        jCBinary.rhs = this.translate(jCBinary.rhs, (Type)list.tail.head);
        this.result = jCBinary;
    }

    @Override
    public void visitIdent(JCTree.JCIdent jCIdent) {
        this.result = this.access(jCIdent.sym, jCIdent, this.enclOp, false);
    }

    @Override
    public void visitForeachLoop(JCTree.JCEnhancedForLoop jCEnhancedForLoop) {
        if (this.types.elemtype(jCEnhancedForLoop.expr.type) == null) {
            this.visitIterableForeachLoop(jCEnhancedForLoop);
        } else {
            this.visitArrayForeachLoop(jCEnhancedForLoop);
        }
    }

    private void visitArrayForeachLoop(JCTree.JCEnhancedForLoop jCEnhancedForLoop) {
        this.make_at(jCEnhancedForLoop.expr.pos());
        Symbol.VarSymbol varSymbol = new Symbol.VarSymbol(4096L, this.names.fromString("arr" + this.target.syntheticNameChar()), jCEnhancedForLoop.expr.type, this.currentMethodSym);
        JCTree.JCVariableDecl jCVariableDecl = this.make.VarDef(varSymbol, jCEnhancedForLoop.expr);
        Symbol.VarSymbol varSymbol2 = new Symbol.VarSymbol(4096L, this.names.fromString("len" + this.target.syntheticNameChar()), this.syms.intType, this.currentMethodSym);
        JCTree.JCVariableDecl jCVariableDecl2 = this.make.VarDef(varSymbol2, this.make.Select((JCTree.JCExpression)this.make.Ident(varSymbol), this.syms.lengthVar));
        Symbol.VarSymbol varSymbol3 = new Symbol.VarSymbol(4096L, this.names.fromString("i" + this.target.syntheticNameChar()), this.syms.intType, this.currentMethodSym);
        JCTree.JCVariableDecl jCVariableDecl3 = this.make.VarDef(varSymbol3, this.make.Literal(TypeTag.INT, 0));
        jCVariableDecl3.init.type = jCVariableDecl3.type = this.syms.intType.constType(0);
        List<JCTree.JCStatement> list = List.of(jCVariableDecl, jCVariableDecl2, jCVariableDecl3);
        JCTree.JCBinary jCBinary = this.makeBinary(JCTree.Tag.LT, this.make.Ident(varSymbol3), this.make.Ident(varSymbol2));
        JCTree.JCExpressionStatement jCExpressionStatement = this.make.Exec(this.makeUnary(JCTree.Tag.PREINC, this.make.Ident(varSymbol3)));
        Type type = this.types.elemtype(jCEnhancedForLoop.expr.type);
        JCTree.JCExpression jCExpression = this.make.Indexed(this.make.Ident(varSymbol), (JCTree.JCExpression)this.make.Ident(varSymbol3)).setType(type);
        JCTree.JCVariableDecl jCVariableDecl4 = (JCTree.JCVariableDecl)this.make.VarDef(jCEnhancedForLoop.var.mods, jCEnhancedForLoop.var.name, jCEnhancedForLoop.var.vartype, jCExpression).setType(jCEnhancedForLoop.var.type);
        jCVariableDecl4.sym = jCEnhancedForLoop.var.sym;
        JCTree.JCBlock jCBlock = this.make.Block(0L, List.of(jCVariableDecl4, jCEnhancedForLoop.body));
        this.result = this.translate(this.make.ForLoop(list, jCBinary, List.of(jCExpressionStatement), jCBlock));
        this.patchTargets(jCBlock, jCEnhancedForLoop, this.result);
    }

    private void patchTargets(JCTree jCTree, final JCTree jCTree2, final JCTree jCTree3) {
        class Patcher
        extends TreeScanner {
            Patcher() {
            }

            @Override
            public void visitBreak(JCTree.JCBreak jCBreak) {
                if (jCBreak.target == jCTree2) {
                    jCBreak.target = jCTree3;
                }
            }

            @Override
            public void visitContinue(JCTree.JCContinue jCContinue) {
                if (jCContinue.target == jCTree2) {
                    jCContinue.target = jCTree3;
                }
            }

            @Override
            public void visitClassDef(JCTree.JCClassDecl jCClassDecl) {
            }
        }
        new Patcher().scan(jCTree);
    }

    private void visitIterableForeachLoop(JCTree.JCEnhancedForLoop jCEnhancedForLoop) {
        this.make_at(jCEnhancedForLoop.expr.pos());
        Type type = this.syms.objectType;
        Type type2 = this.types.asSuper(this.types.cvarUpperBound(jCEnhancedForLoop.expr.type), this.syms.iterableType.tsym);
        if (type2.getTypeArguments().nonEmpty()) {
            type = this.types.erasure((Type)type2.getTypeArguments().head);
        }
        Type type3 = jCEnhancedForLoop.expr.type;
        while (type3.hasTag(TypeTag.TYPEVAR)) {
            type3 = type3.getUpperBound();
        }
        jCEnhancedForLoop.expr.type = this.types.erasure(type3);
        if (type3.isCompound()) {
            jCEnhancedForLoop.expr = this.make.TypeCast(this.types.erasure(type2), jCEnhancedForLoop.expr);
        }
        Symbol.MethodSymbol methodSymbol = this.lookupMethod(jCEnhancedForLoop.expr.pos(), this.names.iterator, type3, List.nil());
        Symbol.VarSymbol varSymbol = new Symbol.VarSymbol(4096L, this.names.fromString("i" + this.target.syntheticNameChar()), this.types.erasure(this.types.asSuper(methodSymbol.type.getReturnType(), this.syms.iteratorType.tsym)), this.currentMethodSym);
        JCTree.JCVariableDecl jCVariableDecl = this.make.VarDef(varSymbol, this.make.App(this.make.Select(jCEnhancedForLoop.expr, methodSymbol).setType(this.types.erasure(methodSymbol.type))));
        Symbol.MethodSymbol methodSymbol2 = this.lookupMethod(jCEnhancedForLoop.expr.pos(), this.names.hasNext, varSymbol.type, List.nil());
        JCTree.JCMethodInvocation jCMethodInvocation = this.make.App(this.make.Select((JCTree.JCExpression)this.make.Ident(varSymbol), methodSymbol2));
        Symbol.MethodSymbol methodSymbol3 = this.lookupMethod(jCEnhancedForLoop.expr.pos(), this.names.next, varSymbol.type, List.nil());
        JCTree.JCExpression jCExpression = this.make.App(this.make.Select((JCTree.JCExpression)this.make.Ident(varSymbol), methodSymbol3));
        jCExpression = jCEnhancedForLoop.var.type.isPrimitive() ? this.make.TypeCast(this.types.cvarUpperBound(type), jCExpression) : this.make.TypeCast(jCEnhancedForLoop.var.type, jCExpression);
        JCTree.JCVariableDecl jCVariableDecl2 = (JCTree.JCVariableDecl)this.make.VarDef(jCEnhancedForLoop.var.mods, jCEnhancedForLoop.var.name, jCEnhancedForLoop.var.vartype, jCExpression).setType(jCEnhancedForLoop.var.type);
        jCVariableDecl2.sym = jCEnhancedForLoop.var.sym;
        JCTree.JCBlock jCBlock = this.make.Block(0L, List.of(jCVariableDecl2, jCEnhancedForLoop.body));
        jCBlock.endpos = TreeInfo.endPos(jCEnhancedForLoop.body);
        this.result = this.translate(this.make.ForLoop(List.of(jCVariableDecl), jCMethodInvocation, List.nil(), jCBlock));
        this.patchTargets(jCBlock, jCEnhancedForLoop, this.result);
    }

    @Override
    public void visitVarDef(JCTree.JCVariableDecl jCVariableDecl) {
        Symbol.MethodSymbol methodSymbol = this.currentMethodSym;
        jCVariableDecl.mods = this.translate(jCVariableDecl.mods);
        jCVariableDecl.vartype = this.translate(jCVariableDecl.vartype);
        if (this.currentMethodSym == null) {
            this.currentMethodSym = new Symbol.MethodSymbol(jCVariableDecl.mods.flags & 8L | 0x100000L, this.names.empty, null, this.currentClass);
        }
        if (jCVariableDecl.init != null) {
            jCVariableDecl.init = this.translate(jCVariableDecl.init, jCVariableDecl.type);
        }
        this.result = jCVariableDecl;
        this.currentMethodSym = methodSymbol;
    }

    @Override
    public void visitBlock(JCTree.JCBlock jCBlock) {
        Symbol.MethodSymbol methodSymbol = this.currentMethodSym;
        if (this.currentMethodSym == null) {
            this.currentMethodSym = new Symbol.MethodSymbol(jCBlock.flags | 0x100000L, this.names.empty, null, this.currentClass);
        }
        super.visitBlock(jCBlock);
        this.currentMethodSym = methodSymbol;
    }

    @Override
    public void visitDoLoop(JCTree.JCDoWhileLoop jCDoWhileLoop) {
        jCDoWhileLoop.body = this.translate(jCDoWhileLoop.body);
        jCDoWhileLoop.cond = this.translate(jCDoWhileLoop.cond, (Type)this.syms.booleanType);
        this.result = jCDoWhileLoop;
    }

    @Override
    public void visitWhileLoop(JCTree.JCWhileLoop jCWhileLoop) {
        jCWhileLoop.cond = this.translate(jCWhileLoop.cond, (Type)this.syms.booleanType);
        jCWhileLoop.body = this.translate(jCWhileLoop.body);
        this.result = jCWhileLoop;
    }

    @Override
    public void visitForLoop(JCTree.JCForLoop jCForLoop) {
        jCForLoop.init = this.translate((JCTree)((Object)jCForLoop.init));
        if (jCForLoop.cond != null) {
            jCForLoop.cond = this.translate(jCForLoop.cond, (Type)this.syms.booleanType);
        }
        jCForLoop.step = this.translate((JCTree)((Object)jCForLoop.step));
        jCForLoop.body = this.translate(jCForLoop.body);
        this.result = jCForLoop;
    }

    @Override
    public void visitReturn(JCTree.JCReturn jCReturn) {
        if (jCReturn.expr != null) {
            jCReturn.expr = this.translate(jCReturn.expr, this.types.erasure(this.currentMethodDef.restype.type));
        }
        this.result = jCReturn;
    }

    @Override
    public void visitSwitch(JCTree.JCSwitch jCSwitch) {
        boolean bl;
        Type type = this.types.supertype(jCSwitch.selector.type);
        boolean bl2 = type != null && (jCSwitch.selector.type.tsym.flags() & 0x4000L) != 0L;
        boolean bl3 = bl = type != null && this.types.isSameType(jCSwitch.selector.type, this.syms.stringType);
        Type type2 = bl2 ? jCSwitch.selector.type : (bl ? this.syms.stringType : this.syms.intType);
        jCSwitch.selector = this.translate(jCSwitch.selector, type2);
        jCSwitch.cases = this.translateCases(jCSwitch.cases);
        this.result = bl2 ? this.visitEnumSwitch(jCSwitch) : (bl ? this.visitStringSwitch(jCSwitch) : jCSwitch);
    }

    public JCTree visitEnumSwitch(JCTree.JCSwitch jCSwitch) {
        Symbol.TypeSymbol typeSymbol = jCSwitch.selector.type.tsym;
        EnumMapping enumMapping = this.mapForEnum(jCSwitch.pos(), typeSymbol);
        this.make_at(jCSwitch.pos());
        Symbol.MethodSymbol methodSymbol = this.lookupMethod(jCSwitch.pos(), this.names.ordinal, jCSwitch.selector.type, List.nil());
        JCTree.JCArrayAccess jCArrayAccess = this.make.Indexed(enumMapping.mapVar, (JCTree.JCExpression)this.make.App(this.make.Select(jCSwitch.selector, methodSymbol)));
        ListBuffer<JCTree.JCCase> listBuffer = new ListBuffer<JCTree.JCCase>();
        for (JCTree.JCCase jCCase : jCSwitch.cases) {
            if (jCCase.pat != null) {
                Symbol.VarSymbol varSymbol = (Symbol.VarSymbol)TreeInfo.symbol(jCCase.pat);
                JCTree.JCLiteral jCLiteral = enumMapping.forConstant(varSymbol);
                listBuffer.append(this.make.Case(jCLiteral, jCCase.stats));
                continue;
            }
            listBuffer.append(jCCase);
        }
        JCTree.JCSwitch jCSwitch2 = this.make.Switch(jCArrayAccess, listBuffer.toList());
        this.patchTargets(jCSwitch2, jCSwitch, jCSwitch2);
        return jCSwitch2;
    }

    public JCTree visitStringSwitch(JCTree.JCSwitch jCSwitch) {
        Object object;
        ListBuffer<JCTree.JCCase> listBuffer;
        Object object2;
        Object object3;
        JCTree jCTree;
        Object object422;
        java.util.List list = jCSwitch.getCases();
        int n = ((List)list).size();
        if (n == 0) {
            return this.make.at(jCSwitch.pos()).Exec(this.attr.makeNullCheck(jCSwitch.getExpression()));
        }
        ListBuffer<JCTree> listBuffer2 = new ListBuffer<JCTree>();
        LinkedHashMap<String, Integer> linkedHashMap = new LinkedHashMap<String, Integer>(n + 1, 1.0f);
        LinkedHashMap<Integer, LinkedHashSet<String>> linkedHashMap2 = new LinkedHashMap<Integer, LinkedHashSet<String>>(n + 1, 1.0f);
        int n2 = 0;
        for (Object object422 : list) {
            jCTree = ((JCTree.JCCase)object422).getExpression();
            if (jCTree != null) {
                object3 = (String)jCTree.type.constValue();
                object2 = linkedHashMap.put((String)object3, n2);
                Assert.checkNull(object2);
                int n3 = ((String)object3).hashCode();
                listBuffer = (LinkedHashSet<String>)linkedHashMap2.get(n3);
                if (listBuffer == null) {
                    listBuffer = new LinkedHashSet<String>(1, 1.0f);
                    listBuffer.add(object3);
                    linkedHashMap2.put(n3, (LinkedHashSet<String>)((Object)listBuffer));
                } else {
                    boolean bl = listBuffer.add(object3);
                    Assert.check(bl);
                }
            }
            ++n2;
        }
        Symbol.VarSymbol varSymbol = new Symbol.VarSymbol(4112L, this.names.fromString("s" + jCSwitch.pos + this.target.syntheticNameChar()), this.syms.stringType, this.currentMethodSym);
        listBuffer2.append(this.make.at(jCSwitch.pos()).VarDef(varSymbol, jCSwitch.getExpression()).setType(varSymbol.type));
        object422 = new Symbol.VarSymbol(4096L, this.names.fromString("tmp" + jCSwitch.pos + this.target.syntheticNameChar()), this.syms.intType, this.currentMethodSym);
        jCTree = (JCTree.JCVariableDecl)this.make.VarDef((Symbol.VarSymbol)object422, this.make.Literal(TypeTag.INT, -1)).setType(((Symbol.VarSymbol)object422).type);
        ((JCTree.JCVariableDecl)jCTree).init.type = ((Symbol.VarSymbol)object422).type = this.syms.intType;
        listBuffer2.append(jCTree);
        object3 = new ListBuffer();
        object2 = this.makeCall(this.make.Ident(varSymbol), this.names.hashCode, List.nil()).setType(this.syms.intType);
        JCTree.JCSwitch jCSwitch2 = this.make.Switch((JCTree.JCExpression)object2, ((ListBuffer)object3).toList());
        for (Map.Entry entry : linkedHashMap2.entrySet()) {
            Object object5;
            int n4 = (Integer)entry.getKey();
            Object object6 = (Set)entry.getValue();
            Assert.check(object6.size() >= 1);
            JCTree.JCIf jCIf = null;
            object = object6.iterator();
            while (object.hasNext()) {
                object5 = (String)object.next();
                JCTree.JCMethodInvocation jCMethodInvocation = this.makeCall(this.make.Ident(varSymbol), this.names.equals, List.of(this.make.Literal(object5)));
                jCIf = this.make.If(jCMethodInvocation, this.make.Exec(this.make.Assign(this.make.Ident((Symbol)object422), this.make.Literal(linkedHashMap.get(object5))).setType(((Symbol.VarSymbol)object422).type)), jCIf);
            }
            object = new ListBuffer();
            object5 = this.make.Break(null);
            ((JCTree.JCBreak)object5).target = jCSwitch2;
            ((ListBuffer)object).append(jCIf).append(object5);
            ((ListBuffer)object3).append(this.make.Case(this.make.Literal(n4), ((ListBuffer)object).toList()));
        }
        jCSwitch2.cases = ((ListBuffer)object3).toList();
        listBuffer2.append(jCSwitch2);
        listBuffer = new ListBuffer<JCTree.JCCase>();
        JCTree.JCSwitch jCSwitch3 = this.make.Switch(this.make.Ident((Symbol)object422), listBuffer.toList());
        for (Object object6 : list) {
            this.patchTargets((JCTree)object6, jCSwitch, jCSwitch3);
            boolean bl = ((JCTree.JCCase)object6).getExpression() == null;
            object = bl ? null : this.make.Literal(linkedHashMap.get((String)TreeInfo.skipParens((JCTree.JCExpression)((JCTree.JCCase)object6).getExpression()).type.constValue()));
            listBuffer.append(this.make.Case((JCTree.JCExpression)object, (List<JCTree.JCStatement>)((JCTree.JCCase)object6).getStatements()));
        }
        jCSwitch3.cases = listBuffer.toList();
        listBuffer2.append(jCSwitch3);
        return this.make.Block(0L, listBuffer2.toList());
    }

    @Override
    public void visitNewArray(JCTree.JCNewArray jCNewArray) {
        jCNewArray.elemtype = this.translate(jCNewArray.elemtype);
        List<JCTree.JCExpression> list = jCNewArray.dims;
        while (list.tail != null) {
            if (list.head != null) {
                list.head = this.translate((JCTree)list.head, (Type)this.syms.intType);
            }
            list = list.tail;
        }
        jCNewArray.elems = this.translate(jCNewArray.elems, this.types.elemtype(jCNewArray.type));
        this.result = jCNewArray;
    }

    @Override
    public void visitSelect(JCTree.JCFieldAccess jCFieldAccess) {
        boolean bl = jCFieldAccess.selected.hasTag(JCTree.Tag.SELECT) && TreeInfo.name(jCFieldAccess.selected) == this.names._super && !this.types.isDirectSuperInterface(((JCTree.JCFieldAccess)jCFieldAccess.selected).selected.type.tsym, this.currentClass);
        jCFieldAccess.selected = this.translate(jCFieldAccess.selected);
        if (jCFieldAccess.name == this.names._class) {
            this.result = this.classOf(jCFieldAccess.selected);
        } else if (jCFieldAccess.name == this.names._super && this.types.isDirectSuperInterface(jCFieldAccess.selected.type.tsym, this.currentClass)) {
            Symbol.TypeSymbol typeSymbol = jCFieldAccess.selected.type.tsym;
            Assert.checkNonNull(this.types.asSuper(this.currentClass.type, typeSymbol));
            this.result = jCFieldAccess;
        } else {
            this.result = jCFieldAccess.name == this.names._this || jCFieldAccess.name == this.names._super ? this.makeThis(jCFieldAccess.pos(), jCFieldAccess.selected.type.tsym) : this.access(jCFieldAccess.sym, jCFieldAccess, this.enclOp, bl);
        }
    }

    @Override
    public void visitLetExpr(JCTree.LetExpr letExpr) {
        letExpr.defs = this.translateVarDefs(letExpr.defs);
        letExpr.expr = this.translate(letExpr.expr, letExpr.type);
        this.result = letExpr;
    }

    @Override
    public void visitAnnotation(JCTree.JCAnnotation jCAnnotation) {
        this.result = jCAnnotation;
    }

    @Override
    public void visitTry(JCTree.JCTry jCTry) {
        boolean bl;
        if (jCTry.resources.nonEmpty()) {
            this.result = this.makeTwrTry(jCTry);
            return;
        }
        boolean bl2 = ((List)jCTry.body.getStatements()).nonEmpty();
        boolean bl3 = jCTry.catchers.nonEmpty();
        boolean bl4 = bl = jCTry.finalizer != null && ((List)jCTry.finalizer.getStatements()).nonEmpty();
        if (!bl3 && !bl) {
            this.result = this.translate(jCTry.body);
            return;
        }
        if (!bl2) {
            this.result = bl ? this.translate(jCTry.finalizer) : this.translate(jCTry.body);
            return;
        }
        super.visitTry(jCTry);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public List<JCTree> translateTopLevelClass(Env<AttrContext> env, JCTree jCTree, TreeMaker treeMaker) {
        ListBuffer<JCTree> listBuffer = null;
        try {
            this.attrEnv = env;
            this.make = treeMaker;
            this.endPosTable = env.toplevel.endPositions;
            this.currentClass = null;
            this.currentMethodDef = null;
            this.outermostClassDef = jCTree.hasTag(JCTree.Tag.CLASSDEF) ? (JCTree.JCClassDecl)jCTree : null;
            this.outermostMemberDef = null;
            this.translated = new ListBuffer();
            this.classdefs = new HashMap<Symbol.ClassSymbol, JCTree.JCClassDecl>();
            this.actualSymbols = new HashMap<Symbol, Symbol>();
            this.freevarCache = new HashMap<Symbol.ClassSymbol, List<Symbol.VarSymbol>>();
            this.proxies = new Scope(this.syms.noSymbol);
            this.twrVars = new Scope(this.syms.noSymbol);
            this.outerThisStack = List.nil();
            this.accessNums = new HashMap<Symbol, Integer>();
            this.accessSyms = new HashMap<Symbol, Symbol.MethodSymbol[]>();
            this.accessConstrs = new HashMap<Symbol, Symbol.MethodSymbol>();
            this.accessConstrTags = List.nil();
            this.accessed = new ListBuffer();
            this.translate(jCTree, (JCTree.JCExpression)null);
            List list = this.accessed.toList();
            while (list.nonEmpty()) {
                this.makeAccessible((Symbol)list.head);
                list = list.tail;
            }
            for (EnumMapping enumMapping : this.enumSwitchMap.values()) {
                enumMapping.translate();
            }
            this.checkConflicts(this.translated.toList());
            this.checkAccessConstructorTags();
            listBuffer = this.translated;
        } finally {
            this.attrEnv = null;
            this.make = null;
            this.endPosTable = null;
            this.currentClass = null;
            this.currentMethodDef = null;
            this.outermostClassDef = null;
            this.outermostMemberDef = null;
            this.translated = null;
            this.classdefs = null;
            this.actualSymbols = null;
            this.freevarCache = null;
            this.proxies = null;
            this.outerThisStack = null;
            this.accessNums = null;
            this.accessSyms = null;
            this.accessConstrs = null;
            this.accessConstrTags = null;
            this.accessed = null;
            this.enumSwitchMap.clear();
            this.assertionsDisabledClassCache = null;
        }
        return listBuffer.toList();
    }

    abstract class BasicFreeVarCollector
    extends TreeScanner {
        BasicFreeVarCollector() {
        }

        abstract void addFreeVars(Symbol.ClassSymbol var1);

        @Override
        public void visitIdent(JCTree.JCIdent jCIdent) {
            this.visitSymbol(jCIdent.sym);
        }

        abstract void visitSymbol(Symbol var1);

        @Override
        public void visitNewClass(JCTree.JCNewClass jCNewClass) {
            Symbol.ClassSymbol classSymbol = (Symbol.ClassSymbol)jCNewClass.constructor.owner;
            this.addFreeVars(classSymbol);
            super.visitNewClass(jCNewClass);
        }

        @Override
        public void visitApply(JCTree.JCMethodInvocation jCMethodInvocation) {
            if (TreeInfo.name(jCMethodInvocation.meth) == ((Lower)Lower.this).names._super) {
                this.addFreeVars((Symbol.ClassSymbol)TreeInfo.symbol((JCTree)jCMethodInvocation.meth).owner);
            }
            super.visitApply(jCMethodInvocation);
        }
    }

    class ClassMap
    extends TreeScanner {
        ClassMap() {
        }

        @Override
        public void visitClassDef(JCTree.JCClassDecl jCClassDecl) {
            Lower.this.classdefs.put(jCClassDecl.sym, jCClassDecl);
            super.visitClassDef(jCClassDecl);
        }
    }

    class EnumMapping {
        JCDiagnostic.DiagnosticPosition pos = null;
        int next = 1;
        final Symbol.TypeSymbol forEnum;
        final Symbol.VarSymbol mapVar;
        final Map<Symbol.VarSymbol, Integer> values;

        EnumMapping(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol.TypeSymbol typeSymbol) {
            this.forEnum = typeSymbol;
            this.values = new LinkedHashMap<Symbol.VarSymbol, Integer>();
            this.pos = diagnosticPosition;
            Name name = Lower.this.names.fromString(Lower.this.target.syntheticNameChar() + "SwitchMap" + Lower.this.target.syntheticNameChar() + Lower.this.writer.xClassName(typeSymbol.type).toString().replace('/', '.').replace('.', Lower.this.target.syntheticNameChar()));
            Symbol.ClassSymbol classSymbol = Lower.this.outerCacheClass();
            this.mapVar = new Symbol.VarSymbol(4120L, name, new Type.ArrayType(((Lower)Lower.this).syms.intType, ((Lower)Lower.this).syms.arrayClass), classSymbol);
            Lower.this.enterSynthetic(diagnosticPosition, this.mapVar, classSymbol.members());
        }

        JCTree.JCLiteral forConstant(Symbol.VarSymbol varSymbol) {
            Integer n = this.values.get(varSymbol);
            if (n == null) {
                n = this.next++;
                this.values.put(varSymbol, n);
            }
            return Lower.this.make.Literal(n);
        }

        void translate() {
            Lower.this.make.at(this.pos.getStartPosition());
            JCTree.JCClassDecl jCClassDecl = Lower.this.classDef((Symbol.ClassSymbol)this.mapVar.owner);
            Symbol.MethodSymbol methodSymbol = Lower.this.lookupMethod(this.pos, ((Lower)Lower.this).names.values, this.forEnum.type, List.nil());
            JCTree.JCExpression jCExpression = Lower.this.make.Select((JCTree.JCExpression)Lower.this.make.App(Lower.this.make.QualIdent(methodSymbol)), ((Lower)Lower.this).syms.lengthVar);
            JCTree.JCExpression jCExpression2 = Lower.this.make.NewArray(Lower.this.make.Type(((Lower)Lower.this).syms.intType), List.of(jCExpression), null).setType(new Type.ArrayType(((Lower)Lower.this).syms.intType, ((Lower)Lower.this).syms.arrayClass));
            ListBuffer<JCTree.JCTry> listBuffer = new ListBuffer<JCTree.JCTry>();
            Symbol.MethodSymbol methodSymbol2 = Lower.this.lookupMethod(this.pos, ((Lower)Lower.this).names.ordinal, this.forEnum.type, List.nil());
            List<JCTree.JCCatch> list = List.nil().prepend(Lower.this.make.Catch(Lower.this.make.VarDef(new Symbol.VarSymbol(0x200000000L, ((Lower)Lower.this).names.ex, ((Lower)Lower.this).syms.noSuchFieldErrorType, ((Lower)Lower.this).syms.noSymbol), null), Lower.this.make.Block(0L, List.nil())));
            for (Map.Entry<Symbol.VarSymbol, Integer> entry : this.values.entrySet()) {
                Symbol.VarSymbol varSymbol = entry.getKey();
                Integer n = entry.getValue();
                JCTree.JCExpression jCExpression3 = Lower.this.make.Assign(Lower.this.make.Indexed(this.mapVar, (JCTree.JCExpression)Lower.this.make.App(Lower.this.make.Select(Lower.this.make.QualIdent(varSymbol), methodSymbol2))), Lower.this.make.Literal(n)).setType(((Lower)Lower.this).syms.intType);
                JCTree.JCExpressionStatement jCExpressionStatement = Lower.this.make.Exec(jCExpression3);
                JCTree.JCTry jCTry = Lower.this.make.Try(Lower.this.make.Block(0L, List.of(jCExpressionStatement)), list, null);
                listBuffer.append(jCTry);
            }
            jCClassDecl.defs = jCClassDecl.defs.prepend(Lower.this.make.Block(8L, listBuffer.toList())).prepend(Lower.this.make.VarDef(this.mapVar, jCExpression2));
        }
    }

    class FreeVarCollector
    extends BasicFreeVarCollector {
        Symbol owner;
        Symbol.ClassSymbol clazz;
        List<Symbol.VarSymbol> fvs;

        FreeVarCollector(Symbol.ClassSymbol classSymbol) {
            this.clazz = classSymbol;
            this.owner = classSymbol.owner;
            this.fvs = List.nil();
        }

        private void addFreeVar(Symbol.VarSymbol varSymbol) {
            List<Symbol.VarSymbol> list = this.fvs;
            while (list.nonEmpty()) {
                if (list.head == varSymbol) {
                    return;
                }
                list = list.tail;
            }
            this.fvs = this.fvs.prepend(varSymbol);
        }

        @Override
        void addFreeVars(Symbol.ClassSymbol classSymbol) {
            List<Symbol.VarSymbol> list = Lower.this.freevarCache.get(classSymbol);
            if (list != null) {
                List<Symbol.VarSymbol> list2 = list;
                while (list2.nonEmpty()) {
                    this.addFreeVar((Symbol.VarSymbol)list2.head);
                    list2 = list2.tail;
                }
            }
        }

        @Override
        void visitSymbol(Symbol symbol) {
            Symbol symbol2 = symbol;
            if (symbol2.kind == 4 || symbol2.kind == 16) {
                while (symbol2 != null && symbol2.owner != this.owner) {
                    symbol2 = Lower.this.proxies.lookup((Name)Lower.this.proxyName((Name)symbol2.name)).sym;
                }
                if (symbol2 != null && symbol2.owner == this.owner) {
                    Symbol.VarSymbol varSymbol = (Symbol.VarSymbol)symbol2;
                    if (varSymbol.getConstValue() == null) {
                        this.addFreeVar(varSymbol);
                    }
                } else if (Lower.this.outerThisStack.head != null && Lower.this.outerThisStack.head != symbol) {
                    this.visitSymbol((Symbol)Lower.this.outerThisStack.head);
                }
            }
        }

        @Override
        public void visitNewClass(JCTree.JCNewClass jCNewClass) {
            Symbol.ClassSymbol classSymbol = (Symbol.ClassSymbol)jCNewClass.constructor.owner;
            if (jCNewClass.encl == null && classSymbol.hasOuterInstance() && Lower.this.outerThisStack.head != null) {
                this.visitSymbol((Symbol)Lower.this.outerThisStack.head);
            }
            super.visitNewClass(jCNewClass);
        }

        @Override
        public void visitSelect(JCTree.JCFieldAccess jCFieldAccess) {
            if ((jCFieldAccess.name == ((Lower)Lower.this).names._this || jCFieldAccess.name == ((Lower)Lower.this).names._super) && jCFieldAccess.selected.type.tsym != this.clazz && Lower.this.outerThisStack.head != null) {
                this.visitSymbol((Symbol)Lower.this.outerThisStack.head);
            }
            super.visitSelect(jCFieldAccess);
        }

        @Override
        public void visitApply(JCTree.JCMethodInvocation jCMethodInvocation) {
            if (TreeInfo.name(jCMethodInvocation.meth) == ((Lower)Lower.this).names._super) {
                Symbol symbol = TreeInfo.symbol(jCMethodInvocation.meth);
                Symbol.ClassSymbol classSymbol = (Symbol.ClassSymbol)symbol.owner;
                if (classSymbol.hasOuterInstance() && !jCMethodInvocation.meth.hasTag(JCTree.Tag.SELECT) && Lower.this.outerThisStack.head != null) {
                    this.visitSymbol((Symbol)Lower.this.outerThisStack.head);
                }
            }
            super.visitApply(jCMethodInvocation);
        }
    }

    static interface TreeBuilder {
        public JCTree build(JCTree var1);
    }
}

