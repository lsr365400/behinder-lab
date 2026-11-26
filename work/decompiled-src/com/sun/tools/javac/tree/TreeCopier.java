/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.tree;

import com.sun.source.tree.AnnotatedTypeTree;
import com.sun.source.tree.AnnotationTree;
import com.sun.source.tree.ArrayAccessTree;
import com.sun.source.tree.ArrayTypeTree;
import com.sun.source.tree.AssertTree;
import com.sun.source.tree.AssignmentTree;
import com.sun.source.tree.BinaryTree;
import com.sun.source.tree.BlockTree;
import com.sun.source.tree.BreakTree;
import com.sun.source.tree.CaseTree;
import com.sun.source.tree.CatchTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.CompoundAssignmentTree;
import com.sun.source.tree.ConditionalExpressionTree;
import com.sun.source.tree.ContinueTree;
import com.sun.source.tree.DoWhileLoopTree;
import com.sun.source.tree.EmptyStatementTree;
import com.sun.source.tree.EnhancedForLoopTree;
import com.sun.source.tree.ErroneousTree;
import com.sun.source.tree.ExpressionStatementTree;
import com.sun.source.tree.ForLoopTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.IfTree;
import com.sun.source.tree.ImportTree;
import com.sun.source.tree.InstanceOfTree;
import com.sun.source.tree.IntersectionTypeTree;
import com.sun.source.tree.LabeledStatementTree;
import com.sun.source.tree.LambdaExpressionTree;
import com.sun.source.tree.LiteralTree;
import com.sun.source.tree.MemberReferenceTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.ModifiersTree;
import com.sun.source.tree.NewArrayTree;
import com.sun.source.tree.NewClassTree;
import com.sun.source.tree.ParameterizedTypeTree;
import com.sun.source.tree.ParenthesizedTree;
import com.sun.source.tree.PrimitiveTypeTree;
import com.sun.source.tree.ReturnTree;
import com.sun.source.tree.SwitchTree;
import com.sun.source.tree.SynchronizedTree;
import com.sun.source.tree.ThrowTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.TreeVisitor;
import com.sun.source.tree.TryTree;
import com.sun.source.tree.TypeCastTree;
import com.sun.source.tree.TypeParameterTree;
import com.sun.source.tree.UnaryTree;
import com.sun.source.tree.UnionTypeTree;
import com.sun.source.tree.VariableTree;
import com.sun.source.tree.WhileLoopTree;
import com.sun.source.tree.WildcardTree;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.tree.TreeMaker;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.ListBuffer;

