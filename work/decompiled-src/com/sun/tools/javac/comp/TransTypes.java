/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.comp;

import com.sun.tools.javac.code.Scope;
import com.sun.tools.javac.code.Source;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.code.Symtab;
import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.code.TypeTag;
import com.sun.tools.javac.code.Types;
import com.sun.tools.javac.comp.AttrContext;
import com.sun.tools.javac.comp.CompileStates;
import com.sun.tools.javac.comp.Enter;
import com.sun.tools.javac.comp.Env;
import com.sun.tools.javac.comp.Resolve;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.tree.TreeInfo;
import com.sun.tools.javac.tree.TreeMaker;
import com.sun.tools.javac.tree.TreeTranslator;
import com.sun.tools.javac.util.Assert;
import com.sun.tools.javac.util.Context;
import com.sun.tools.javac.util.Filter;
import com.sun.tools.javac.util.JCDiagnostic;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.ListBuffer;
import com.sun.tools.javac.util.Log;
import com.sun.tools.javac.util.Names;
import java.util.HashMap;
import java.util.Map;

public class TransTypes
extends TreeTranslator {
    protected static final Context.Key<TransTypes> transTypesKey = new Context.Key();
    private Names names;
    private Log log;
    private Symtab syms;
    private TreeMaker make;
    private Enter enter;
    private boolean allowEnums;
    private boolean allowInterfaceBridges;
    private Types types;
    private final Resolve resolve;
    private final boolean addBridges;
    private final CompileStates compileStates;
    Map<Symbol.MethodSymbol, Symbol.MethodSymbol> overridden;
    private Filter<Symbol> overrideBridgeFilter = new Filter<Symbol>(){

        @Override
        public boolean accepts(Symbol symbol) {
            return (symbol.flags() & 0x10000001000L) != 4096L;
        }
    };
    private Type pt;
    JCTree currentMethod = null;
    private Env<AttrContext> env;
    private static final String statePreviousToFlowAssertMsg = "The current compile state [%s] of class %s is previous to FLOW";

    public static TransTypes instance(Context context) {
        TransTypes transTypes = context.get(transTypesKey);
        if (transTypes == null) {
            transTypes = new TransTypes(context);
        }
        return transTypes;
    }

    protected TransTypes(Context context) {
        context.put(transTypesKey, this);
        this.compileStates = CompileStates.instance(context);
        this.names = Names.instance(context);
        this.log = Log.instance(context);
        this.syms = Symtab.instance(context);
        this.enter = Enter.instance(context);
        this.overridden = new HashMap<Symbol.MethodSymbol, Symbol.MethodSymbol>();
        Source source2 = Source.instance(context);
        this.allowEnums = source2.allowEnums();
        this.addBridges = source2.addBridges();
        this.allowInterfaceBridges = source2.allowDefaultMethods();
        this.types = Types.instance(context);
        this.make = TreeMaker.instance(context);
        this.resolve = Resolve.instance(context);
    }

    JCTree.JCExpression cast(JCTree.JCExpression jCExpression, Type type) {
        int n = this.make.pos;
        this.make.at(jCExpression.pos);
        if (!this.types.isSameType(jCExpression.type, type)) {
            if (!this.resolve.isAccessible(this.env, type.tsym)) {
                this.resolve.logAccessErrorInternal(this.env, jCExpression, type);
            }
            jCExpression = this.make.TypeCast(this.make.Type(type), jCExpression).setType(type);
        }
        this.make.pos = n;
        return jCExpression;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public JCTree.JCExpression coerce(Env<AttrContext> env, JCTree.JCExpression jCExpression, Type type) {
        Env<AttrContext> env2 = this.env;
        try {
            this.env = env;
            JCTree.JCExpression jCExpression2 = this.coerce(jCExpression, type);
            return jCExpression2;
        } finally {
            this.env = env2;
        }
    }

    JCTree.JCExpression coerce(JCTree.JCExpression jCExpression, Type type) {
        Type type2 = type.baseType();
        if (jCExpression.type.isPrimitive() == type.isPrimitive()) {
            return this.types.isAssignable(jCExpression.type, type2, this.types.noWarnings) ? jCExpression : this.cast(jCExpression, type2);
        }
        return jCExpression;
    }

    JCTree.JCExpression retype(JCTree.JCExpression jCExpression, Type type, Type type2) {
        if (!type.isPrimitive()) {
            if (type2 != null && type2.isPrimitive()) {
                type2 = this.erasure(jCExpression.type);
            }
            jCExpression.type = type;
            if (type2 != null) {
                return this.coerce(jCExpression, type2);
            }
        }
        return jCExpression;
    }

    <T extends JCTree> List<T> translateArgs(List<T> list, List<Type> list2, Type type) {
        if (list2.isEmpty()) {
            return list;
        }
        List<Object> list3 = list;
        while (list2.tail.nonEmpty()) {
            list3.head = this.translate((JCTree)list3.head, (Type)list2.head);
            list3 = list3.tail;
            list2 = list2.tail;
        }
        Type type2 = (Type)list2.head;
        Assert.check(type != null || list3.length() == 1);
        if (type != null) {
            while (list3.nonEmpty()) {
                list3.head = this.translate((JCTree)list3.head, type);
                list3 = list3.tail;
            }
        } else {
            list3.head = this.translate((JCTree)list3.head, type2);
        }
        return list;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public <T extends JCTree> List<T> translateArgs(List<T> list, List<Type> list2, Type type, Env<AttrContext> env) {
        Env<AttrContext> env2 = this.env;
        try {
            this.env = env;
            List<T> list3 = this.translateArgs(list, list2, type);
            return list3;
        } finally {
            this.env = env2;
        }
    }

    void addBridge(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol.MethodSymbol methodSymbol, Symbol.MethodSymbol methodSymbol2, Symbol.ClassSymbol classSymbol, boolean bl, ListBuffer<JCTree> listBuffer) {
        this.make.at(diagnosticPosition);
        Type type = this.types.memberType(classSymbol.type, methodSymbol);
        Type type2 = this.erasure(type);
        Type type3 = methodSymbol.erasure(this.types);
        long l = methodSymbol2.flags() & 7L | 0x1000L | 0x80000000L | (classSymbol.isInterface() ? 0x80000000000L : 0L);
        if (bl) {
            l |= 0x2000000000L;
        }
        Symbol.MethodSymbol methodSymbol3 = new Symbol.MethodSymbol(l, methodSymbol.name, type3, classSymbol);
        methodSymbol3.params = this.createBridgeParams(methodSymbol2, methodSymbol3, type3);
        methodSymbol3.setAttributes(methodSymbol2);
        if (!bl) {
            JCTree.JCMethodDecl jCMethodDecl = this.make.MethodDef(methodSymbol3, null);
            JCTree.JCExpression jCExpression = methodSymbol2.owner == classSymbol ? this.make.This(classSymbol.erasure(this.types)) : this.make.Super(this.types.supertype((Type)classSymbol.type).tsym.erasure(this.types), classSymbol);
            Type type4 = this.erasure(methodSymbol2.type.getReturnType());
            JCTree.JCMethodInvocation jCMethodInvocation = this.make.Apply(null, this.make.Select(jCExpression, methodSymbol2).setType(type4), this.translateArgs(this.make.Idents(jCMethodDecl.params), type2.getParameterTypes(), null)).setType(type4);
            JCTree.JCExpressionStatement jCExpressionStatement = type2.getReturnType().hasTag(TypeTag.VOID) ? this.make.Exec(jCMethodInvocation) : this.make.Return(this.coerce(jCMethodInvocation, type3.getReturnType()));
            jCMethodDecl.body = this.make.Block(0L, List.of(jCExpressionStatement));
            listBuffer.append(jCMethodDecl);
        }
        classSymbol.members().enter(methodSymbol3);
        this.overridden.put(methodSymbol3, methodSymbol);
    }

    private List<Symbol.VarSymbol> createBridgeParams(Symbol.MethodSymbol methodSymbol, Symbol.MethodSymbol methodSymbol2, Type type) {
        List<Symbol.VarSymbol> list = null;
        if (methodSymbol.params != null) {
            list = List.nil();
            List<Symbol.VarSymbol> list2 = methodSymbol.params;
            Type.MethodType methodType = (Type.MethodType)type;
            List<Type> list3 = methodType.argtypes;
            while (list2.nonEmpty() && list3.nonEmpty()) {
                Symbol.VarSymbol varSymbol = new Symbol.VarSymbol(((Symbol.VarSymbol)list2.head).flags() | 0x1000L | 0x200000000L, ((Symbol.VarSymbol)list2.head).name, (Type)list3.head, methodSymbol2);
                varSymbol.setAttributes((Symbol)list2.head);
                list = list.append(varSymbol);
                list2 = list2.tail;
                list3 = list3.tail;
            }
        }
        return list;
    }

    void addBridgeIfNeeded(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol symbol, Symbol.ClassSymbol classSymbol, ListBuffer<JCTree> listBuffer) {
        if (symbol.kind == 16 && symbol.name != this.names.init && (symbol.flags() & 0xAL) == 0L && (symbol.flags() & 0x10000001000L) != 4096L && symbol.isMemberOf(classSymbol, this.types)) {
            Symbol.MethodSymbol methodSymbol = (Symbol.MethodSymbol)symbol;
            Symbol.MethodSymbol methodSymbol2 = methodSymbol.binaryImplementation(classSymbol, this.types);
            Symbol.MethodSymbol methodSymbol3 = methodSymbol.implementation(classSymbol, this.types, true, this.overrideBridgeFilter);
            if (methodSymbol2 == null || methodSymbol2 == methodSymbol || methodSymbol3 != null && !methodSymbol2.owner.isSubClass(methodSymbol3.owner, this.types)) {
                if (methodSymbol3 != null && this.isBridgeNeeded(methodSymbol, methodSymbol3, classSymbol.type)) {
                    this.addBridge(diagnosticPosition, methodSymbol, methodSymbol3, classSymbol, methodSymbol2 == methodSymbol3, listBuffer);
                } else if (methodSymbol3 == methodSymbol && methodSymbol3.owner != classSymbol && (methodSymbol3.flags() & 0x10L) == 0L && (methodSymbol.flags() & 0x401L) == 1L && (classSymbol.flags() & 1L) > (methodSymbol3.owner.flags() & 1L)) {
                    this.addBridge(diagnosticPosition, methodSymbol, methodSymbol3, classSymbol, false, listBuffer);
                }
            } else if ((methodSymbol2.flags() & 0x10000001000L) == 4096L) {
                Symbol.MethodSymbol methodSymbol4 = this.overridden.get(methodSymbol2);
                if (!(methodSymbol4 == null || methodSymbol4 == methodSymbol || methodSymbol3 != null && methodSymbol3.overrides(methodSymbol4, classSymbol, this.types, true))) {
                    this.log.error(diagnosticPosition, "name.clash.same.erasure.no.override", methodSymbol4, methodSymbol4.location(classSymbol.type, this.types), methodSymbol, methodSymbol.location(classSymbol.type, this.types));
                }
            } else if (!(methodSymbol2.overrides(methodSymbol, classSymbol, this.types, true) || methodSymbol2.owner != classSymbol && this.types.asSuper(methodSymbol2.owner.type, methodSymbol.owner) != null)) {
                this.log.error(diagnosticPosition, "name.clash.same.erasure.no.override", methodSymbol2, methodSymbol2.location(classSymbol.type, this.types), methodSymbol, methodSymbol.location(classSymbol.type, this.types));
            }
        }
    }

    private boolean isBridgeNeeded(Symbol.MethodSymbol methodSymbol, Symbol.MethodSymbol methodSymbol2, Type type) {
        if (methodSymbol2 != methodSymbol) {
            Type type2 = methodSymbol.erasure(this.types);
            if (!this.isSameMemberWhenErased(type, methodSymbol, type2)) {
                return true;
            }
            Type type3 = methodSymbol2.erasure(this.types);
            if (!this.isSameMemberWhenErased(type, methodSymbol2, type3)) {
                return true;
            }
            return !this.types.isSameType(type3.getReturnType(), type2.getReturnType());
        }
        if ((methodSymbol.flags() & 0x400L) != 0L) {
            return false;
        }
        return !this.isSameMemberWhenErased(type, methodSymbol, methodSymbol.erasure(this.types));
    }

    private boolean isSameMemberWhenErased(Type type, Symbol.MethodSymbol methodSymbol, Type type2) {
        return this.types.isSameType(this.erasure(this.types.memberType(type, methodSymbol)), type2);
    }

    void addBridges(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol.TypeSymbol typeSymbol, Symbol.ClassSymbol classSymbol, ListBuffer<JCTree> listBuffer) {
        List list = typeSymbol.members().elems;
        while (list != null) {
            this.addBridgeIfNeeded(diagnosticPosition, ((Scope.Entry)((Object)list)).sym, classSymbol, listBuffer);
            list = ((Scope.Entry)((Object)list)).sibling;
        }
        list = this.types.interfaces(typeSymbol.type);
        while (list.nonEmpty()) {
            this.addBridges(diagnosticPosition, ((Type)list.head).tsym, classSymbol, listBuffer);
            list = list.tail;
        }
    }

    void addBridges(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol.ClassSymbol classSymbol, ListBuffer<JCTree> listBuffer) {
        Type type = this.types.supertype(classSymbol.type);
        while (type.hasTag(TypeTag.CLASS)) {
            this.addBridges(diagnosticPosition, type.tsym, classSymbol, listBuffer);
            type = this.types.supertype(type);
        }
        List<Type> list = this.types.interfaces(classSymbol.type);
        while (list.nonEmpty()) {
            this.addBridges(diagnosticPosition, ((Type)list.head).tsym, classSymbol, listBuffer);
            list = list.tail;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public <T extends JCTree> T translate(T t2, Type type) {
        Type type2 = this.pt;
        try {
            this.pt = type;
            T t3 = this.translate(t2);
            return t3;
        } finally {
            this.pt = type2;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public <T extends JCTree> List<T> translate(List<T> list, Type type) {
        List<T> list2;
        Type type2 = this.pt;
        try {
            this.pt = type;
            list2 = this.translate(list);
        } finally {
            this.pt = type2;
        }
        return list2;
    }

    @Override
    public void visitClassDef(JCTree.JCClassDecl jCClassDecl) {
        this.translateClass(jCClassDecl.sym);
        this.result = jCClassDecl;
    }

    @Override
    public void visitMethodDef(JCTree.JCMethodDecl jCMethodDecl) {
        JCTree jCTree = this.currentMethod;
        try {
            this.currentMethod = jCMethodDecl;
            jCMethodDecl.restype = this.translate(jCMethodDecl.restype, null);
            jCMethodDecl.typarams = List.nil();
            jCMethodDecl.params = this.translateVarDefs(jCMethodDecl.params);
            jCMethodDecl.recvparam = this.translate(jCMethodDecl.recvparam, null);
            jCMethodDecl.thrown = this.translate(jCMethodDecl.thrown, null);
            jCMethodDecl.body = this.translate(jCMethodDecl.body, jCMethodDecl.sym.erasure(this.types).getReturnType());
            jCMethodDecl.type = this.erasure(jCMethodDecl.type);
            this.result = jCMethodDecl;
        } finally {
            this.currentMethod = jCTree;
        }
        Scope.Entry entry = jCMethodDecl.sym.owner.members().lookup(jCMethodDecl.name);
        while (entry.sym != null) {
            if (entry.sym != jCMethodDecl.sym && this.types.isSameType(this.erasure(entry.sym.type), jCMethodDecl.type)) {
                this.log.error(jCMethodDecl.pos(), "name.clash.same.erasure", jCMethodDecl.sym, entry.sym);
                return;
            }
            entry = entry.next();
        }
    }

    @Override
    public void visitVarDef(JCTree.JCVariableDecl jCVariableDecl) {
        jCVariableDecl.vartype = this.translate(jCVariableDecl.vartype, null);
        jCVariableDecl.init = this.translate(jCVariableDecl.init, jCVariableDecl.sym.erasure(this.types));
        jCVariableDecl.type = this.erasure(jCVariableDecl.type);
        this.result = jCVariableDecl;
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
        jCForLoop.init = this.translate(jCForLoop.init, null);
        if (jCForLoop.cond != null) {
            jCForLoop.cond = this.translate(jCForLoop.cond, (Type)this.syms.booleanType);
        }
        jCForLoop.step = this.translate(jCForLoop.step, null);
        jCForLoop.body = this.translate(jCForLoop.body);
        this.result = jCForLoop;
    }

    @Override
    public void visitForeachLoop(JCTree.JCEnhancedForLoop jCEnhancedForLoop) {
        jCEnhancedForLoop.var = this.translate(jCEnhancedForLoop.var, null);
        Type type = jCEnhancedForLoop.expr.type;
        jCEnhancedForLoop.expr = this.translate(jCEnhancedForLoop.expr, this.erasure(jCEnhancedForLoop.expr.type));
        if (this.types.elemtype(jCEnhancedForLoop.expr.type) == null) {
            jCEnhancedForLoop.expr.type = type;
        }
        jCEnhancedForLoop.body = this.translate(jCEnhancedForLoop.body);
        this.result = jCEnhancedForLoop;
    }

    @Override
    public void visitLambda(JCTree.JCLambda jCLambda) {
        JCTree jCTree = this.currentMethod;
        try {
            this.currentMethod = null;
            jCLambda.params = this.translate(jCLambda.params);
            jCLambda.body = this.translate(jCLambda.body, jCLambda.body.type == null ? null : this.erasure(jCLambda.body.type));
            jCLambda.type = this.erasure(jCLambda.type);
            this.result = jCLambda;
        } finally {
            this.currentMethod = jCTree;
        }
    }

    @Override
    public void visitSwitch(JCTree.JCSwitch jCSwitch) {
        Type type = this.types.supertype(jCSwitch.selector.type);
        boolean bl = type != null && type.tsym == this.syms.enumSym;
        Type.JCPrimitiveType jCPrimitiveType = bl ? this.erasure(jCSwitch.selector.type) : this.syms.intType;
        jCSwitch.selector = this.translate(jCSwitch.selector, (Type)jCPrimitiveType);
        jCSwitch.cases = this.translateCases(jCSwitch.cases);
        this.result = jCSwitch;
    }

    @Override
    public void visitCase(JCTree.JCCase jCCase) {
        jCCase.pat = this.translate(jCCase.pat, null);
        jCCase.stats = this.translate(jCCase.stats);
        this.result = jCCase;
    }

    @Override
    public void visitSynchronized(JCTree.JCSynchronized jCSynchronized) {
        jCSynchronized.lock = this.translate(jCSynchronized.lock, this.erasure(jCSynchronized.lock.type));
        jCSynchronized.body = this.translate(jCSynchronized.body);
        this.result = jCSynchronized;
    }

    @Override
    public void visitTry(JCTree.JCTry jCTry) {
        jCTry.resources = this.translate(jCTry.resources, this.syms.autoCloseableType);
        jCTry.body = this.translate(jCTry.body);
        jCTry.catchers = this.translateCatchers(jCTry.catchers);
        jCTry.finalizer = this.translate(jCTry.finalizer);
        this.result = jCTry;
    }

    @Override
    public void visitConditional(JCTree.JCConditional jCConditional) {
        jCConditional.cond = this.translate(jCConditional.cond, (Type)this.syms.booleanType);
        jCConditional.truepart = this.translate(jCConditional.truepart, this.erasure(jCConditional.type));
        jCConditional.falsepart = this.translate(jCConditional.falsepart, this.erasure(jCConditional.type));
        jCConditional.type = this.erasure(jCConditional.type);
        this.result = this.retype(jCConditional, jCConditional.type, this.pt);
    }

    @Override
    public void visitIf(JCTree.JCIf jCIf) {
        jCIf.cond = this.translate(jCIf.cond, (Type)this.syms.booleanType);
        jCIf.thenpart = this.translate(jCIf.thenpart);
        jCIf.elsepart = this.translate(jCIf.elsepart);
        this.result = jCIf;
    }

    @Override
    public void visitExec(JCTree.JCExpressionStatement jCExpressionStatement) {
        jCExpressionStatement.expr = this.translate(jCExpressionStatement.expr, null);
        this.result = jCExpressionStatement;
    }

    @Override
    public void visitReturn(JCTree.JCReturn jCReturn) {
        jCReturn.expr = this.translate(jCReturn.expr, this.currentMethod != null ? this.types.erasure(this.currentMethod.type).getReturnType() : null);
        this.result = jCReturn;
    }

    @Override
    public void visitThrow(JCTree.JCThrow jCThrow) {
        jCThrow.expr = this.translate(jCThrow.expr, this.erasure(jCThrow.expr.type));
        this.result = jCThrow;
    }

    @Override
    public void visitAssert(JCTree.JCAssert jCAssert) {
        jCAssert.cond = this.translate(jCAssert.cond, (Type)this.syms.booleanType);
        if (jCAssert.detail != null) {
            jCAssert.detail = this.translate(jCAssert.detail, this.erasure(jCAssert.detail.type));
        }
        this.result = jCAssert;
    }

    @Override
    public void visitApply(JCTree.JCMethodInvocation jCMethodInvocation) {
        jCMethodInvocation.meth = this.translate(jCMethodInvocation.meth, null);
        Symbol symbol = TreeInfo.symbol(jCMethodInvocation.meth);
        Type type = symbol.erasure(this.types);
        List<Type> list = type.getParameterTypes();
        if (this.allowEnums && symbol.name == this.names.init && symbol.owner == this.syms.enumSym) {
            list = list.tail.tail;
        }
        if (jCMethodInvocation.varargsElement != null) {
            jCMethodInvocation.varargsElement = this.types.erasure(jCMethodInvocation.varargsElement);
        } else if (jCMethodInvocation.args.length() != list.length()) {
            this.log.error(jCMethodInvocation.pos(), "method.invoked.with.incorrect.number.arguments", jCMethodInvocation.args.length(), list.length());
        }
        jCMethodInvocation.args = this.translateArgs(jCMethodInvocation.args, list, jCMethodInvocation.varargsElement);
        jCMethodInvocation.type = this.types.erasure(jCMethodInvocation.type);
        this.result = this.retype(jCMethodInvocation, type.getReturnType(), this.pt);
    }

    @Override
    public void visitNewClass(JCTree.JCNewClass jCNewClass) {
        if (jCNewClass.encl != null) {
            jCNewClass.encl = this.translate(jCNewClass.encl, this.erasure(jCNewClass.encl.type));
        }
        jCNewClass.clazz = this.translate(jCNewClass.clazz, null);
        if (jCNewClass.varargsElement != null) {
            jCNewClass.varargsElement = this.types.erasure(jCNewClass.varargsElement);
        }
        jCNewClass.args = this.translateArgs(jCNewClass.args, jCNewClass.constructor.erasure(this.types).getParameterTypes(), jCNewClass.varargsElement);
        jCNewClass.def = this.translate(jCNewClass.def, null);
        if (jCNewClass.constructorType != null) {
            jCNewClass.constructorType = this.erasure(jCNewClass.constructorType);
        }
        jCNewClass.type = this.erasure(jCNewClass.type);
        this.result = jCNewClass;
    }

    @Override
    public void visitNewArray(JCTree.JCNewArray jCNewArray) {
        jCNewArray.elemtype = this.translate(jCNewArray.elemtype, null);
        this.translate(jCNewArray.dims, (Type)this.syms.intType);
        if (jCNewArray.type != null) {
            jCNewArray.elems = this.translate(jCNewArray.elems, this.erasure(this.types.elemtype(jCNewArray.type)));
            jCNewArray.type = this.erasure(jCNewArray.type);
        } else {
            jCNewArray.elems = this.translate(jCNewArray.elems, null);
        }
        this.result = jCNewArray;
    }

    @Override
    public void visitParens(JCTree.JCParens jCParens) {
        jCParens.expr = this.translate(jCParens.expr, this.pt);
        jCParens.type = this.erasure(jCParens.type);
        this.result = jCParens;
    }

    @Override
    public void visitAssign(JCTree.JCAssign jCAssign) {
        jCAssign.lhs = this.translate(jCAssign.lhs, null);
        jCAssign.rhs = this.translate(jCAssign.rhs, this.erasure(jCAssign.lhs.type));
        jCAssign.type = this.erasure(jCAssign.lhs.type);
        this.result = this.retype(jCAssign, jCAssign.type, this.pt);
    }

    @Override
    public void visitAssignop(JCTree.JCAssignOp jCAssignOp) {
        jCAssignOp.lhs = this.translate(jCAssignOp.lhs, null);
        jCAssignOp.rhs = this.translate(jCAssignOp.rhs, (Type)jCAssignOp.operator.type.getParameterTypes().tail.head);
        jCAssignOp.type = this.erasure(jCAssignOp.type);
        this.result = jCAssignOp;
    }

    @Override
    public void visitUnary(JCTree.JCUnary jCUnary) {
        jCUnary.arg = this.translate(jCUnary.arg, (Type)jCUnary.operator.type.getParameterTypes().head);
        this.result = jCUnary;
    }

    @Override
    public void visitBinary(JCTree.JCBinary jCBinary) {
        jCBinary.lhs = this.translate(jCBinary.lhs, (Type)jCBinary.operator.type.getParameterTypes().head);
        jCBinary.rhs = this.translate(jCBinary.rhs, (Type)jCBinary.operator.type.getParameterTypes().tail.head);
        this.result = jCBinary;
    }

    @Override
    public void visitTypeCast(JCTree.JCTypeCast jCTypeCast) {
        jCTypeCast.clazz = this.translate(jCTypeCast.clazz, null);
        Type type = jCTypeCast.type;
        jCTypeCast.type = this.erasure(jCTypeCast.type);
        jCTypeCast.expr = this.translate(jCTypeCast.expr, jCTypeCast.type);
        if (type.isIntersection()) {
            Type.IntersectionClassType intersectionClassType = (Type.IntersectionClassType)type;
            for (Type type2 : intersectionClassType.getExplicitComponents()) {
                Type type3 = this.erasure(type2);
                if (this.types.isSameType(type3, jCTypeCast.type)) continue;
                jCTypeCast.expr = this.coerce(jCTypeCast.expr, type3);
            }
        }
        this.result = jCTypeCast;
    }

    @Override
    public void visitTypeTest(JCTree.JCInstanceOf jCInstanceOf) {
        jCInstanceOf.expr = this.translate(jCInstanceOf.expr, null);
        jCInstanceOf.clazz = this.translate(jCInstanceOf.clazz, null);
        this.result = jCInstanceOf;
    }

    @Override
    public void visitIndexed(JCTree.JCArrayAccess jCArrayAccess) {
        jCArrayAccess.indexed = this.translate(jCArrayAccess.indexed, this.erasure(jCArrayAccess.indexed.type));
        jCArrayAccess.index = this.translate(jCArrayAccess.index, (Type)this.syms.intType);
        this.result = this.retype(jCArrayAccess, this.types.elemtype(jCArrayAccess.indexed.type), this.pt);
    }

    @Override
    public void visitAnnotation(JCTree.JCAnnotation jCAnnotation) {
        this.result = jCAnnotation;
    }

    @Override
    public void visitIdent(JCTree.JCIdent jCIdent) {
        Type type = jCIdent.sym.erasure(this.types);
        if (jCIdent.sym.kind == 2 && jCIdent.sym.type.hasTag(TypeTag.TYPEVAR)) {
            this.result = this.make.at(jCIdent.pos).Type(type);
        } else if (jCIdent.type.constValue() != null) {
            this.result = jCIdent;
        } else if (jCIdent.sym.kind == 4) {
            this.result = this.retype(jCIdent, type, this.pt);
        } else {
            jCIdent.type = this.erasure(jCIdent.type);
            this.result = jCIdent;
        }
    }

    @Override
    public void visitSelect(JCTree.JCFieldAccess jCFieldAccess) {
        Type type = jCFieldAccess.selected.type;
        while (type.hasTag(TypeTag.TYPEVAR)) {
            type = type.getUpperBound();
        }
        if (type.isCompound()) {
            if ((jCFieldAccess.sym.flags() & 0x200000L) != 0L) {
                jCFieldAccess.sym = ((Symbol.MethodSymbol)jCFieldAccess.sym).implemented((Symbol.TypeSymbol)jCFieldAccess.sym.owner, this.types);
            }
            jCFieldAccess.selected = this.coerce(this.translate(jCFieldAccess.selected, this.erasure(jCFieldAccess.selected.type)), this.erasure(jCFieldAccess.sym.owner.type));
        } else {
            jCFieldAccess.selected = this.translate(jCFieldAccess.selected, this.erasure(type));
        }
        if (jCFieldAccess.type.constValue() != null) {
            this.result = jCFieldAccess;
        } else if (jCFieldAccess.sym.kind == 4) {
            this.result = this.retype(jCFieldAccess, jCFieldAccess.sym.erasure(this.types), this.pt);
        } else {
            jCFieldAccess.type = this.erasure(jCFieldAccess.type);
            this.result = jCFieldAccess;
        }
    }

    @Override
    public void visitReference(JCTree.JCMemberReference jCMemberReference) {
        jCMemberReference.expr = this.translate(jCMemberReference.expr, this.erasure(jCMemberReference.expr.type));
        jCMemberReference.type = this.erasure(jCMemberReference.type);
        if (jCMemberReference.varargsElement != null) {
            jCMemberReference.varargsElement = this.erasure(jCMemberReference.varargsElement);
        }
        this.result = jCMemberReference;
    }

    @Override
    public void visitTypeArray(JCTree.JCArrayTypeTree jCArrayTypeTree) {
        jCArrayTypeTree.elemtype = this.translate(jCArrayTypeTree.elemtype, null);
        jCArrayTypeTree.type = this.erasure(jCArrayTypeTree.type);
        this.result = jCArrayTypeTree;
    }

    @Override
    public void visitTypeApply(JCTree.JCTypeApply jCTypeApply) {
        JCTree.JCExpression jCExpression = this.translate(jCTypeApply.clazz, null);
        this.result = jCExpression;
    }

    @Override
    public void visitTypeIntersection(JCTree.JCTypeIntersection jCTypeIntersection) {
        jCTypeIntersection.bounds = this.translate(jCTypeIntersection.bounds, null);
        jCTypeIntersection.type = this.erasure(jCTypeIntersection.type);
        this.result = jCTypeIntersection;
    }

    private Type erasure(Type type) {
        return this.types.erasure(type);
    }

    private boolean boundsRestricted(Symbol.ClassSymbol classSymbol) {
        Type type = this.types.supertype(classSymbol.type);
        if (type.isParameterized()) {
            List<Type> list = type.allparams();
            List<Type> list2 = type.tsym.type.allparams();
            while (!list.isEmpty() && !list2.isEmpty()) {
                Type type2 = (Type)list.head;
                Type type3 = (Type)list2.head;
                if (!this.types.isSameType(this.types.erasure(type2), this.types.erasure(type3))) {
                    return true;
                }
                list = list.tail;
                list2 = list2.tail;
            }
        }
        return false;
    }

    private List<JCTree> addOverrideBridgesIfNeeded(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol.ClassSymbol classSymbol) {
        ListBuffer<JCTree> listBuffer = new ListBuffer<JCTree>();
        if (classSymbol.isInterface() || !this.boundsRestricted(classSymbol)) {
            return listBuffer.toList();
        }
        Type type = this.types.supertype(classSymbol.type);
        Scope scope = type.tsym.members();
        if (scope.elems != null) {
            for (Symbol symbol : scope.getElements(new NeedsOverridBridgeFilter(classSymbol))) {
                Symbol.MethodSymbol methodSymbol = (Symbol.MethodSymbol)symbol;
                Symbol.MethodSymbol methodSymbol2 = (Symbol.MethodSymbol)methodSymbol.asMemberOf(classSymbol.type, this.types);
                Symbol.MethodSymbol methodSymbol3 = methodSymbol.implementation(classSymbol, this.types, false);
                if (methodSymbol3 != null && methodSymbol3.owner == classSymbol || this.types.isSameType(methodSymbol2.erasure(this.types), methodSymbol.erasure(this.types))) continue;
                this.addOverrideBridges(diagnosticPosition, methodSymbol, methodSymbol2, classSymbol, listBuffer);
            }
        }
        return listBuffer.toList();
    }

    private void addOverrideBridges(JCDiagnostic.DiagnosticPosition diagnosticPosition, Symbol.MethodSymbol methodSymbol, Symbol.MethodSymbol methodSymbol2, Symbol.ClassSymbol classSymbol, ListBuffer<JCTree> listBuffer) {
        Type type = methodSymbol.erasure(this.types);
        long l = methodSymbol.flags() & 7L | 0x1000L | 0x80000000L | 0x10000000000L;
        methodSymbol2 = new Symbol.MethodSymbol(l, methodSymbol2.name, methodSymbol2.type, classSymbol);
        JCTree.JCMethodDecl jCMethodDecl = this.make.MethodDef(methodSymbol2, null);
        JCTree.JCIdent jCIdent = this.make.Super(this.types.supertype((Type)classSymbol.type).tsym.erasure(this.types), classSymbol);
        Type type2 = this.erasure(methodSymbol.type.getReturnType());
        JCTree.JCMethodInvocation jCMethodInvocation = this.make.Apply(null, this.make.Select((JCTree.JCExpression)jCIdent, methodSymbol).setType(type2), this.translateArgs(this.make.Idents(jCMethodDecl.params), type.getParameterTypes(), null)).setType(type2);
        JCTree.JCExpressionStatement jCExpressionStatement = methodSymbol2.getReturnType().hasTag(TypeTag.VOID) ? this.make.Exec(jCMethodInvocation) : this.make.Return(this.coerce(jCMethodInvocation, methodSymbol2.erasure(this.types).getReturnType()));
        jCMethodDecl.body = this.make.Block(0L, List.of(jCExpressionStatement));
        classSymbol.members().enter(methodSymbol2);
        listBuffer.append(jCMethodDecl);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void translateClass(Symbol.ClassSymbol classSymbol) {
        boolean bl;
        Env<AttrContext> env;
        Type type = this.types.supertype(classSymbol.type);
        if (type.hasTag(TypeTag.CLASS)) {
            this.translateClass((Symbol.ClassSymbol)type.tsym);
        }
        if ((env = this.enter.getEnv(classSymbol)) == null || (classSymbol.flags_field & 0x4000000000000L) != 0L) {
            return;
        }
        classSymbol.flags_field |= 0x4000000000000L;
        boolean bl2 = bl = this.compileStates.get(env) != null;
        if (!bl && classSymbol.outermostClass() == classSymbol) {
            Assert.error("No info for outermost class: " + env.enclClass.sym);
        }
        if (bl && CompileStates.CompileState.FLOW.isAfter((CompileStates.CompileState)((Object)this.compileStates.get(env)))) {
            Assert.error(String.format(statePreviousToFlowAssertMsg, this.compileStates.get(env), env.enclClass.sym));
        }
        Env<AttrContext> env2 = this.env;
        try {
            this.env = env;
            TreeMaker treeMaker = this.make;
            Type type2 = this.pt;
            this.make = this.make.forToplevel(this.env.toplevel);
            this.pt = null;
            try {
                JCTree.JCClassDecl jCClassDecl = (JCTree.JCClassDecl)this.env.tree;
                jCClassDecl.typarams = List.nil();
                super.visitClassDef(jCClassDecl);
                this.make.at(jCClassDecl.pos);
                if (this.addBridges) {
                    ListBuffer<JCTree> listBuffer = new ListBuffer<JCTree>();
                    if (this.allowInterfaceBridges || (jCClassDecl.sym.flags() & 0x200L) == 0L) {
                        this.addBridges(jCClassDecl.pos(), classSymbol, listBuffer);
                    }
                    jCClassDecl.defs = listBuffer.toList().prependList(jCClassDecl.defs);
                }
                jCClassDecl.type = this.erasure(jCClassDecl.type);
            } finally {
                this.make = treeMaker;
                this.pt = type2;
            }
        } finally {
            this.env = env2;
        }
    }

    public JCTree translateTopLevelClass(JCTree jCTree, TreeMaker treeMaker) {
        this.make = treeMaker;
        this.pt = null;
        return this.translate(jCTree, null);
    }

    class NeedsOverridBridgeFilter
    implements Filter<Symbol> {
        Symbol.ClassSymbol c;

        NeedsOverridBridgeFilter(Symbol.ClassSymbol classSymbol) {
            this.c = classSymbol;
        }

        @Override
        public boolean accepts(Symbol symbol) {
            return symbol.kind == 16 && !symbol.isConstructor() && symbol.isInheritedIn(this.c, TransTypes.this.types) && (symbol.flags() & 0x10L) == 0L && (symbol.flags() & 0x10000001000L) != 4096L;
        }
    }
}

