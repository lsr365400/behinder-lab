/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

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
import com.sun.source.tree.TryTree;
import com.sun.source.tree.TypeCastTree;
import com.sun.source.tree.TypeParameterTree;
import com.sun.source.tree.UnaryTree;
import com.sun.source.tree.UnionTypeTree;
import com.sun.source.tree.VariableTree;
import com.sun.source.tree.WhileLoopTree;
import com.sun.source.tree.WildcardTree;
import jdk.Exported;

@Exported
public interface TreeVisitor<R, P> {
    public R visitAnnotatedType(AnnotatedTypeTree var1, P var2);

    public R visitAnnotation(AnnotationTree var1, P var2);

    public R visitMethodInvocation(MethodInvocationTree var1, P var2);

    public R visitAssert(AssertTree var1, P var2);

    public R visitAssignment(AssignmentTree var1, P var2);

    public R visitCompoundAssignment(CompoundAssignmentTree var1, P var2);

    public R visitBinary(BinaryTree var1, P var2);

    public R visitBlock(BlockTree var1, P var2);

    public R visitBreak(BreakTree var1, P var2);

    public R visitCase(CaseTree var1, P var2);

    public R visitCatch(CatchTree var1, P var2);

    public R visitClass(ClassTree var1, P var2);

    public R visitConditionalExpression(ConditionalExpressionTree var1, P var2);

    public R visitContinue(ContinueTree var1, P var2);

    public R visitDoWhileLoop(DoWhileLoopTree var1, P var2);

    public R visitErroneous(ErroneousTree var1, P var2);

    public R visitExpressionStatement(ExpressionStatementTree var1, P var2);

    public R visitEnhancedForLoop(EnhancedForLoopTree var1, P var2);

    public R visitForLoop(ForLoopTree var1, P var2);

    public R visitIdentifier(IdentifierTree var1, P var2);

    public R visitIf(IfTree var1, P var2);

    public R visitImport(ImportTree var1, P var2);

    public R visitArrayAccess(ArrayAccessTree var1, P var2);

    public R visitLabeledStatement(LabeledStatementTree var1, P var2);

    public R visitLiteral(LiteralTree var1, P var2);

    public R visitMethod(MethodTree var1, P var2);

    public R visitModifiers(ModifiersTree var1, P var2);

    public R visitNewArray(NewArrayTree var1, P var2);

    public R visitNewClass(NewClassTree var1, P var2);

    public R visitLambdaExpression(LambdaExpressionTree var1, P var2);

    public R visitParenthesized(ParenthesizedTree var1, P var2);

    public R visitReturn(ReturnTree var1, P var2);

    public R visitMemberSelect(MemberSelectTree var1, P var2);

    public R visitMemberReference(MemberReferenceTree var1, P var2);

    public R visitEmptyStatement(EmptyStatementTree var1, P var2);

    public R visitSwitch(SwitchTree var1, P var2);

    public R visitSynchronized(SynchronizedTree var1, P var2);

    public R visitThrow(ThrowTree var1, P var2);

    public R visitCompilationUnit(CompilationUnitTree var1, P var2);

    public R visitTry(TryTree var1, P var2);

    public R visitParameterizedType(ParameterizedTypeTree var1, P var2);

    public R visitUnionType(UnionTypeTree var1, P var2);

    public R visitIntersectionType(IntersectionTypeTree var1, P var2);

    public R visitArrayType(ArrayTypeTree var1, P var2);

    public R visitTypeCast(TypeCastTree var1, P var2);

    public R visitPrimitiveType(PrimitiveTypeTree var1, P var2);

    public R visitTypeParameter(TypeParameterTree var1, P var2);

    public R visitInstanceOf(InstanceOfTree var1, P var2);

    public R visitUnary(UnaryTree var1, P var2);

    public R visitVariable(VariableTree var1, P var2);

    public R visitWhileLoop(WhileLoopTree var1, P var2);

    public R visitWildcard(WildcardTree var1, P var2);

    public R visitOther(Tree var1, P var2);
}

