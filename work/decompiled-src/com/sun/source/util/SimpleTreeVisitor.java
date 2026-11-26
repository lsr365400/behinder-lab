/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.util;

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
import jdk.Exported;

@Exported
public class SimpleTreeVisitor<R, P>
implements TreeVisitor<R, P> {
    protected final R DEFAULT_VALUE;

    protected SimpleTreeVisitor() {
        this.DEFAULT_VALUE = null;
    }

    protected SimpleTreeVisitor(R r) {
        this.DEFAULT_VALUE = r;
    }

    protected R defaultAction(Tree tree, P p) {
        return this.DEFAULT_VALUE;
    }

    public final R visit(Tree tree, P p) {
        return tree == null ? null : (R)tree.accept(this, p);
    }

    public final R visit(Iterable<? extends Tree> iterable, P p) {
        R r = null;
        if (iterable != null) {
            for (Tree tree : iterable) {
                r = this.visit(tree, p);
            }
        }
        return r;
    }

    @Override
    public R visitCompilationUnit(CompilationUnitTree compilationUnitTree, P p) {
        return this.defaultAction(compilationUnitTree, p);
    }

    @Override
    public R visitImport(ImportTree importTree, P p) {
        return this.defaultAction(importTree, p);
    }

    @Override
    public R visitClass(ClassTree classTree, P p) {
        return this.defaultAction(classTree, p);
    }

    @Override
    public R visitMethod(MethodTree methodTree, P p) {
        return this.defaultAction(methodTree, p);
    }

    @Override
    public R visitVariable(VariableTree variableTree, P p) {
        return this.defaultAction(variableTree, p);
    }

    @Override
    public R visitEmptyStatement(EmptyStatementTree emptyStatementTree, P p) {
        return this.defaultAction(emptyStatementTree, p);
    }

    @Override
    public R visitBlock(BlockTree blockTree, P p) {
        return this.defaultAction(blockTree, p);
    }

    @Override
    public R visitDoWhileLoop(DoWhileLoopTree doWhileLoopTree, P p) {
        return this.defaultAction(doWhileLoopTree, p);
    }

    @Override
    public R visitWhileLoop(WhileLoopTree whileLoopTree, P p) {
        return this.defaultAction(whileLoopTree, p);
    }

    @Override
    public R visitForLoop(ForLoopTree forLoopTree, P p) {
        return this.defaultAction(forLoopTree, p);
    }

    @Override
    public R visitEnhancedForLoop(EnhancedForLoopTree enhancedForLoopTree, P p) {
        return this.defaultAction(enhancedForLoopTree, p);
    }

    @Override
    public R visitLabeledStatement(LabeledStatementTree labeledStatementTree, P p) {
        return this.defaultAction(labeledStatementTree, p);
    }

    @Override
    public R visitSwitch(SwitchTree switchTree, P p) {
        return this.defaultAction(switchTree, p);
    }

    @Override
    public R visitCase(CaseTree caseTree, P p) {
        return this.defaultAction(caseTree, p);
    }

    @Override
    public R visitSynchronized(SynchronizedTree synchronizedTree, P p) {
        return this.defaultAction(synchronizedTree, p);
    }

    @Override
    public R visitTry(TryTree tryTree, P p) {
        return this.defaultAction(tryTree, p);
    }

    @Override
    public R visitCatch(CatchTree catchTree, P p) {
        return this.defaultAction(catchTree, p);
    }

    @Override
    public R visitConditionalExpression(ConditionalExpressionTree conditionalExpressionTree, P p) {
        return this.defaultAction(conditionalExpressionTree, p);
    }

    @Override
    public R visitIf(IfTree ifTree, P p) {
        return this.defaultAction(ifTree, p);
    }

    @Override
    public R visitExpressionStatement(ExpressionStatementTree expressionStatementTree, P p) {
        return this.defaultAction(expressionStatementTree, p);
    }

    @Override
    public R visitBreak(BreakTree breakTree, P p) {
        return this.defaultAction(breakTree, p);
    }

    @Override
    public R visitContinue(ContinueTree continueTree, P p) {
        return this.defaultAction(continueTree, p);
    }

    @Override
    public R visitReturn(ReturnTree returnTree, P p) {
        return this.defaultAction(returnTree, p);
    }

    @Override
    public R visitThrow(ThrowTree throwTree, P p) {
        return this.defaultAction(throwTree, p);
    }

    @Override
    public R visitAssert(AssertTree assertTree, P p) {
        return this.defaultAction(assertTree, p);
    }

    @Override
    public R visitMethodInvocation(MethodInvocationTree methodInvocationTree, P p) {
        return this.defaultAction(methodInvocationTree, p);
    }

    @Override
    public R visitNewClass(NewClassTree newClassTree, P p) {
        return this.defaultAction(newClassTree, p);
    }

    @Override
    public R visitNewArray(NewArrayTree newArrayTree, P p) {
        return this.defaultAction(newArrayTree, p);
    }

    @Override
    public R visitLambdaExpression(LambdaExpressionTree lambdaExpressionTree, P p) {
        return this.defaultAction(lambdaExpressionTree, p);
    }

    @Override
    public R visitParenthesized(ParenthesizedTree parenthesizedTree, P p) {
        return this.defaultAction(parenthesizedTree, p);
    }

    @Override
    public R visitAssignment(AssignmentTree assignmentTree, P p) {
        return this.defaultAction(assignmentTree, p);
    }

    @Override
    public R visitCompoundAssignment(CompoundAssignmentTree compoundAssignmentTree, P p) {
        return this.defaultAction(compoundAssignmentTree, p);
    }

    @Override
    public R visitUnary(UnaryTree unaryTree, P p) {
        return this.defaultAction(unaryTree, p);
    }

    @Override
    public R visitBinary(BinaryTree binaryTree, P p) {
        return this.defaultAction(binaryTree, p);
    }

    @Override
    public R visitTypeCast(TypeCastTree typeCastTree, P p) {
        return this.defaultAction(typeCastTree, p);
    }

    @Override
    public R visitInstanceOf(InstanceOfTree instanceOfTree, P p) {
        return this.defaultAction(instanceOfTree, p);
    }

    @Override
    public R visitArrayAccess(ArrayAccessTree arrayAccessTree, P p) {
        return this.defaultAction(arrayAccessTree, p);
    }

    @Override
    public R visitMemberSelect(MemberSelectTree memberSelectTree, P p) {
        return this.defaultAction(memberSelectTree, p);
    }

    @Override
    public R visitMemberReference(MemberReferenceTree memberReferenceTree, P p) {
        return this.defaultAction(memberReferenceTree, p);
    }

    @Override
    public R visitIdentifier(IdentifierTree identifierTree, P p) {
        return this.defaultAction(identifierTree, p);
    }

    @Override
    public R visitLiteral(LiteralTree literalTree, P p) {
        return this.defaultAction(literalTree, p);
    }

    @Override
    public R visitPrimitiveType(PrimitiveTypeTree primitiveTypeTree, P p) {
        return this.defaultAction(primitiveTypeTree, p);
    }

    @Override
    public R visitArrayType(ArrayTypeTree arrayTypeTree, P p) {
        return this.defaultAction(arrayTypeTree, p);
    }

    @Override
    public R visitParameterizedType(ParameterizedTypeTree parameterizedTypeTree, P p) {
        return this.defaultAction(parameterizedTypeTree, p);
    }

    @Override
    public R visitUnionType(UnionTypeTree unionTypeTree, P p) {
        return this.defaultAction(unionTypeTree, p);
    }

    @Override
    public R visitIntersectionType(IntersectionTypeTree intersectionTypeTree, P p) {
        return this.defaultAction(intersectionTypeTree, p);
    }

    @Override
    public R visitTypeParameter(TypeParameterTree typeParameterTree, P p) {
        return this.defaultAction(typeParameterTree, p);
    }

    @Override
    public R visitWildcard(WildcardTree wildcardTree, P p) {
        return this.defaultAction(wildcardTree, p);
    }

    @Override
    public R visitModifiers(ModifiersTree modifiersTree, P p) {
        return this.defaultAction(modifiersTree, p);
    }

    @Override
    public R visitAnnotation(AnnotationTree annotationTree, P p) {
        return this.defaultAction(annotationTree, p);
    }

    @Override
    public R visitAnnotatedType(AnnotatedTypeTree annotatedTypeTree, P p) {
        return this.defaultAction(annotatedTypeTree, p);
    }

    @Override
    public R visitErroneous(ErroneousTree erroneousTree, P p) {
        return this.defaultAction(erroneousTree, p);
    }

    @Override
    public R visitOther(Tree tree, P p) {
        return this.defaultAction(tree, p);
    }
}

