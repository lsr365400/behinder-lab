/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.tree;

import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.util.List;

public class TreeTranslator
extends JCTree.Visitor {
    protected JCTree result;

    public <T extends JCTree> T translate(T t2) {
        if (t2 == null) {
            return null;
        }
        t2.accept(this);
        JCTree jCTree = this.result;
        this.result = null;
        return (T)jCTree;
    }

    public <T extends JCTree> List<T> translate(List<T> list) {
        if (list == null) {
            return null;
        }
        List<Object> list2 = list;
        while (list2.nonEmpty()) {
            list2.head = this.translate((JCTree)list2.head);
            list2 = list2.tail;
        }
        return list;
    }

    public List<JCTree.JCVariableDecl> translateVarDefs(List<JCTree.JCVariableDecl> list) {
        List<JCTree.JCVariableDecl> list2 = list;
        while (list2.nonEmpty()) {
            list2.head = this.translate((JCTree)list2.head);
            list2 = list2.tail;
        }
        return list;
    }

    public List<JCTree.JCTypeParameter> translateTypeParams(List<JCTree.JCTypeParameter> list) {
        List<JCTree.JCTypeParameter> list2 = list;
        while (list2.nonEmpty()) {
            list2.head = this.translate((JCTree)list2.head);
            list2 = list2.tail;
        }
        return list;
    }

    public List<JCTree.JCCase> translateCases(List<JCTree.JCCase> list) {
        List<JCTree.JCCase> list2 = list;
        while (list2.nonEmpty()) {
            list2.head = this.translate((JCTree)list2.head);
            list2 = list2.tail;
        }
        return list;
    }

    public List<JCTree.JCCatch> translateCatchers(List<JCTree.JCCatch> list) {
        List<JCTree.JCCatch> list2 = list;
        while (list2.nonEmpty()) {
            list2.head = this.translate((JCTree)list2.head);
            list2 = list2.tail;
        }
        return list;
    }

    public List<JCTree.JCAnnotation> translateAnnotations(List<JCTree.JCAnnotation> list) {
        List<JCTree.JCAnnotation> list2 = list;
        while (list2.nonEmpty()) {
            list2.head = this.translate((JCTree)list2.head);
            list2 = list2.tail;
        }
        return list;
    }

    @Override
    public void visitTopLevel(JCTree.JCCompilationUnit jCCompilationUnit) {
        jCCompilationUnit.pid = this.translate(jCCompilationUnit.pid);
        jCCompilationUnit.defs = this.translate(jCCompilationUnit.defs);
        this.result = jCCompilationUnit;
    }

    @Override
    public void visitImport(JCTree.JCImport jCImport) {
        jCImport.qualid = this.translate(jCImport.qualid);
        this.result = jCImport;
    }

    @Override
    public void visitClassDef(JCTree.JCClassDecl jCClassDecl) {
        jCClassDecl.mods = this.translate(jCClassDecl.mods);
        jCClassDecl.typarams = this.translateTypeParams(jCClassDecl.typarams);
        jCClassDecl.extending = this.translate(jCClassDecl.extending);
        jCClassDecl.implementing = this.translate(jCClassDecl.implementing);
        jCClassDecl.defs = this.translate(jCClassDecl.defs);
        this.result = jCClassDecl;
    }

    @Override
    public void visitMethodDef(JCTree.JCMethodDecl jCMethodDecl) {
        jCMethodDecl.mods = this.translate(jCMethodDecl.mods);
        jCMethodDecl.restype = this.translate(jCMethodDecl.restype);
        jCMethodDecl.typarams = this.translateTypeParams(jCMethodDecl.typarams);
        jCMethodDecl.recvparam = this.translate(jCMethodDecl.recvparam);
        jCMethodDecl.params = this.translateVarDefs(jCMethodDecl.params);
        jCMethodDecl.thrown = this.translate(jCMethodDecl.thrown);
        jCMethodDecl.body = this.translate(jCMethodDecl.body);
        this.result = jCMethodDecl;
    }

    @Override
    public void visitVarDef(JCTree.JCVariableDecl jCVariableDecl) {
        jCVariableDecl.mods = this.translate(jCVariableDecl.mods);
        jCVariableDecl.nameexpr = this.translate(jCVariableDecl.nameexpr);
        jCVariableDecl.vartype = this.translate(jCVariableDecl.vartype);
        jCVariableDecl.init = this.translate(jCVariableDecl.init);
        this.result = jCVariableDecl;
    }

    @Override
    public void visitSkip(JCTree.JCSkip jCSkip) {
        this.result = jCSkip;
    }

    @Override
    public void visitBlock(JCTree.JCBlock jCBlock) {
        jCBlock.stats = this.translate(jCBlock.stats);
        this.result = jCBlock;
    }

    @Override
    public void visitDoLoop(JCTree.JCDoWhileLoop jCDoWhileLoop) {
        jCDoWhileLoop.body = this.translate(jCDoWhileLoop.body);
        jCDoWhileLoop.cond = this.translate(jCDoWhileLoop.cond);
        this.result = jCDoWhileLoop;
    }

    @Override
    public void visitWhileLoop(JCTree.JCWhileLoop jCWhileLoop) {
        jCWhileLoop.cond = this.translate(jCWhileLoop.cond);
        jCWhileLoop.body = this.translate(jCWhileLoop.body);
        this.result = jCWhileLoop;
    }

    @Override
    public void visitForLoop(JCTree.JCForLoop jCForLoop) {
        jCForLoop.init = this.translate(jCForLoop.init);
        jCForLoop.cond = this.translate(jCForLoop.cond);
        jCForLoop.step = this.translate(jCForLoop.step);
        jCForLoop.body = this.translate(jCForLoop.body);
        this.result = jCForLoop;
    }

    @Override
    public void visitForeachLoop(JCTree.JCEnhancedForLoop jCEnhancedForLoop) {
        jCEnhancedForLoop.var = this.translate(jCEnhancedForLoop.var);
        jCEnhancedForLoop.expr = this.translate(jCEnhancedForLoop.expr);
        jCEnhancedForLoop.body = this.translate(jCEnhancedForLoop.body);
        this.result = jCEnhancedForLoop;
    }

    @Override
    public void visitLabelled(JCTree.JCLabeledStatement jCLabeledStatement) {
        jCLabeledStatement.body = this.translate(jCLabeledStatement.body);
        this.result = jCLabeledStatement;
    }

    @Override
    public void visitSwitch(JCTree.JCSwitch jCSwitch) {
        jCSwitch.selector = this.translate(jCSwitch.selector);
        jCSwitch.cases = this.translateCases(jCSwitch.cases);
        this.result = jCSwitch;
    }

    @Override
    public void visitCase(JCTree.JCCase jCCase) {
        jCCase.pat = this.translate(jCCase.pat);
        jCCase.stats = this.translate(jCCase.stats);
        this.result = jCCase;
    }

    @Override
    public void visitSynchronized(JCTree.JCSynchronized jCSynchronized) {
        jCSynchronized.lock = this.translate(jCSynchronized.lock);
        jCSynchronized.body = this.translate(jCSynchronized.body);
        this.result = jCSynchronized;
    }

    @Override
    public void visitTry(JCTree.JCTry jCTry) {
        jCTry.resources = this.translate(jCTry.resources);
        jCTry.body = this.translate(jCTry.body);
        jCTry.catchers = this.translateCatchers(jCTry.catchers);
        jCTry.finalizer = this.translate(jCTry.finalizer);
        this.result = jCTry;
    }

    @Override
    public void visitCatch(JCTree.JCCatch jCCatch) {
        jCCatch.param = this.translate(jCCatch.param);
        jCCatch.body = this.translate(jCCatch.body);
        this.result = jCCatch;
    }

    @Override
    public void visitConditional(JCTree.JCConditional jCConditional) {
        jCConditional.cond = this.translate(jCConditional.cond);
        jCConditional.truepart = this.translate(jCConditional.truepart);
        jCConditional.falsepart = this.translate(jCConditional.falsepart);
        this.result = jCConditional;
    }

    @Override
    public void visitIf(JCTree.JCIf jCIf) {
        jCIf.cond = this.translate(jCIf.cond);
        jCIf.thenpart = this.translate(jCIf.thenpart);
        jCIf.elsepart = this.translate(jCIf.elsepart);
        this.result = jCIf;
    }

    @Override
    public void visitExec(JCTree.JCExpressionStatement jCExpressionStatement) {
        jCExpressionStatement.expr = this.translate(jCExpressionStatement.expr);
        this.result = jCExpressionStatement;
    }

    @Override
    public void visitBreak(JCTree.JCBreak jCBreak) {
        this.result = jCBreak;
    }

    @Override
    public void visitContinue(JCTree.JCContinue jCContinue) {
        this.result = jCContinue;
    }

    @Override
    public void visitReturn(JCTree.JCReturn jCReturn) {
        jCReturn.expr = this.translate(jCReturn.expr);
        this.result = jCReturn;
    }

    @Override
    public void visitThrow(JCTree.JCThrow jCThrow) {
        jCThrow.expr = this.translate(jCThrow.expr);
        this.result = jCThrow;
    }

    @Override
    public void visitAssert(JCTree.JCAssert jCAssert) {
        jCAssert.cond = this.translate(jCAssert.cond);
        jCAssert.detail = this.translate(jCAssert.detail);
        this.result = jCAssert;
    }

    @Override
    public void visitApply(JCTree.JCMethodInvocation jCMethodInvocation) {
        jCMethodInvocation.meth = this.translate(jCMethodInvocation.meth);
        jCMethodInvocation.args = this.translate(jCMethodInvocation.args);
        this.result = jCMethodInvocation;
    }

    @Override
    public void visitNewClass(JCTree.JCNewClass jCNewClass) {
        jCNewClass.encl = this.translate(jCNewClass.encl);
        jCNewClass.clazz = this.translate(jCNewClass.clazz);
        jCNewClass.args = this.translate(jCNewClass.args);
        jCNewClass.def = this.translate(jCNewClass.def);
        this.result = jCNewClass;
    }

    @Override
    public void visitLambda(JCTree.JCLambda jCLambda) {
        jCLambda.params = this.translate(jCLambda.params);
        jCLambda.body = this.translate(jCLambda.body);
        this.result = jCLambda;
    }

    @Override
    public void visitNewArray(JCTree.JCNewArray jCNewArray) {
        jCNewArray.annotations = this.translate(jCNewArray.annotations);
        List<List<JCTree.JCAnnotation>> list = List.nil();
        for (List<JCTree.JCAnnotation> list2 : jCNewArray.dimAnnotations) {
            list = list.append(this.translate(list2));
        }
        jCNewArray.dimAnnotations = list;
        jCNewArray.elemtype = this.translate(jCNewArray.elemtype);
        jCNewArray.dims = this.translate(jCNewArray.dims);
        jCNewArray.elems = this.translate(jCNewArray.elems);
        this.result = jCNewArray;
    }

    @Override
    public void visitParens(JCTree.JCParens jCParens) {
        jCParens.expr = this.translate(jCParens.expr);
        this.result = jCParens;
    }

    @Override
    public void visitAssign(JCTree.JCAssign jCAssign) {
        jCAssign.lhs = this.translate(jCAssign.lhs);
        jCAssign.rhs = this.translate(jCAssign.rhs);
        this.result = jCAssign;
    }

    @Override
    public void visitAssignop(JCTree.JCAssignOp jCAssignOp) {
        jCAssignOp.lhs = this.translate(jCAssignOp.lhs);
        jCAssignOp.rhs = this.translate(jCAssignOp.rhs);
        this.result = jCAssignOp;
    }

    @Override
    public void visitUnary(JCTree.JCUnary jCUnary) {
        jCUnary.arg = this.translate(jCUnary.arg);
        this.result = jCUnary;
    }

    @Override
    public void visitBinary(JCTree.JCBinary jCBinary) {
        jCBinary.lhs = this.translate(jCBinary.lhs);
        jCBinary.rhs = this.translate(jCBinary.rhs);
        this.result = jCBinary;
    }

    @Override
    public void visitTypeCast(JCTree.JCTypeCast jCTypeCast) {
        jCTypeCast.clazz = this.translate(jCTypeCast.clazz);
        jCTypeCast.expr = this.translate(jCTypeCast.expr);
        this.result = jCTypeCast;
    }

    @Override
    public void visitTypeTest(JCTree.JCInstanceOf jCInstanceOf) {
        jCInstanceOf.expr = this.translate(jCInstanceOf.expr);
        jCInstanceOf.clazz = this.translate(jCInstanceOf.clazz);
        this.result = jCInstanceOf;
    }

    @Override
    public void visitIndexed(JCTree.JCArrayAccess jCArrayAccess) {
        jCArrayAccess.indexed = this.translate(jCArrayAccess.indexed);
        jCArrayAccess.index = this.translate(jCArrayAccess.index);
        this.result = jCArrayAccess;
    }

    @Override
    public void visitSelect(JCTree.JCFieldAccess jCFieldAccess) {
        jCFieldAccess.selected = this.translate(jCFieldAccess.selected);
        this.result = jCFieldAccess;
    }

    @Override
    public void visitReference(JCTree.JCMemberReference jCMemberReference) {
        jCMemberReference.expr = this.translate(jCMemberReference.expr);
        this.result = jCMemberReference;
    }

    @Override
    public void visitIdent(JCTree.JCIdent jCIdent) {
        this.result = jCIdent;
    }

    @Override
    public void visitLiteral(JCTree.JCLiteral jCLiteral) {
        this.result = jCLiteral;
    }

    @Override
    public void visitTypeIdent(JCTree.JCPrimitiveTypeTree jCPrimitiveTypeTree) {
        this.result = jCPrimitiveTypeTree;
    }

    @Override
    public void visitTypeArray(JCTree.JCArrayTypeTree jCArrayTypeTree) {
        jCArrayTypeTree.elemtype = this.translate(jCArrayTypeTree.elemtype);
        this.result = jCArrayTypeTree;
    }

    @Override
    public void visitTypeApply(JCTree.JCTypeApply jCTypeApply) {
        jCTypeApply.clazz = this.translate(jCTypeApply.clazz);
        jCTypeApply.arguments = this.translate(jCTypeApply.arguments);
        this.result = jCTypeApply;
    }

    @Override
    public void visitTypeUnion(JCTree.JCTypeUnion jCTypeUnion) {
        jCTypeUnion.alternatives = this.translate(jCTypeUnion.alternatives);
        this.result = jCTypeUnion;
    }

    @Override
    public void visitTypeIntersection(JCTree.JCTypeIntersection jCTypeIntersection) {
        jCTypeIntersection.bounds = this.translate(jCTypeIntersection.bounds);
        this.result = jCTypeIntersection;
    }

    @Override
    public void visitTypeParameter(JCTree.JCTypeParameter jCTypeParameter) {
        jCTypeParameter.annotations = this.translate(jCTypeParameter.annotations);
        jCTypeParameter.bounds = this.translate(jCTypeParameter.bounds);
        this.result = jCTypeParameter;
    }

    @Override
    public void visitWildcard(JCTree.JCWildcard jCWildcard) {
        jCWildcard.kind = this.translate(jCWildcard.kind);
        jCWildcard.inner = this.translate(jCWildcard.inner);
        this.result = jCWildcard;
    }

    @Override
    public void visitTypeBoundKind(JCTree.TypeBoundKind typeBoundKind) {
        this.result = typeBoundKind;
    }

    @Override
    public void visitErroneous(JCTree.JCErroneous jCErroneous) {
        this.result = jCErroneous;
    }

    @Override
    public void visitLetExpr(JCTree.LetExpr letExpr) {
        letExpr.defs = this.translateVarDefs(letExpr.defs);
        letExpr.expr = this.translate(letExpr.expr);
        this.result = letExpr;
    }

    @Override
    public void visitModifiers(JCTree.JCModifiers jCModifiers) {
        jCModifiers.annotations = this.translateAnnotations(jCModifiers.annotations);
        this.result = jCModifiers;
    }

    @Override
    public void visitAnnotation(JCTree.JCAnnotation jCAnnotation) {
        jCAnnotation.annotationType = this.translate(jCAnnotation.annotationType);
        jCAnnotation.args = this.translate(jCAnnotation.args);
        this.result = jCAnnotation;
    }

    @Override
    public void visitAnnotatedType(JCTree.JCAnnotatedType jCAnnotatedType) {
        jCAnnotatedType.annotations = this.translate(jCAnnotatedType.annotations);
        jCAnnotatedType.underlyingType = this.translate(jCAnnotatedType.underlyingType);
        this.result = jCAnnotatedType;
    }

    @Override
    public void visitTree(JCTree jCTree) {
        throw new AssertionError(jCTree);
    }
}