public class TreeCopier<P>
implements TreeVisitor<JCTree, P> {
    private TreeMaker M;

    public TreeCopier(TreeMaker treeMaker) {
        this.M = treeMaker;
    }

    public <T extends JCTree> T copy(T t2) {
        return this.copy(t2, null);
    }

    public <T extends JCTree> T copy(T t2, P p) {
        if (t2 == null) {
            return null;
        }
        return (T)((JCTree)t2.accept(this, p));
    }

    public <T extends JCTree> List<T> copy(List<T> list) {
        return this.copy(list, null);
    }

    public <T extends JCTree> List<T> copy(List<T> list, P p) {
        if (list == null) {
            return null;
        }
        ListBuffer<JCTree> listBuffer = new ListBuffer<JCTree>();
        for (JCTree jCTree : list) {
            listBuffer.append(this.copy(jCTree, p));
        }
        return listBuffer.toList();
    }

    @Override
    public JCTree visitAnnotatedType(AnnotatedTypeTree annotatedTypeTree, P p) {
        JCTree.JCAnnotatedType jCAnnotatedType = (JCTree.JCAnnotatedType)annotatedTypeTree;
        List<JCTree.JCAnnotation> list = this.copy(jCAnnotatedType.annotations, p);
        JCTree.JCExpression jCExpression = this.copy(jCAnnotatedType.underlyingType, p);
        return this.M.at(jCAnnotatedType.pos).AnnotatedType(list, jCExpression);
    }

    @Override
    public JCTree visitAnnotation(AnnotationTree annotationTree, P p) {
        JCTree.JCAnnotation jCAnnotation = (JCTree.JCAnnotation)annotationTree;
        JCTree jCTree = this.copy(jCAnnotation.annotationType, p);
        List<JCTree.JCExpression> list = this.copy(jCAnnotation.args, p);
        if (jCAnnotation.getKind() == Tree.Kind.TYPE_ANNOTATION) {
            JCTree.JCAnnotation jCAnnotation2 = this.M.at(jCAnnotation.pos).TypeAnnotation(jCTree, list);
            jCAnnotation2.attribute = jCAnnotation.attribute;
            return jCAnnotation2;
        }
        JCTree.JCAnnotation jCAnnotation3 = this.M.at(jCAnnotation.pos).Annotation(jCTree, list);
        jCAnnotation3.attribute = jCAnnotation.attribute;
        return jCAnnotation3;
    }

    @Override
    public JCTree visitAssert(AssertTree assertTree, P p) {
        JCTree.JCAssert jCAssert = (JCTree.JCAssert)assertTree;
        JCTree.JCExpression jCExpression = this.copy(jCAssert.cond, p);
        JCTree.JCExpression jCExpression2 = this.copy(jCAssert.detail, p);
        return this.M.at(jCAssert.pos).Assert(jCExpression, jCExpression2);
    }

    @Override
    public JCTree visitAssignment(AssignmentTree assignmentTree, P p) {
        JCTree.JCAssign jCAssign = (JCTree.JCAssign)assignmentTree;
        JCTree.JCExpression jCExpression = this.copy(jCAssign.lhs, p);
        JCTree.JCExpression jCExpression2 = this.copy(jCAssign.rhs, p);
        return this.M.at(jCAssign.pos).Assign(jCExpression, jCExpression2);
    }

    @Override
    public JCTree visitCompoundAssignment(CompoundAssignmentTree compoundAssignmentTree, P p) {
        JCTree.JCAssignOp jCAssignOp = (JCTree.JCAssignOp)compoundAssignmentTree;
        JCTree.JCExpression jCExpression = this.copy(jCAssignOp.lhs, p);
        JCTree.JCExpression jCExpression2 = this.copy(jCAssignOp.rhs, p);
        return this.M.at(jCAssignOp.pos).Assignop(jCAssignOp.getTag(), jCExpression, jCExpression2);
    }

    @Override
    public JCTree visitBinary(BinaryTree binaryTree, P p) {
        JCTree.JCBinary jCBinary = (JCTree.JCBinary)binaryTree;
        JCTree.JCExpression jCExpression = this.copy(jCBinary.lhs, p);
        JCTree.JCExpression jCExpression2 = this.copy(jCBinary.rhs, p);
        return this.M.at(jCBinary.pos).Binary(jCBinary.getTag(), jCExpression, jCExpression2);
    }

    @Override
    public JCTree visitBlock(BlockTree blockTree, P p) {
        JCTree.JCBlock jCBlock = (JCTree.JCBlock)blockTree;
        List<JCTree.JCStatement> list = this.copy(jCBlock.stats, p);
        return this.M.at(jCBlock.pos).Block(jCBlock.flags, list);
    }

    @Override
    public JCTree visitBreak(BreakTree breakTree, P p) {
        JCTree.JCBreak jCBreak = (JCTree.JCBreak)breakTree;
        return this.M.at(jCBreak.pos).Break(jCBreak.label);
    }

    @Override
    public JCTree visitCase(CaseTree caseTree, P p) {
        JCTree.JCCase jCCase = (JCTree.JCCase)caseTree;
        JCTree.JCExpression jCExpression = this.copy(jCCase.pat, p);
        List<JCTree.JCStatement> list = this.copy(jCCase.stats, p);
        return this.M.at(jCCase.pos).Case(jCExpression, list);
    }

    @Override
    public JCTree visitCatch(CatchTree catchTree, P p) {
        JCTree.JCCatch jCCatch = (JCTree.JCCatch)catchTree;
        JCTree.JCVariableDecl jCVariableDecl = this.copy(jCCatch.param, p);
        JCTree.JCBlock jCBlock = this.copy(jCCatch.body, p);
        return this.M.at(jCCatch.pos).Catch(jCVariableDecl, jCBlock);
    }

    @Override
    public JCTree visitClass(ClassTree classTree, P p) {
        JCTree.JCClassDecl jCClassDecl = (JCTree.JCClassDecl)classTree;
        JCTree.JCModifiers jCModifiers = this.copy(jCClassDecl.mods, p);
        List<JCTree.JCTypeParameter> list = this.copy(jCClassDecl.typarams, p);
        JCTree.JCExpression jCExpression = this.copy(jCClassDecl.extending, p);
        List<JCTree.JCExpression> list2 = this.copy(jCClassDecl.implementing, p);
        List<JCTree> list3 = this.copy(jCClassDecl.defs, p);
        return this.M.at(jCClassDecl.pos).ClassDef(jCModifiers, jCClassDecl.name, list, jCExpression, list2, list3);
    }

    @Override
    public JCTree visitConditionalExpression(ConditionalExpressionTree conditionalExpressionTree, P p) {
        JCTree.JCConditional jCConditional = (JCTree.JCConditional)conditionalExpressionTree;
        JCTree.JCExpression jCExpression = this.copy(jCConditional.cond, p);
        JCTree.JCExpression jCExpression2 = this.copy(jCConditional.truepart, p);
        JCTree.JCExpression jCExpression3 = this.copy(jCConditional.falsepart, p);
        return this.M.at(jCConditional.pos).Conditional(jCExpression, jCExpression2, jCExpression3);
    }

    @Override
    public JCTree visitContinue(ContinueTree continueTree, P p) {
        JCTree.JCContinue jCContinue = (JCTree.JCContinue)continueTree;
        return this.M.at(jCContinue.pos).Continue(jCContinue.label);
    }

    @Override
    public JCTree visitDoWhileLoop(DoWhileLoopTree doWhileLoopTree, P p) {
        JCTree.JCDoWhileLoop jCDoWhileLoop = (JCTree.JCDoWhileLoop)doWhileLoopTree;
        JCTree.JCStatement jCStatement = this.copy(jCDoWhileLoop.body, p);
        JCTree.JCExpression jCExpression = this.copy(jCDoWhileLoop.cond, p);
        return this.M.at(jCDoWhileLoop.pos).DoLoop(jCStatement, jCExpression);
    }

    @Override
    public JCTree visitErroneous(ErroneousTree erroneousTree, P p) {
        JCTree.JCErroneous jCErroneous = (JCTree.JCErroneous)erroneousTree;
        List<? extends JCTree> list = this.copy(jCErroneous.errs, p);
        return this.M.at(jCErroneous.pos).Erroneous(list);
    }

    @Override
    public JCTree visitExpressionStatement(ExpressionStatementTree expressionStatementTree, P p) {
        JCTree.JCExpressionStatement jCExpressionStatement = (JCTree.JCExpressionStatement)expressionStatementTree;
        JCTree.JCExpression jCExpression = this.copy(jCExpressionStatement.expr, p);
        return this.M.at(jCExpressionStatement.pos).Exec(jCExpression);
    }

    @Override
    public JCTree visitEnhancedForLoop(EnhancedForLoopTree enhancedForLoopTree, P p) {
        JCTree.JCEnhancedForLoop jCEnhancedForLoop = (JCTree.JCEnhancedForLoop)enhancedForLoopTree;
        JCTree.JCVariableDecl jCVariableDecl = this.copy(jCEnhancedForLoop.var, p);
        JCTree.JCExpression jCExpression = this.copy(jCEnhancedForLoop.expr, p);
        JCTree.JCStatement jCStatement = this.copy(jCEnhancedForLoop.body, p);
        return this.M.at(jCEnhancedForLoop.pos).ForeachLoop(jCVariableDecl, jCExpression, jCStatement);
    }

    @Override
    public JCTree visitForLoop(ForLoopTree forLoopTree, P p) {
        JCTree.JCForLoop jCForLoop = (JCTree.JCForLoop)forLoopTree;
        List<JCTree.JCStatement> list = this.copy(jCForLoop.init, p);
        JCTree.JCExpression jCExpression = this.copy(jCForLoop.cond, p);
        List<JCTree.JCExpressionStatement> list2 = this.copy(jCForLoop.step, p);
        JCTree.JCStatement jCStatement = this.copy(jCForLoop.body, p);
        return this.M.at(jCForLoop.pos).ForLoop(list, jCExpression, list2, jCStatement);
    }

    @Override
    public JCTree visitIdentifier(IdentifierTree identifierTree, P p) {
        JCTree.JCIdent jCIdent = (JCTree.JCIdent)identifierTree;
        return this.M.at(jCIdent.pos).Ident(jCIdent.name);
    }

    @Override
    public JCTree visitIf(IfTree ifTree, P p) {
        JCTree.JCIf jCIf = (JCTree.JCIf)ifTree;
        JCTree.JCExpression jCExpression = this.copy(jCIf.cond, p);
        JCTree.JCStatement jCStatement = this.copy(jCIf.thenpart, p);
        JCTree.JCStatement jCStatement2 = this.copy(jCIf.elsepart, p);
        return this.M.at(jCIf.pos).If(jCExpression, jCStatement, jCStatement2);
    }

    @Override
    public JCTree visitImport(ImportTree importTree, P p) {
        JCTree.JCImport jCImport = (JCTree.JCImport)importTree;
        JCTree jCTree = this.copy(jCImport.qualid, p);
        return this.M.at(jCImport.pos).Import(jCTree, jCImport.staticImport);
    }

    @Override
    public JCTree visitArrayAccess(ArrayAccessTree arrayAccessTree, P p) {
        JCTree.JCArrayAccess jCArrayAccess = (JCTree.JCArrayAccess)arrayAccessTree;
        JCTree.JCExpression jCExpression = this.copy(jCArrayAccess.indexed, p);
        JCTree.JCExpression jCExpression2 = this.copy(jCArrayAccess.index, p);
        return this.M.at(jCArrayAccess.pos).Indexed(jCExpression, jCExpression2);
    }

    @Override
    public JCTree visitLabeledStatement(LabeledStatementTree labeledStatementTree, P p) {
        JCTree.JCLabeledStatement jCLabeledStatement = (JCTree.JCLabeledStatement)labeledStatementTree;
        JCTree.JCStatement jCStatement = this.copy(jCLabeledStatement.body, p);
        return this.M.at(jCLabeledStatement.pos).Labelled(jCLabeledStatement.label, jCStatement);
    }

    @Override
    public JCTree visitLiteral(LiteralTree literalTree, P p) {
        JCTree.JCLiteral jCLiteral = (JCTree.JCLiteral)literalTree;
        return this.M.at(jCLiteral.pos).Literal(jCLiteral.typetag, jCLiteral.value);
    }

    @Override
    public JCTree visitMethod(MethodTree methodTree, P p) {
        JCTree.JCMethodDecl jCMethodDecl = (JCTree.JCMethodDecl)methodTree;
        JCTree.JCModifiers jCModifiers = this.copy(jCMethodDecl.mods, p);
        JCTree.JCExpression jCExpression = this.copy(jCMethodDecl.restype, p);
        List<JCTree.JCTypeParameter> list = this.copy(jCMethodDecl.typarams, p);
        List<JCTree.JCVariableDecl> list2 = this.copy(jCMethodDecl.params, p);
        JCTree.JCVariableDecl jCVariableDecl = this.copy(jCMethodDecl.recvparam, p);
        List<JCTree.JCExpression> list3 = this.copy(jCMethodDecl.thrown, p);
        JCTree.JCBlock jCBlock = this.copy(jCMethodDecl.body, p);
        JCTree.JCExpression jCExpression2 = this.copy(jCMethodDecl.defaultValue, p);
        return this.M.at(jCMethodDecl.pos).MethodDef(jCModifiers, jCMethodDecl.name, jCExpression, list, jCVariableDecl, list2, list3, jCBlock, jCExpression2);
    }

    @Override
    public JCTree visitMethodInvocation(MethodInvocationTree methodInvocationTree, P p) {
        JCTree.JCMethodInvocation jCMethodInvocation = (JCTree.JCMethodInvocation)methodInvocationTree;
        List<JCTree.JCExpression> list = this.copy(jCMethodInvocation.typeargs, p);
        JCTree.JCExpression jCExpression = this.copy(jCMethodInvocation.meth, p);
        List<JCTree.JCExpression> list2 = this.copy(jCMethodInvocation.args, p);
        return this.M.at(jCMethodInvocation.pos).Apply(list, jCExpression, list2);
    }

    @Override
    public JCTree visitModifiers(ModifiersTree modifiersTree, P p) {
        JCTree.JCModifiers jCModifiers = (JCTree.JCModifiers)modifiersTree;
        List<JCTree.JCAnnotation> list = this.copy(jCModifiers.annotations, p);
        return this.M.at(jCModifiers.pos).Modifiers(jCModifiers.flags, list);
    }

    @Override
    public JCTree visitNewArray(NewArrayTree newArrayTree, P p) {
        JCTree.JCNewArray jCNewArray = (JCTree.JCNewArray)newArrayTree;
        JCTree.JCExpression jCExpression = this.copy(jCNewArray.elemtype, p);
        List<JCTree.JCExpression> list = this.copy(jCNewArray.dims, p);
        List<JCTree.JCExpression> list2 = this.copy(jCNewArray.elems, p);
        return this.M.at(jCNewArray.pos).NewArray(jCExpression, list, list2);
    }

    @Override
    public JCTree visitNewClass(NewClassTree newClassTree, P p) {
        JCTree.JCNewClass jCNewClass = (JCTree.JCNewClass)newClassTree;
        JCTree.JCExpression jCExpression = this.copy(jCNewClass.encl, p);
        List<JCTree.JCExpression> list = this.copy(jCNewClass.typeargs, p);
        JCTree.JCExpression jCExpression2 = this.copy(jCNewClass.clazz, p);
        List<JCTree.JCExpression> list2 = this.copy(jCNewClass.args, p);
        JCTree.JCClassDecl jCClassDecl = this.copy(jCNewClass.def, p);
        return this.M.at(jCNewClass.pos).NewClass(jCExpression, list, jCExpression2, list2, jCClassDecl);
    }

    @Override
    public JCTree visitLambdaExpression(LambdaExpressionTree lambdaExpressionTree, P p) {
        JCTree.JCLambda jCLambda = (JCTree.JCLambda)lambdaExpressionTree;
        List<JCTree.JCVariableDecl> list = this.copy(jCLambda.params, p);
        JCTree jCTree = this.copy(jCLambda.body, p);
        return this.M.at(jCLambda.pos).Lambda(list, jCTree);
    }

    @Override
    public JCTree visitParenthesized(ParenthesizedTree parenthesizedTree, P p) {
        JCTree.JCParens jCParens = (JCTree.JCParens)parenthesizedTree;
        JCTree.JCExpression jCExpression = this.copy(jCParens.expr, p);
        return this.M.at(jCParens.pos).Parens(jCExpression);
    }

    @Override
    public JCTree visitReturn(ReturnTree returnTree, P p) {
        JCTree.JCReturn jCReturn = (JCTree.JCReturn)returnTree;
        JCTree.JCExpression jCExpression = this.copy(jCReturn.expr, p);
        return this.M.at(jCReturn.pos).Return(jCExpression);
    }

    @Override
    public JCTree visitMemberSelect(MemberSelectTree memberSelectTree, P p) {
        JCTree.JCFieldAccess jCFieldAccess = (JCTree.JCFieldAccess)memberSelectTree;
        JCTree.JCExpression jCExpression = this.copy(jCFieldAccess.selected, p);
        return this.M.at(jCFieldAccess.pos).Select(jCExpression, jCFieldAccess.name);
    }

    @Override
    public JCTree visitMemberReference(MemberReferenceTree memberReferenceTree, P p) {
        JCTree.JCMemberReference jCMemberReference = (JCTree.JCMemberReference)memberReferenceTree;
        JCTree.JCExpression jCExpression = this.copy(jCMemberReference.expr, p);
        List<JCTree.JCExpression> list = this.copy(jCMemberReference.typeargs, p);
        return this.M.at(jCMemberReference.pos).Reference(jCMemberReference.mode, jCMemberReference.name, jCExpression, list);
    }

    @Override
    public JCTree visitEmptyStatement(EmptyStatementTree emptyStatementTree, P p) {
        JCTree.JCSkip jCSkip = (JCTree.JCSkip)emptyStatementTree;
        return this.M.at(jCSkip.pos).Skip();
    }

    @Override
    public JCTree visitSwitch(SwitchTree switchTree, P p) {
        JCTree.JCSwitch jCSwitch = (JCTree.JCSwitch)switchTree;
        JCTree.JCExpression jCExpression = this.copy(jCSwitch.selector, p);
        List<JCTree.JCCase> list = this.copy(jCSwitch.cases, p);
        return this.M.at(jCSwitch.pos).Switch(jCExpression, list);
    }

    @Override
    public JCTree visitSynchronized(SynchronizedTree synchronizedTree, P p) {
        JCTree.JCSynchronized jCSynchronized = (JCTree.JCSynchronized)synchronizedTree;
        JCTree.JCExpression jCExpression = this.copy(jCSynchronized.lock, p);
        JCTree.JCBlock jCBlock = this.copy(jCSynchronized.body, p);
        return this.M.at(jCSynchronized.pos).Synchronized(jCExpression, jCBlock);
    }

    @Override
    public JCTree visitThrow(ThrowTree throwTree, P p) {
        JCTree.JCThrow jCThrow = (JCTree.JCThrow)throwTree;
        JCTree.JCExpression jCExpression = this.copy(jCThrow.expr, p);
        return this.M.at(jCThrow.pos).Throw(jCExpression);
    }

    @Override
    public JCTree visitCompilationUnit(CompilationUnitTree compilationUnitTree, P p) {
        JCTree.JCCompilationUnit jCCompilationUnit = (JCTree.JCCompilationUnit)compilationUnitTree;
        List<JCTree.JCAnnotation> list = this.copy(jCCompilationUnit.packageAnnotations, p);
        JCTree.JCExpression jCExpression = this.copy(jCCompilationUnit.pid, p);
        List<JCTree> list2 = this.copy(jCCompilationUnit.defs, p);
        return this.M.at(jCCompilationUnit.pos).TopLevel(list, jCExpression, list2);
    }

    @Override
    public JCTree visitTry(TryTree tryTree, P p) {
        JCTree.JCTry jCTry = (JCTree.JCTry)tryTree;
        List<JCTree> list = this.copy(jCTry.resources, p);
        JCTree.JCBlock jCBlock = this.copy(jCTry.body, p);
        List<JCTree.JCCatch> list2 = this.copy(jCTry.catchers, p);
        JCTree.JCBlock jCBlock2 = this.copy(jCTry.finalizer, p);
        return this.M.at(jCTry.pos).Try(list, jCBlock, list2, jCBlock2);
    }

    @Override
    public JCTree visitParameterizedType(ParameterizedTypeTree parameterizedTypeTree, P p) {
        JCTree.JCTypeApply jCTypeApply = (JCTree.JCTypeApply)parameterizedTypeTree;
        JCTree.JCExpression jCExpression = this.copy(jCTypeApply.clazz, p);
        List<JCTree.JCExpression> list = this.copy(jCTypeApply.arguments, p);
        return this.M.at(jCTypeApply.pos).TypeApply(jCExpression, list);
    }

    @Override
    public JCTree visitUnionType(UnionTypeTree unionTypeTree, P p) {
        JCTree.JCTypeUnion jCTypeUnion = (JCTree.JCTypeUnion)unionTypeTree;
        List<JCTree.JCExpression> list = this.copy(jCTypeUnion.alternatives, p);
        return this.M.at(jCTypeUnion.pos).TypeUnion(list);
    }

    @Override
    public JCTree visitIntersectionType(IntersectionTypeTree intersectionTypeTree, P p) {
        JCTree.JCTypeIntersection jCTypeIntersection = (JCTree.JCTypeIntersection)intersectionTypeTree;
        List<JCTree.JCExpression> list = this.copy(jCTypeIntersection.bounds, p);
        return this.M.at(jCTypeIntersection.pos).TypeIntersection(list);
    }

    @Override
    public JCTree visitArrayType(ArrayTypeTree arrayTypeTree, P p) {
        JCTree.JCArrayTypeTree jCArrayTypeTree = (JCTree.JCArrayTypeTree)arrayTypeTree;
        JCTree.JCExpression jCExpression = this.copy(jCArrayTypeTree.elemtype, p);
        return this.M.at(jCArrayTypeTree.pos).TypeArray(jCExpression);
    }

    @Override
    public JCTree visitTypeCast(TypeCastTree typeCastTree, P p) {
        JCTree.JCTypeCast jCTypeCast = (JCTree.JCTypeCast)typeCastTree;
        JCTree jCTree = this.copy(jCTypeCast.clazz, p);
        JCTree.JCExpression jCExpression = this.copy(jCTypeCast.expr, p);
        return this.M.at(jCTypeCast.pos).TypeCast(jCTree, jCExpression);
    }

    @Override
    public JCTree visitPrimitiveType(PrimitiveTypeTree primitiveTypeTree, P p) {
        JCTree.JCPrimitiveTypeTree jCPrimitiveTypeTree = (JCTree.JCPrimitiveTypeTree)primitiveTypeTree;
        return this.M.at(jCPrimitiveTypeTree.pos).TypeIdent(jCPrimitiveTypeTree.typetag);
    }

    @Override
    public JCTree visitTypeParameter(TypeParameterTree typeParameterTree, P p) {
        JCTree.JCTypeParameter jCTypeParameter = (JCTree.JCTypeParameter)typeParameterTree;
        List<JCTree.JCAnnotation> list = this.copy(jCTypeParameter.annotations, p);
        List<JCTree.JCExpression> list2 = this.copy(jCTypeParameter.bounds, p);
        return this.M.at(jCTypeParameter.pos).TypeParameter(jCTypeParameter.name, list2, list);
    }

    @Override
    public JCTree visitInstanceOf(InstanceOfTree instanceOfTree, P p) {
        JCTree.JCInstanceOf jCInstanceOf = (JCTree.JCInstanceOf)instanceOfTree;
        JCTree.JCExpression jCExpression = this.copy(jCInstanceOf.expr, p);
        JCTree jCTree = this.copy(jCInstanceOf.clazz, p);
        return this.M.at(jCInstanceOf.pos).TypeTest(jCExpression, jCTree);
    }

    @Override
    public JCTree visitUnary(UnaryTree unaryTree, P p) {
        JCTree.JCUnary jCUnary = (JCTree.JCUnary)unaryTree;
        JCTree.JCExpression jCExpression = this.copy(jCUnary.arg, p);
        return this.M.at(jCUnary.pos).Unary(jCUnary.getTag(), jCExpression);
    }

    @Override
    public JCTree visitVariable(VariableTree variableTree, P p) {
        JCTree.JCVariableDecl jCVariableDecl = (JCTree.JCVariableDecl)variableTree;
        JCTree.JCModifiers jCModifiers = this.copy(jCVariableDecl.mods, p);
        JCTree.JCExpression jCExpression = this.copy(jCVariableDecl.vartype, p);
        if (jCVariableDecl.nameexpr == null) {
            JCTree.JCExpression jCExpression2 = this.copy(jCVariableDecl.init, p);
            return this.M.at(jCVariableDecl.pos).VarDef(jCModifiers, jCVariableDecl.name, jCExpression, jCExpression2);
        }
        JCTree.JCExpression jCExpression3 = this.copy(jCVariableDecl.nameexpr, p);
        return this.M.at(jCVariableDecl.pos).ReceiverVarDef(jCModifiers, jCExpression3, jCExpression);
    }

    @Override
    public JCTree visitWhileLoop(WhileLoopTree whileLoopTree, P p) {
        JCTree.JCWhileLoop jCWhileLoop = (JCTree.JCWhileLoop)whileLoopTree;
        JCTree.JCStatement jCStatement = this.copy(jCWhileLoop.body, p);
        JCTree.JCExpression jCExpression = this.copy(jCWhileLoop.cond, p);
        return this.M.at(jCWhileLoop.pos).WhileLoop(jCExpression, jCStatement);
    }

    @Override
    public JCTree visitWildcard(WildcardTree wildcardTree, P p) {
        JCTree.JCWildcard jCWildcard = (JCTree.JCWildcard)wildcardTree;
        JCTree.TypeBoundKind typeBoundKind = this.M.at(jCWildcard.kind.pos).TypeBoundKind(jCWildcard.kind.kind);
        JCTree jCTree = this.copy(jCWildcard.inner, p);
        return this.M.at(jCWildcard.pos).Wildcard(typeBoundKind, jCTree);
    }

    @Override
    public JCTree visitOther(Tree tree, P p) {
        JCTree jCTree = (JCTree)tree;
        switch (jCTree.getTag()) {
            case LETEXPR: {
                JCTree.LetExpr letExpr = (JCTree.LetExpr)tree;
                List<JCTree.JCVariableDecl> list = this.copy(letExpr.defs, p);
                JCTree jCTree2 = this.copy(letExpr.expr, p);
                return this.M.at(letExpr.pos).LetExpr(list, jCTree2);
            }
        }
        throw new AssertionError((Object)("unknown tree tag: " + (Object)((Object)jCTree.getTag())));
    }
}

