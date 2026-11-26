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
import com.sun.source.tree.ExpressionTree;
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
import com.sun.source.tree.StatementTree;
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
import com.sun.tools.javac.code.Attribute;
import com.sun.tools.javac.code.BoundKind;
import com.sun.tools.javac.code.Flags;
import com.sun.tools.javac.code.Scope;
import com.sun.tools.javac.code.Symbol;
import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.code.TypeTag;
import com.sun.tools.javac.code.Types;
import com.sun.tools.javac.tree.DocCommentTable;
import com.sun.tools.javac.tree.EndPosTable;
import com.sun.tools.javac.tree.Pretty;
import com.sun.tools.javac.tree.TreeInfo;
import com.sun.tools.javac.util.Assert;
import com.sun.tools.javac.util.JCDiagnostic;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.ListBuffer;
import com.sun.tools.javac.util.Name;
import com.sun.tools.javac.util.Position;
import java.io.IOException;
import java.io.StringWriter;
import java.util.Set;
import javax.lang.model.element.Modifier;
import javax.lang.model.type.TypeKind;
import javax.tools.JavaFileObject;

public abstract class JCTree
implements Tree,
Cloneable,
JCDiagnostic.DiagnosticPosition {
    public int pos;
    public Type type;

    public abstract Tag getTag();

    public boolean hasTag(Tag tag) {
        return tag == this.getTag();
    }

    public String toString() {
        StringWriter stringWriter = new StringWriter();
        try {
            new Pretty(stringWriter, false).printExpr(this);
        } catch (IOException iOException) {
            throw new AssertionError((Object)iOException);
        }
        return stringWriter.toString();
    }

    public JCTree setPos(int n) {
        this.pos = n;
        return this;
    }

    public JCTree setType(Type type) {
        this.type = type;
        return this;
    }

    public abstract void accept(Visitor var1);

    @Override
    public abstract <R, D> R accept(TreeVisitor<R, D> var1, D var2);

    public Object clone() {
        try {
            return super.clone();
        } catch (CloneNotSupportedException cloneNotSupportedException) {
            throw new RuntimeException(cloneNotSupportedException);
        }
    }

    public JCDiagnostic.DiagnosticPosition pos() {
        return this;
    }

    @Override
    public JCTree getTree() {
        return this;
    }

    @Override
    public int getStartPosition() {
        return TreeInfo.getStartPos(this);
    }

    @Override
    public int getPreferredPosition() {
        return this.pos;
    }

    @Override
    public int getEndPosition(EndPosTable endPosTable) {
        return TreeInfo.getEndPos(this, endPosTable);
    }

    public static interface Factory {
        public JCCompilationUnit TopLevel(List<JCAnnotation> var1, JCExpression var2, List<JCTree> var3);

        public JCImport Import(JCTree var1, boolean var2);

        public JCClassDecl ClassDef(JCModifiers var1, Name var2, List<JCTypeParameter> var3, JCExpression var4, List<JCExpression> var5, List<JCTree> var6);

        public JCMethodDecl MethodDef(JCModifiers var1, Name var2, JCExpression var3, List<JCTypeParameter> var4, JCVariableDecl var5, List<JCVariableDecl> var6, List<JCExpression> var7, JCBlock var8, JCExpression var9);

        public JCVariableDecl VarDef(JCModifiers var1, Name var2, JCExpression var3, JCExpression var4);

        public JCSkip Skip();

        public JCBlock Block(long var1, List<JCStatement> var3);

        public JCDoWhileLoop DoLoop(JCStatement var1, JCExpression var2);

        public JCWhileLoop WhileLoop(JCExpression var1, JCStatement var2);

        public JCForLoop ForLoop(List<JCStatement> var1, JCExpression var2, List<JCExpressionStatement> var3, JCStatement var4);

        public JCEnhancedForLoop ForeachLoop(JCVariableDecl var1, JCExpression var2, JCStatement var3);

        public JCLabeledStatement Labelled(Name var1, JCStatement var2);

        public JCSwitch Switch(JCExpression var1, List<JCCase> var2);

        public JCCase Case(JCExpression var1, List<JCStatement> var2);

        public JCSynchronized Synchronized(JCExpression var1, JCBlock var2);

        public JCTry Try(JCBlock var1, List<JCCatch> var2, JCBlock var3);

        public JCTry Try(List<JCTree> var1, JCBlock var2, List<JCCatch> var3, JCBlock var4);

        public JCCatch Catch(JCVariableDecl var1, JCBlock var2);

        public JCConditional Conditional(JCExpression var1, JCExpression var2, JCExpression var3);

        public JCIf If(JCExpression var1, JCStatement var2, JCStatement var3);

        public JCExpressionStatement Exec(JCExpression var1);

        public JCBreak Break(Name var1);

        public JCContinue Continue(Name var1);

        public JCReturn Return(JCExpression var1);

        public JCThrow Throw(JCExpression var1);

        public JCAssert Assert(JCExpression var1, JCExpression var2);

        public JCMethodInvocation Apply(List<JCExpression> var1, JCExpression var2, List<JCExpression> var3);

        public JCNewClass NewClass(JCExpression var1, List<JCExpression> var2, JCExpression var3, List<JCExpression> var4, JCClassDecl var5);

        public JCNewArray NewArray(JCExpression var1, List<JCExpression> var2, List<JCExpression> var3);

        public JCParens Parens(JCExpression var1);

        public JCAssign Assign(JCExpression var1, JCExpression var2);

        public JCAssignOp Assignop(Tag var1, JCTree var2, JCTree var3);

        public JCUnary Unary(Tag var1, JCExpression var2);

        public JCBinary Binary(Tag var1, JCExpression var2, JCExpression var3);

        public JCTypeCast TypeCast(JCTree var1, JCExpression var2);

        public JCInstanceOf TypeTest(JCExpression var1, JCTree var2);

        public JCArrayAccess Indexed(JCExpression var1, JCExpression var2);

        public JCFieldAccess Select(JCExpression var1, Name var2);

        public JCIdent Ident(Name var1);

        public JCLiteral Literal(TypeTag var1, Object var2);

        public JCPrimitiveTypeTree TypeIdent(TypeTag var1);

        public JCArrayTypeTree TypeArray(JCExpression var1);

        public JCTypeApply TypeApply(JCExpression var1, List<JCExpression> var2);

        public JCTypeParameter TypeParameter(Name var1, List<JCExpression> var2);

        public JCWildcard Wildcard(TypeBoundKind var1, JCTree var2);

        public TypeBoundKind TypeBoundKind(BoundKind var1);

        public JCAnnotation Annotation(JCTree var1, List<JCExpression> var2);

        public JCModifiers Modifiers(long var1, List<JCAnnotation> var3);

        public JCErroneous Erroneous(List<? extends JCTree> var1);

        public LetExpr LetExpr(List<JCVariableDecl> var1, JCTree var2);
    }

    public static class JCAnnotatedType
    extends JCExpression
    implements AnnotatedTypeTree {
        public List<JCAnnotation> annotations;
        public JCExpression underlyingType;

        protected JCAnnotatedType(List<JCAnnotation> list, JCExpression jCExpression) {
            Assert.check(list != null && list.nonEmpty());
            this.annotations = list;
            this.underlyingType = jCExpression;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitAnnotatedType(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.ANNOTATED_TYPE;
        }

        public List<JCAnnotation> getAnnotations() {
            return this.annotations;
        }

        @Override
        public JCExpression getUnderlyingType() {
            return this.underlyingType;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitAnnotatedType(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.ANNOTATED_TYPE;
        }
    }

    public static class JCAnnotation
    extends JCExpression
    implements AnnotationTree {
        private Tag tag;
        public JCTree annotationType;
        public List<JCExpression> args;
        public Attribute.Compound attribute;

        protected JCAnnotation(Tag tag, JCTree jCTree, List<JCExpression> list) {
            this.tag = tag;
            this.annotationType = jCTree;
            this.args = list;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitAnnotation(this);
        }

        @Override
        public Tree.Kind getKind() {
            return TreeInfo.tagToKind(this.getTag());
        }

        @Override
        public JCTree getAnnotationType() {
            return this.annotationType;
        }

        public List<JCExpression> getArguments() {
            return this.args;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitAnnotation(this, d);
        }

        @Override
        public Tag getTag() {
            return this.tag;
        }
    }

    public static class JCArrayAccess
    extends JCExpression
    implements ArrayAccessTree {
        public JCExpression indexed;
        public JCExpression index;

        protected JCArrayAccess(JCExpression jCExpression, JCExpression jCExpression2) {
            this.indexed = jCExpression;
            this.index = jCExpression2;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitIndexed(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.ARRAY_ACCESS;
        }

        @Override
        public JCExpression getExpression() {
            return this.indexed;
        }

        @Override
        public JCExpression getIndex() {
            return this.index;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitArrayAccess(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.INDEXED;
        }
    }

    public static class JCArrayTypeTree
    extends JCExpression
    implements ArrayTypeTree {
        public JCExpression elemtype;

        protected JCArrayTypeTree(JCExpression jCExpression) {
            this.elemtype = jCExpression;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitTypeArray(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.ARRAY_TYPE;
        }

        @Override
        public JCTree getType() {
            return this.elemtype;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitArrayType(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.TYPEARRAY;
        }
    }

    public static class JCAssert
    extends JCStatement
    implements AssertTree {
        public JCExpression cond;
        public JCExpression detail;

        protected JCAssert(JCExpression jCExpression, JCExpression jCExpression2) {
            this.cond = jCExpression;
            this.detail = jCExpression2;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitAssert(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.ASSERT;
        }

        @Override
        public JCExpression getCondition() {
            return this.cond;
        }

        @Override
        public JCExpression getDetail() {
            return this.detail;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitAssert(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.ASSERT;
        }
    }

    public static class JCAssign
    extends JCExpression
    implements AssignmentTree {
        public JCExpression lhs;
        public JCExpression rhs;

        protected JCAssign(JCExpression jCExpression, JCExpression jCExpression2) {
            this.lhs = jCExpression;
            this.rhs = jCExpression2;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitAssign(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.ASSIGNMENT;
        }

        @Override
        public JCExpression getVariable() {
            return this.lhs;
        }

        @Override
        public JCExpression getExpression() {
            return this.rhs;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitAssignment(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.ASSIGN;
        }
    }

    public static class JCAssignOp
    extends JCExpression
    implements CompoundAssignmentTree {
        private Tag opcode;
        public JCExpression lhs;
        public JCExpression rhs;
        public Symbol operator;

        protected JCAssignOp(Tag tag, JCTree jCTree, JCTree jCTree2, Symbol symbol) {
            this.opcode = tag;
            this.lhs = (JCExpression)jCTree;
            this.rhs = (JCExpression)jCTree2;
            this.operator = symbol;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitAssignop(this);
        }

        @Override
        public Tree.Kind getKind() {
            return TreeInfo.tagToKind(this.getTag());
        }

        @Override
        public JCExpression getVariable() {
            return this.lhs;
        }

        @Override
        public JCExpression getExpression() {
            return this.rhs;
        }

        public Symbol getOperator() {
            return this.operator;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitCompoundAssignment(this, d);
        }

        @Override
        public Tag getTag() {
            return this.opcode;
        }
    }

    public static class JCBinary
    extends JCExpression
    implements BinaryTree {
        private Tag opcode;
        public JCExpression lhs;
        public JCExpression rhs;
        public Symbol operator;

        protected JCBinary(Tag tag, JCExpression jCExpression, JCExpression jCExpression2, Symbol symbol) {
            this.opcode = tag;
            this.lhs = jCExpression;
            this.rhs = jCExpression2;
            this.operator = symbol;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitBinary(this);
        }

        @Override
        public Tree.Kind getKind() {
            return TreeInfo.tagToKind(this.getTag());
        }

        @Override
        public JCExpression getLeftOperand() {
            return this.lhs;
        }

        @Override
        public JCExpression getRightOperand() {
            return this.rhs;
        }

        public Symbol getOperator() {
            return this.operator;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitBinary(this, d);
        }

        @Override
        public Tag getTag() {
            return this.opcode;
        }
    }

    public static class JCBlock
    extends JCStatement
    implements BlockTree {
        public long flags;
        public List<JCStatement> stats;
        public int endpos = -1;

        protected JCBlock(long l, List<JCStatement> list) {
            this.stats = list;
            this.flags = l;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitBlock(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.BLOCK;
        }

        public List<JCStatement> getStatements() {
            return this.stats;
        }

        @Override
        public boolean isStatic() {
            return (this.flags & 8L) != 0L;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitBlock(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.BLOCK;
        }
    }

    public static class JCBreak
    extends JCStatement
    implements BreakTree {
        public Name label;
        public JCTree target;

        protected JCBreak(Name name, JCTree jCTree) {
            this.label = name;
            this.target = jCTree;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitBreak(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.BREAK;
        }

        @Override
        public Name getLabel() {
            return this.label;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitBreak(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.BREAK;
        }
    }

    public static class JCCase
    extends JCStatement
    implements CaseTree {
        public JCExpression pat;
        public List<JCStatement> stats;

        protected JCCase(JCExpression jCExpression, List<JCStatement> list) {
            this.pat = jCExpression;
            this.stats = list;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitCase(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.CASE;
        }

        @Override
        public JCExpression getExpression() {
            return this.pat;
        }

        public List<JCStatement> getStatements() {
            return this.stats;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitCase(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.CASE;
        }
    }

    public static class JCCatch
    extends JCTree
    implements CatchTree {
        public JCVariableDecl param;
        public JCBlock body;

        protected JCCatch(JCVariableDecl jCVariableDecl, JCBlock jCBlock) {
            this.param = jCVariableDecl;
            this.body = jCBlock;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitCatch(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.CATCH;
        }

        @Override
        public JCVariableDecl getParameter() {
            return this.param;
        }

        @Override
        public JCBlock getBlock() {
            return this.body;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitCatch(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.CATCH;
        }
    }

    public static class JCClassDecl
    extends JCStatement
    implements ClassTree {
        public JCModifiers mods;
        public Name name;
        public List<JCTypeParameter> typarams;
        public JCExpression extending;
        public List<JCExpression> implementing;
        public List<JCTree> defs;
        public Symbol.ClassSymbol sym;

        protected JCClassDecl(JCModifiers jCModifiers, Name name, List<JCTypeParameter> list, JCExpression jCExpression, List<JCExpression> list2, List<JCTree> list3, Symbol.ClassSymbol classSymbol) {
            this.mods = jCModifiers;
            this.name = name;
            this.typarams = list;
            this.extending = jCExpression;
            this.implementing = list2;
            this.defs = list3;
            this.sym = classSymbol;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitClassDef(this);
        }

        @Override
        public Tree.Kind getKind() {
            if ((this.mods.flags & 0x2000L) != 0L) {
                return Tree.Kind.ANNOTATION_TYPE;
            }
            if ((this.mods.flags & 0x200L) != 0L) {
                return Tree.Kind.INTERFACE;
            }
            if ((this.mods.flags & 0x4000L) != 0L) {
                return Tree.Kind.ENUM;
            }
            return Tree.Kind.CLASS;
        }

        @Override
        public JCModifiers getModifiers() {
            return this.mods;
        }

        @Override
        public Name getSimpleName() {
            return this.name;
        }

        public List<JCTypeParameter> getTypeParameters() {
            return this.typarams;
        }

        @Override
        public JCExpression getExtendsClause() {
            return this.extending;
        }

        public List<JCExpression> getImplementsClause() {
            return this.implementing;
        }

        public List<JCTree> getMembers() {
            return this.defs;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitClass(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.CLASSDEF;
        }
    }

    public static class JCCompilationUnit
    extends JCTree
    implements CompilationUnitTree {
        public List<JCAnnotation> packageAnnotations;
        public JCExpression pid;
        public List<JCTree> defs;
        public JavaFileObject sourcefile;
        public Symbol.PackageSymbol packge;
        public Scope.ImportScope namedImportScope;
        public Scope.StarImportScope starImportScope;
        public Position.LineMap lineMap = null;
        public DocCommentTable docComments = null;
        public EndPosTable endPositions = null;

        protected JCCompilationUnit(List<JCAnnotation> list, JCExpression jCExpression, List<JCTree> list2, JavaFileObject javaFileObject, Symbol.PackageSymbol packageSymbol, Scope.ImportScope importScope, Scope.StarImportScope starImportScope) {
            this.packageAnnotations = list;
            this.pid = jCExpression;
            this.defs = list2;
            this.sourcefile = javaFileObject;
            this.packge = packageSymbol;
            this.namedImportScope = importScope;
            this.starImportScope = starImportScope;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitTopLevel(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.COMPILATION_UNIT;
        }

        public List<JCAnnotation> getPackageAnnotations() {
            return this.packageAnnotations;
        }

        public List<JCImport> getImports() {
            ListBuffer<JCImport> listBuffer = new ListBuffer<JCImport>();
            for (JCTree jCTree : this.defs) {
                if (jCTree.hasTag(Tag.IMPORT)) {
                    listBuffer.append((JCImport)jCTree);
                    continue;
                }
                if (jCTree.hasTag(Tag.SKIP)) continue;
                break;
            }
            return listBuffer.toList();
        }

        @Override
        public JCExpression getPackageName() {
            return this.pid;
        }

        @Override
        public JavaFileObject getSourceFile() {
            return this.sourcefile;
        }

        @Override
        public Position.LineMap getLineMap() {
            return this.lineMap;
        }

        public List<JCTree> getTypeDecls() {
            List<JCTree> list = this.defs;
            while (!list.isEmpty() && ((JCTree)list.head).hasTag(Tag.IMPORT)) {
                list = list.tail;
            }
            return list;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitCompilationUnit(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.TOPLEVEL;
        }
    }

    public static class JCConditional
    extends JCPolyExpression
    implements ConditionalExpressionTree {
        public JCExpression cond;
        public JCExpression truepart;
        public JCExpression falsepart;

        protected JCConditional(JCExpression jCExpression, JCExpression jCExpression2, JCExpression jCExpression3) {
            this.cond = jCExpression;
            this.truepart = jCExpression2;
            this.falsepart = jCExpression3;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitConditional(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.CONDITIONAL_EXPRESSION;
        }

        @Override
        public JCExpression getCondition() {
            return this.cond;
        }

        @Override
        public JCExpression getTrueExpression() {
            return this.truepart;
        }

        @Override
        public JCExpression getFalseExpression() {
            return this.falsepart;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitConditionalExpression(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.CONDEXPR;
        }
    }

    public static class JCContinue
    extends JCStatement
    implements ContinueTree {
        public Name label;
        public JCTree target;

        protected JCContinue(Name name, JCTree jCTree) {
            this.label = name;
            this.target = jCTree;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitContinue(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.CONTINUE;
        }

        @Override
        public Name getLabel() {
            return this.label;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitContinue(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.CONTINUE;
        }
    }

    public static class JCDoWhileLoop
    extends JCStatement
    implements DoWhileLoopTree {
        public JCStatement body;
        public JCExpression cond;

        protected JCDoWhileLoop(JCStatement jCStatement, JCExpression jCExpression) {
            this.body = jCStatement;
            this.cond = jCExpression;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitDoLoop(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.DO_WHILE_LOOP;
        }

        @Override
        public JCExpression getCondition() {
            return this.cond;
        }

        @Override
        public JCStatement getStatement() {
            return this.body;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitDoWhileLoop(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.DOLOOP;
        }
    }

    public static class JCEnhancedForLoop
    extends JCStatement
    implements EnhancedForLoopTree {
        public JCVariableDecl var;
        public JCExpression expr;
        public JCStatement body;

        protected JCEnhancedForLoop(JCVariableDecl jCVariableDecl, JCExpression jCExpression, JCStatement jCStatement) {
            this.var = jCVariableDecl;
            this.expr = jCExpression;
            this.body = jCStatement;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitForeachLoop(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.ENHANCED_FOR_LOOP;
        }

        @Override
        public JCVariableDecl getVariable() {
            return this.var;
        }

        @Override
        public JCExpression getExpression() {
            return this.expr;
        }

        @Override
        public JCStatement getStatement() {
            return this.body;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitEnhancedForLoop(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.FOREACHLOOP;
        }
    }

    public static class JCErroneous
    extends JCExpression
    implements ErroneousTree {
        public List<? extends JCTree> errs;

        protected JCErroneous(List<? extends JCTree> list) {
            this.errs = list;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitErroneous(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.ERRONEOUS;
        }

        public List<? extends JCTree> getErrorTrees() {
            return this.errs;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitErroneous(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.ERRONEOUS;
        }
    }

    public static abstract class JCExpression
    extends JCTree
    implements ExpressionTree {
        @Override
        public JCExpression setType(Type type) {
            super.setType(type);
            return this;
        }

        @Override
        public JCExpression setPos(int n) {
            super.setPos(n);
            return this;
        }

        public boolean isPoly() {
            return false;
        }

        public boolean isStandalone() {
            return true;
        }
    }

    public static class JCExpressionStatement
    extends JCStatement
    implements ExpressionStatementTree {
        public JCExpression expr;

        protected JCExpressionStatement(JCExpression jCExpression) {
            this.expr = jCExpression;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitExec(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.EXPRESSION_STATEMENT;
        }

        @Override
        public JCExpression getExpression() {
            return this.expr;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitExpressionStatement(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.EXEC;
        }

        @Override
        public String toString() {
            StringWriter stringWriter = new StringWriter();
            try {
                new Pretty(stringWriter, false).printStat(this);
            } catch (IOException iOException) {
                throw new AssertionError((Object)iOException);
            }
            return stringWriter.toString();
        }
    }

    public static class JCFieldAccess
    extends JCExpression
    implements MemberSelectTree {
        public JCExpression selected;
        public Name name;
        public Symbol sym;

        protected JCFieldAccess(JCExpression jCExpression, Name name, Symbol symbol) {
            this.selected = jCExpression;
            this.name = name;
            this.sym = symbol;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitSelect(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.MEMBER_SELECT;
        }

        @Override
        public JCExpression getExpression() {
            return this.selected;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitMemberSelect(this, d);
        }

        @Override
        public Name getIdentifier() {
            return this.name;
        }

        @Override
        public Tag getTag() {
            return Tag.SELECT;
        }
    }

    public static class JCForLoop
    extends JCStatement
    implements ForLoopTree {
        public List<JCStatement> init;
        public JCExpression cond;
        public List<JCExpressionStatement> step;
        public JCStatement body;

        protected JCForLoop(List<JCStatement> list, JCExpression jCExpression, List<JCExpressionStatement> list2, JCStatement jCStatement) {
            this.init = list;
            this.cond = jCExpression;
            this.step = list2;
            this.body = jCStatement;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitForLoop(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.FOR_LOOP;
        }

        @Override
        public JCExpression getCondition() {
            return this.cond;
        }

        @Override
        public JCStatement getStatement() {
            return this.body;
        }

        public List<JCStatement> getInitializer() {
            return this.init;
        }

        public List<JCExpressionStatement> getUpdate() {
            return this.step;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitForLoop(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.FORLOOP;
        }
    }

    public static abstract class JCFunctionalExpression
    extends JCPolyExpression {
        public List<Type> targets;

        public JCFunctionalExpression() {
            this.polyKind = JCPolyExpression.PolyKind.POLY;
        }

        public Type getDescriptorType(Types types) {
            return this.targets.nonEmpty() ? types.findDescriptorType((Type)this.targets.head) : types.createErrorType(null);
        }
    }

    public static class JCIdent
    extends JCExpression
    implements IdentifierTree {
        public Name name;
        public Symbol sym;

        protected JCIdent(Name name, Symbol symbol) {
            this.name = name;
            this.sym = symbol;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitIdent(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.IDENTIFIER;
        }

        @Override
        public Name getName() {
            return this.name;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitIdentifier(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.IDENT;
        }
    }

    public static class JCIf
    extends JCStatement
    implements IfTree {
        public JCExpression cond;
        public JCStatement thenpart;
        public JCStatement elsepart;

        protected JCIf(JCExpression jCExpression, JCStatement jCStatement, JCStatement jCStatement2) {
            this.cond = jCExpression;
            this.thenpart = jCStatement;
            this.elsepart = jCStatement2;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitIf(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.IF;
        }

        @Override
        public JCExpression getCondition() {
            return this.cond;
        }

        @Override
        public JCStatement getThenStatement() {
            return this.thenpart;
        }

        @Override
        public JCStatement getElseStatement() {
            return this.elsepart;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitIf(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.IF;
        }
    }

    public static class JCImport
    extends JCTree
    implements ImportTree {
        public boolean staticImport;
        public JCTree qualid;

        protected JCImport(JCTree jCTree, boolean bl) {
            this.qualid = jCTree;
            this.staticImport = bl;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitImport(this);
        }

        @Override
        public boolean isStatic() {
            return this.staticImport;
        }

        @Override
        public JCTree getQualifiedIdentifier() {
            return this.qualid;
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.IMPORT;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitImport(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.IMPORT;
        }
    }

    public static class JCInstanceOf
    extends JCExpression
    implements InstanceOfTree {
        public JCExpression expr;
        public JCTree clazz;

        protected JCInstanceOf(JCExpression jCExpression, JCTree jCTree) {
            this.expr = jCExpression;
            this.clazz = jCTree;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitTypeTest(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.INSTANCE_OF;
        }

        @Override
        public JCTree getType() {
            return this.clazz;
        }

        @Override
        public JCExpression getExpression() {
            return this.expr;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitInstanceOf(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.TYPETEST;
        }
    }

    public static class JCLabeledStatement
    extends JCStatement
    implements LabeledStatementTree {
        public Name label;
        public JCStatement body;

        protected JCLabeledStatement(Name name, JCStatement jCStatement) {
            this.label = name;
            this.body = jCStatement;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitLabelled(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.LABELED_STATEMENT;
        }

        @Override
        public Name getLabel() {
            return this.label;
        }

        @Override
        public JCStatement getStatement() {
            return this.body;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitLabeledStatement(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.LABELLED;
        }
    }

    public static class JCLambda
    extends JCFunctionalExpression
    implements LambdaExpressionTree {
        public List<JCVariableDecl> params;
        public JCTree body;
        public boolean canCompleteNormally = true;
        public ParameterKind paramKind;

        public JCLambda(List<JCVariableDecl> list, JCTree jCTree) {
            this.params = list;
            this.body = jCTree;
            this.paramKind = list.isEmpty() || ((JCVariableDecl)list.head).vartype != null ? ParameterKind.EXPLICIT : ParameterKind.IMPLICIT;
        }

        @Override
        public Tag getTag() {
            return Tag.LAMBDA;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitLambda(this);
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitLambdaExpression(this, d);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.LAMBDA_EXPRESSION;
        }

        @Override
        public JCTree getBody() {
            return this.body;
        }

        @Override
        public java.util.List<? extends VariableTree> getParameters() {
            return this.params;
        }

        @Override
        public JCLambda setType(Type type) {
            super.setType(type);
            return this;
        }

        @Override
        public LambdaExpressionTree.BodyKind getBodyKind() {
            return this.body.hasTag(Tag.BLOCK) ? LambdaExpressionTree.BodyKind.STATEMENT : LambdaExpressionTree.BodyKind.EXPRESSION;
        }

        public static enum ParameterKind {
            IMPLICIT,
            EXPLICIT;

        }
    }

    public static class JCLiteral
    extends JCExpression
    implements LiteralTree {
        public TypeTag typetag;
        public Object value;

        protected JCLiteral(TypeTag typeTag, Object object) {
            this.typetag = typeTag;
            this.value = object;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitLiteral(this);
        }

        @Override
        public Tree.Kind getKind() {
            return this.typetag.getKindLiteral();
        }

        @Override
        public Object getValue() {
            switch (this.typetag) {
                case BOOLEAN: {
                    int n = (Integer)this.value;
                    return n != 0;
                }
                case CHAR: {
                    int n = (Integer)this.value;
                    char c = (char)n;
                    if (c != n) {
                        throw new AssertionError((Object)"bad value for char literal");
                    }
                    return Character.valueOf(c);
                }
            }
            return this.value;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitLiteral(this, d);
        }

        @Override
        public JCLiteral setType(Type type) {
            super.setType(type);
            return this;
        }

        @Override
        public Tag getTag() {
            return Tag.LITERAL;
        }
    }

    public static class JCMemberReference
    extends JCFunctionalExpression
    implements MemberReferenceTree {
        public MemberReferenceTree.ReferenceMode mode;
        public ReferenceKind kind;
        public Name name;
        public JCExpression expr;
        public List<JCExpression> typeargs;
        public Symbol sym;
        public Type varargsElement;
        public JCPolyExpression.PolyKind refPolyKind;
        public boolean ownerAccessible;
        public OverloadKind overloadKind;

        protected JCMemberReference(MemberReferenceTree.ReferenceMode referenceMode, Name name, JCExpression jCExpression, List<JCExpression> list) {
            this.mode = referenceMode;
            this.name = name;
            this.expr = jCExpression;
            this.typeargs = list;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitReference(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.MEMBER_REFERENCE;
        }

        @Override
        public MemberReferenceTree.ReferenceMode getMode() {
            return this.mode;
        }

        @Override
        public JCExpression getQualifierExpression() {
            return this.expr;
        }

        @Override
        public Name getName() {
            return this.name;
        }

        public List<JCExpression> getTypeArguments() {
            return this.typeargs;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitMemberReference(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.REFERENCE;
        }

        public boolean hasKind(ReferenceKind referenceKind) {
            return this.kind == referenceKind;
        }

        public static enum OverloadKind {
            OVERLOADED,
            UNOVERLOADED;

        }

        public static enum ReferenceKind {
            SUPER(MemberReferenceTree.ReferenceMode.INVOKE, false),
            UNBOUND(MemberReferenceTree.ReferenceMode.INVOKE, true),
            STATIC(MemberReferenceTree.ReferenceMode.INVOKE, false),
            BOUND(MemberReferenceTree.ReferenceMode.INVOKE, false),
            IMPLICIT_INNER(MemberReferenceTree.ReferenceMode.NEW, false),
            TOPLEVEL(MemberReferenceTree.ReferenceMode.NEW, false),
            ARRAY_CTOR(MemberReferenceTree.ReferenceMode.NEW, false);

            final MemberReferenceTree.ReferenceMode mode;
            final boolean unbound;

            private ReferenceKind(MemberReferenceTree.ReferenceMode referenceMode, boolean bl) {
                this.mode = referenceMode;
                this.unbound = bl;
            }

            public boolean isUnbound() {
                return this.unbound;
            }
        }
    }

    public static class JCMethodDecl
    extends JCTree
    implements MethodTree {
        public JCModifiers mods;
        public Name name;
        public JCExpression restype;
        public List<JCTypeParameter> typarams;
        public JCVariableDecl recvparam;
        public List<JCVariableDecl> params;
        public List<JCExpression> thrown;
        public JCBlock body;
        public JCExpression defaultValue;
        public Symbol.MethodSymbol sym;

        protected JCMethodDecl(JCModifiers jCModifiers, Name name, JCExpression jCExpression, List<JCTypeParameter> list, JCVariableDecl jCVariableDecl, List<JCVariableDecl> list2, List<JCExpression> list3, JCBlock jCBlock, JCExpression jCExpression2, Symbol.MethodSymbol methodSymbol) {
            this.mods = jCModifiers;
            this.name = name;
            this.restype = jCExpression;
            this.typarams = list;
            this.params = list2;
            this.recvparam = jCVariableDecl;
            this.thrown = list3;
            this.body = jCBlock;
            this.defaultValue = jCExpression2;
            this.sym = methodSymbol;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitMethodDef(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.METHOD;
        }

        @Override
        public JCModifiers getModifiers() {
            return this.mods;
        }

        @Override
        public Name getName() {
            return this.name;
        }

        @Override
        public JCTree getReturnType() {
            return this.restype;
        }

        public List<JCTypeParameter> getTypeParameters() {
            return this.typarams;
        }

        public List<JCVariableDecl> getParameters() {
            return this.params;
        }

        @Override
        public JCVariableDecl getReceiverParameter() {
            return this.recvparam;
        }

        public List<JCExpression> getThrows() {
            return this.thrown;
        }

        @Override
        public JCBlock getBody() {
            return this.body;
        }

        @Override
        public JCTree getDefaultValue() {
            return this.defaultValue;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitMethod(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.METHODDEF;
        }
    }

    public static class JCMethodInvocation
    extends JCPolyExpression
    implements MethodInvocationTree {
        public List<JCExpression> typeargs;
        public JCExpression meth;
        public List<JCExpression> args;
        public Type varargsElement;

        protected JCMethodInvocation(List<JCExpression> list, JCExpression jCExpression, List<JCExpression> list2) {
            this.typeargs = list == null ? List.nil() : list;
            this.meth = jCExpression;
            this.args = list2;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitApply(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.METHOD_INVOCATION;
        }

        public List<JCExpression> getTypeArguments() {
            return this.typeargs;
        }

        @Override
        public JCExpression getMethodSelect() {
            return this.meth;
        }

        public List<JCExpression> getArguments() {
            return this.args;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitMethodInvocation(this, d);
        }

        @Override
        public JCMethodInvocation setType(Type type) {
            super.setType(type);
            return this;
        }

        @Override
        public Tag getTag() {
            return Tag.APPLY;
        }
    }

    public static class JCModifiers
    extends JCTree
    implements ModifiersTree {
        public long flags;
        public List<JCAnnotation> annotations;

        protected JCModifiers(long l, List<JCAnnotation> list) {
            this.flags = l;
            this.annotations = list;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitModifiers(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.MODIFIERS;
        }

        @Override
        public Set<Modifier> getFlags() {
            return Flags.asModifierSet(this.flags);
        }

        public List<JCAnnotation> getAnnotations() {
            return this.annotations;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitModifiers(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.MODIFIERS;
        }
    }

    public static class JCNewArray
    extends JCExpression
    implements NewArrayTree {
        public JCExpression elemtype;
        public List<JCExpression> dims;
        public List<JCAnnotation> annotations;
        public List<List<JCAnnotation>> dimAnnotations;
        public List<JCExpression> elems;

        protected JCNewArray(JCExpression jCExpression, List<JCExpression> list, List<JCExpression> list2) {
            this.elemtype = jCExpression;
            this.dims = list;
            this.annotations = List.nil();
            this.dimAnnotations = List.nil();
            this.elems = list2;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitNewArray(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.NEW_ARRAY;
        }

        @Override
        public JCExpression getType() {
            return this.elemtype;
        }

        public List<JCExpression> getDimensions() {
            return this.dims;
        }

        public List<JCExpression> getInitializers() {
            return this.elems;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitNewArray(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.NEWARRAY;
        }

        public List<JCAnnotation> getAnnotations() {
            return this.annotations;
        }

        public List<List<JCAnnotation>> getDimAnnotations() {
            return this.dimAnnotations;
        }
    }

    public static class JCNewClass
    extends JCPolyExpression
    implements NewClassTree {
        public JCExpression encl;
        public List<JCExpression> typeargs;
        public JCExpression clazz;
        public List<JCExpression> args;
        public JCClassDecl def;
        public Symbol constructor;
        public Type varargsElement;
        public Type constructorType;

        protected JCNewClass(JCExpression jCExpression, List<JCExpression> list, JCExpression jCExpression2, List<JCExpression> list2, JCClassDecl jCClassDecl) {
            this.encl = jCExpression;
            this.typeargs = list == null ? List.nil() : list;
            this.clazz = jCExpression2;
            this.args = list2;
            this.def = jCClassDecl;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitNewClass(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.NEW_CLASS;
        }

        @Override
        public JCExpression getEnclosingExpression() {
            return this.encl;
        }

        public List<JCExpression> getTypeArguments() {
            return this.typeargs;
        }

        @Override
        public JCExpression getIdentifier() {
            return this.clazz;
        }

        public List<JCExpression> getArguments() {
            return this.args;
        }

        @Override
        public JCClassDecl getClassBody() {
            return this.def;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitNewClass(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.NEWCLASS;
        }
    }

    public static class JCParens
    extends JCExpression
    implements ParenthesizedTree {
        public JCExpression expr;

        protected JCParens(JCExpression jCExpression) {
            this.expr = jCExpression;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitParens(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.PARENTHESIZED;
        }

        @Override
        public JCExpression getExpression() {
            return this.expr;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitParenthesized(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.PARENS;
        }
    }

    public static abstract class JCPolyExpression
    extends JCExpression {
        public PolyKind polyKind;

        @Override
        public boolean isPoly() {
            return this.polyKind == PolyKind.POLY;
        }

        @Override
        public boolean isStandalone() {
            return this.polyKind == PolyKind.STANDALONE;
        }

        public static enum PolyKind {
            STANDALONE,
            POLY;

        }
    }

    public static class JCPrimitiveTypeTree
    extends JCExpression
    implements PrimitiveTypeTree {
        public TypeTag typetag;

        protected JCPrimitiveTypeTree(TypeTag typeTag) {
            this.typetag = typeTag;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitTypeIdent(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.PRIMITIVE_TYPE;
        }

        @Override
        public TypeKind getPrimitiveTypeKind() {
            return this.typetag.getPrimitiveTypeKind();
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitPrimitiveType(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.TYPEIDENT;
        }
    }

    public static class JCReturn
    extends JCStatement
    implements ReturnTree {
        public JCExpression expr;

        protected JCReturn(JCExpression jCExpression) {
            this.expr = jCExpression;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitReturn(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.RETURN;
        }

        @Override
        public JCExpression getExpression() {
            return this.expr;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitReturn(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.RETURN;
        }
    }

    public static class JCSkip
    extends JCStatement
    implements EmptyStatementTree {
        protected JCSkip() {
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitSkip(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.EMPTY_STATEMENT;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitEmptyStatement(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.SKIP;
        }
    }

    public static abstract class JCStatement
    extends JCTree
    implements StatementTree {
        @Override
        public JCStatement setType(Type type) {
            super.setType(type);
            return this;
        }

        @Override
        public JCStatement setPos(int n) {
            super.setPos(n);
            return this;
        }
    }

    public static class JCSwitch
    extends JCStatement
    implements SwitchTree {
        public JCExpression selector;
        public List<JCCase> cases;

        protected JCSwitch(JCExpression jCExpression, List<JCCase> list) {
            this.selector = jCExpression;
            this.cases = list;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitSwitch(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.SWITCH;
        }

        @Override
        public JCExpression getExpression() {
            return this.selector;
        }

        public List<JCCase> getCases() {
            return this.cases;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitSwitch(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.SWITCH;
        }
    }

    public static class JCSynchronized
    extends JCStatement
    implements SynchronizedTree {
        public JCExpression lock;
        public JCBlock body;

        protected JCSynchronized(JCExpression jCExpression, JCBlock jCBlock) {
            this.lock = jCExpression;
            this.body = jCBlock;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitSynchronized(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.SYNCHRONIZED;
        }

        @Override
        public JCExpression getExpression() {
            return this.lock;
        }

        @Override
        public JCBlock getBlock() {
            return this.body;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitSynchronized(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.SYNCHRONIZED;
        }
    }

    public static class JCThrow
    extends JCStatement
    implements ThrowTree {
        public JCExpression expr;

        protected JCThrow(JCExpression jCExpression) {
            this.expr = jCExpression;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitThrow(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.THROW;
        }

        @Override
        public JCExpression getExpression() {
            return this.expr;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitThrow(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.THROW;
        }
    }

    public static class JCTry
    extends JCStatement
    implements TryTree {
        public JCBlock body;
        public List<JCCatch> catchers;
        public JCBlock finalizer;
        public List<JCTree> resources;
        public boolean finallyCanCompleteNormally;

        protected JCTry(List<JCTree> list, JCBlock jCBlock, List<JCCatch> list2, JCBlock jCBlock2) {
            this.body = jCBlock;
            this.catchers = list2;
            this.finalizer = jCBlock2;
            this.resources = list;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitTry(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.TRY;
        }

        @Override
        public JCBlock getBlock() {
            return this.body;
        }

        public List<JCCatch> getCatches() {
            return this.catchers;
        }

        @Override
        public JCBlock getFinallyBlock() {
            return this.finalizer;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitTry(this, d);
        }

        public List<JCTree> getResources() {
            return this.resources;
        }

        @Override
        public Tag getTag() {
            return Tag.TRY;
        }
    }

    public static class JCTypeApply
    extends JCExpression
    implements ParameterizedTypeTree {
        public JCExpression clazz;
        public List<JCExpression> arguments;

        protected JCTypeApply(JCExpression jCExpression, List<JCExpression> list) {
            this.clazz = jCExpression;
            this.arguments = list;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitTypeApply(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.PARAMETERIZED_TYPE;
        }

        @Override
        public JCTree getType() {
            return this.clazz;
        }

        public List<JCExpression> getTypeArguments() {
            return this.arguments;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitParameterizedType(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.TYPEAPPLY;
        }
    }

    public static class JCTypeCast
    extends JCExpression
    implements TypeCastTree {
        public JCTree clazz;
        public JCExpression expr;

        protected JCTypeCast(JCTree jCTree, JCExpression jCExpression) {
            this.clazz = jCTree;
            this.expr = jCExpression;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitTypeCast(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.TYPE_CAST;
        }

        @Override
        public JCTree getType() {
            return this.clazz;
        }

        @Override
        public JCExpression getExpression() {
            return this.expr;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitTypeCast(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.TYPECAST;
        }
    }

    public static class JCTypeIntersection
    extends JCExpression
    implements IntersectionTypeTree {
        public List<JCExpression> bounds;

        protected JCTypeIntersection(List<JCExpression> list) {
            this.bounds = list;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitTypeIntersection(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.INTERSECTION_TYPE;
        }

        public List<JCExpression> getBounds() {
            return this.bounds;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitIntersectionType(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.TYPEINTERSECTION;
        }
    }

    public static class JCTypeParameter
    extends JCTree
    implements TypeParameterTree {
        public Name name;
        public List<JCExpression> bounds;
        public List<JCAnnotation> annotations;

        protected JCTypeParameter(Name name, List<JCExpression> list, List<JCAnnotation> list2) {
            this.name = name;
            this.bounds = list;
            this.annotations = list2;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitTypeParameter(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.TYPE_PARAMETER;
        }

        @Override
        public Name getName() {
            return this.name;
        }

        public List<JCExpression> getBounds() {
            return this.bounds;
        }

        public List<JCAnnotation> getAnnotations() {
            return this.annotations;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitTypeParameter(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.TYPEPARAMETER;
        }
    }

    public static class JCTypeUnion
    extends JCExpression
    implements UnionTypeTree {
        public List<JCExpression> alternatives;

        protected JCTypeUnion(List<JCExpression> list) {
            this.alternatives = list;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitTypeUnion(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.UNION_TYPE;
        }

        public List<JCExpression> getTypeAlternatives() {
            return this.alternatives;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitUnionType(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.TYPEUNION;
        }
    }

    public static class JCUnary
    extends JCExpression
    implements UnaryTree {
        private Tag opcode;
        public JCExpression arg;
        public Symbol operator;

        protected JCUnary(Tag tag, JCExpression jCExpression) {
            this.opcode = tag;
            this.arg = jCExpression;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitUnary(this);
        }

        @Override
        public Tree.Kind getKind() {
            return TreeInfo.tagToKind(this.getTag());
        }

        @Override
        public JCExpression getExpression() {
            return this.arg;
        }

        public Symbol getOperator() {
            return this.operator;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitUnary(this, d);
        }

        @Override
        public Tag getTag() {
            return this.opcode;
        }

        public void setTag(Tag tag) {
            this.opcode = tag;
        }
    }

    public static class JCVariableDecl
    extends JCStatement
    implements VariableTree {
        public JCModifiers mods;
        public Name name;
        public JCExpression nameexpr;
        public JCExpression vartype;
        public JCExpression init;
        public Symbol.VarSymbol sym;

        protected JCVariableDecl(JCModifiers jCModifiers, Name name, JCExpression jCExpression, JCExpression jCExpression2, Symbol.VarSymbol varSymbol) {
            this.mods = jCModifiers;
            this.name = name;
            this.vartype = jCExpression;
            this.init = jCExpression2;
            this.sym = varSymbol;
        }

        protected JCVariableDecl(JCModifiers jCModifiers, JCExpression jCExpression, JCExpression jCExpression2) {
            this(jCModifiers, null, jCExpression2, null, null);
            this.nameexpr = jCExpression;
            this.name = jCExpression.hasTag(Tag.IDENT) ? ((JCIdent)jCExpression).name : ((JCFieldAccess)jCExpression).name;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitVarDef(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.VARIABLE;
        }

        @Override
        public JCModifiers getModifiers() {
            return this.mods;
        }

        @Override
        public Name getName() {
            return this.name;
        }

        @Override
        public JCExpression getNameExpression() {
            return this.nameexpr;
        }

        @Override
        public JCTree getType() {
            return this.vartype;
        }

        @Override
        public JCExpression getInitializer() {
            return this.init;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitVariable(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.VARDEF;
        }
    }

    public static class JCWhileLoop
    extends JCStatement
    implements WhileLoopTree {
        public JCExpression cond;
        public JCStatement body;

        protected JCWhileLoop(JCExpression jCExpression, JCStatement jCStatement) {
            this.cond = jCExpression;
            this.body = jCStatement;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitWhileLoop(this);
        }

        @Override
        public Tree.Kind getKind() {
            return Tree.Kind.WHILE_LOOP;
        }

        @Override
        public JCExpression getCondition() {
            return this.cond;
        }

        @Override
        public JCStatement getStatement() {
            return this.body;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitWhileLoop(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.WHILELOOP;
        }
    }

    public static class JCWildcard
    extends JCExpression
    implements WildcardTree {
        public TypeBoundKind kind;
        public JCTree inner;

        protected JCWildcard(TypeBoundKind typeBoundKind, JCTree jCTree) {
            typeBoundKind.getClass();
            this.kind = typeBoundKind;
            this.inner = jCTree;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitWildcard(this);
        }

        @Override
        public Tree.Kind getKind() {
            switch (this.kind.kind) {
                case UNBOUND: {
                    return Tree.Kind.UNBOUNDED_WILDCARD;
                }
                case EXTENDS: {
                    return Tree.Kind.EXTENDS_WILDCARD;
                }
                case SUPER: {
                    return Tree.Kind.SUPER_WILDCARD;
                }
            }
            throw new AssertionError((Object)("Unknown wildcard bound " + this.kind));
        }

        @Override
        public JCTree getBound() {
            return this.inner;
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            return treeVisitor.visitWildcard(this, d);
        }

        @Override
        public Tag getTag() {
            return Tag.WILDCARD;
        }
    }

    public static class LetExpr
    extends JCExpression {
        public List<JCVariableDecl> defs;
        public JCTree expr;

        protected LetExpr(List<JCVariableDecl> list, JCTree jCTree) {
            this.defs = list;
            this.expr = jCTree;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitLetExpr(this);
        }

        @Override
        public Tree.Kind getKind() {
            throw new AssertionError((Object)"LetExpr is not part of a public API");
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            throw new AssertionError((Object)"LetExpr is not part of a public API");
        }

        @Override
        public Tag getTag() {
            return Tag.LETEXPR;
        }
    }

    public static enum Tag {
        NO_TAG,
        TOPLEVEL,
        IMPORT,
        CLASSDEF,
        METHODDEF,
        VARDEF,
        SKIP,
        BLOCK,
        DOLOOP,
        WHILELOOP,
        FORLOOP,
        FOREACHLOOP,
        LABELLED,
        SWITCH,
        CASE,
        SYNCHRONIZED,
        TRY,
        CATCH,
        CONDEXPR,
        IF,
        EXEC,
        BREAK,
        CONTINUE,
        RETURN,
        THROW,
        ASSERT,
        APPLY,
        NEWCLASS,
        NEWARRAY,
        LAMBDA,
        PARENS,
        ASSIGN,
        TYPECAST,
        TYPETEST,
        INDEXED,
        SELECT,
        REFERENCE,
        IDENT,
        LITERAL,
        TYPEIDENT,
        TYPEARRAY,
        TYPEAPPLY,
        TYPEUNION,
        TYPEINTERSECTION,
        TYPEPARAMETER,
        WILDCARD,
        TYPEBOUNDKIND,
        ANNOTATION,
        TYPE_ANNOTATION,
        MODIFIERS,
        ANNOTATED_TYPE,
        ERRONEOUS,
        POS,
        NEG,
        NOT,
        COMPL,
        PREINC,
        PREDEC,
        POSTINC,
        POSTDEC,
        NULLCHK,
        OR,
        AND,
        BITOR,
        BITXOR,
        BITAND,
        EQ,
        NE,
        LT,
        GT,
        LE,
        GE,
        SL,
        SR,
        USR,
        PLUS,
        MINUS,
        MUL,
        DIV,
        MOD,
        BITOR_ASG(BITOR),
        BITXOR_ASG(BITXOR),
        BITAND_ASG(BITAND),
        SL_ASG(SL),
        SR_ASG(SR),
        USR_ASG(USR),
        PLUS_ASG(PLUS),
        MINUS_ASG(MINUS),
        MUL_ASG(MUL),
        DIV_ASG(DIV),
        MOD_ASG(MOD),
        LETEXPR;

        private final Tag noAssignTag;
        private static final int numberOfOperators;

        private Tag(Tag tag) {
            this.noAssignTag = tag;
        }

        private Tag() {
            this(null);
        }

        public static int getNumberOfOperators() {
            return numberOfOperators;
        }

        public Tag noAssignOp() {
            if (this.noAssignTag != null) {
                return this.noAssignTag;
            }
            throw new AssertionError((Object)"noAssignOp() method is not available for non assignment tags");
        }

        public boolean isPostUnaryOp() {
            return this == POSTINC || this == POSTDEC;
        }

        public boolean isIncOrDecUnaryOp() {
            return this == PREINC || this == PREDEC || this == POSTINC || this == POSTDEC;
        }

        public boolean isAssignop() {
            return this.noAssignTag != null;
        }

        public int operatorIndex() {
            return this.ordinal() - POS.ordinal();
        }

        static {
            numberOfOperators = MOD.ordinal() - POS.ordinal() + 1;
        }
    }

    public static class TypeBoundKind
    extends JCTree {
        public BoundKind kind;

        protected TypeBoundKind(BoundKind boundKind) {
            this.kind = boundKind;
        }

        @Override
        public void accept(Visitor visitor) {
            visitor.visitTypeBoundKind(this);
        }

        @Override
        public Tree.Kind getKind() {
            throw new AssertionError((Object)"TypeBoundKind is not part of a public API");
        }

        @Override
        public <R, D> R accept(TreeVisitor<R, D> treeVisitor, D d) {
            throw new AssertionError((Object)"TypeBoundKind is not part of a public API");
        }

        @Override
        public Tag getTag() {
            return Tag.TYPEBOUNDKIND;
        }
    }

    public static abstract class Visitor {
        public void visitTopLevel(JCCompilationUnit jCCompilationUnit) {
            this.visitTree(jCCompilationUnit);
        }

        public void visitImport(JCImport jCImport) {
            this.visitTree(jCImport);
        }

        public void visitClassDef(JCClassDecl jCClassDecl) {
            this.visitTree(jCClassDecl);
        }

        public void visitMethodDef(JCMethodDecl jCMethodDecl) {
            this.visitTree(jCMethodDecl);
        }

        public void visitVarDef(JCVariableDecl jCVariableDecl) {
            this.visitTree(jCVariableDecl);
        }

        public void visitSkip(JCSkip jCSkip) {
            this.visitTree(jCSkip);
        }

        public void visitBlock(JCBlock jCBlock) {
            this.visitTree(jCBlock);
        }

        public void visitDoLoop(JCDoWhileLoop jCDoWhileLoop) {
            this.visitTree(jCDoWhileLoop);
        }

        public void visitWhileLoop(JCWhileLoop jCWhileLoop) {
            this.visitTree(jCWhileLoop);
        }

        public void visitForLoop(JCForLoop jCForLoop) {
            this.visitTree(jCForLoop);
        }

        public void visitForeachLoop(JCEnhancedForLoop jCEnhancedForLoop) {
            this.visitTree(jCEnhancedForLoop);
        }

        public void visitLabelled(JCLabeledStatement jCLabeledStatement) {
            this.visitTree(jCLabeledStatement);
        }

        public void visitSwitch(JCSwitch jCSwitch) {
            this.visitTree(jCSwitch);
        }

        public void visitCase(JCCase jCCase) {
            this.visitTree(jCCase);
        }

        public void visitSynchronized(JCSynchronized jCSynchronized) {
            this.visitTree(jCSynchronized);
        }

        public void visitTry(JCTry jCTry) {
            this.visitTree(jCTry);
        }

        public void visitCatch(JCCatch jCCatch) {
            this.visitTree(jCCatch);
        }

        public void visitConditional(JCConditional jCConditional) {
            this.visitTree(jCConditional);
        }

        public void visitIf(JCIf jCIf) {
            this.visitTree(jCIf);
        }

        public void visitExec(JCExpressionStatement jCExpressionStatement) {
            this.visitTree(jCExpressionStatement);
        }

        public void visitBreak(JCBreak jCBreak) {
            this.visitTree(jCBreak);
        }

        public void visitContinue(JCContinue jCContinue) {
            this.visitTree(jCContinue);
        }

        public void visitReturn(JCReturn jCReturn) {
            this.visitTree(jCReturn);
        }

        public void visitThrow(JCThrow jCThrow) {
            this.visitTree(jCThrow);
        }

        public void visitAssert(JCAssert jCAssert) {
            this.visitTree(jCAssert);
        }

        public void visitApply(JCMethodInvocation jCMethodInvocation) {
            this.visitTree(jCMethodInvocation);
        }

        public void visitNewClass(JCNewClass jCNewClass) {
            this.visitTree(jCNewClass);
        }

        public void visitNewArray(JCNewArray jCNewArray) {
            this.visitTree(jCNewArray);
        }

        public void visitLambda(JCLambda jCLambda) {
            this.visitTree(jCLambda);
        }

        public void visitParens(JCParens jCParens) {
            this.visitTree(jCParens);
        }

        public void visitAssign(JCAssign jCAssign) {
            this.visitTree(jCAssign);
        }

        public void visitAssignop(JCAssignOp jCAssignOp) {
            this.visitTree(jCAssignOp);
        }

        public void visitUnary(JCUnary jCUnary) {
            this.visitTree(jCUnary);
        }

        public void visitBinary(JCBinary jCBinary) {
            this.visitTree(jCBinary);
        }

        public void visitTypeCast(JCTypeCast jCTypeCast) {
            this.visitTree(jCTypeCast);
        }

        public void visitTypeTest(JCInstanceOf jCInstanceOf) {
            this.visitTree(jCInstanceOf);
        }

        public void visitIndexed(JCArrayAccess jCArrayAccess) {
            this.visitTree(jCArrayAccess);
        }

        public void visitSelect(JCFieldAccess jCFieldAccess) {
            this.visitTree(jCFieldAccess);
        }

        public void visitReference(JCMemberReference jCMemberReference) {
            this.visitTree(jCMemberReference);
        }

        public void visitIdent(JCIdent jCIdent) {
            this.visitTree(jCIdent);
        }

        public void visitLiteral(JCLiteral jCLiteral) {
            this.visitTree(jCLiteral);
        }

        public void visitTypeIdent(JCPrimitiveTypeTree jCPrimitiveTypeTree) {
            this.visitTree(jCPrimitiveTypeTree);
        }

        public void visitTypeArray(JCArrayTypeTree jCArrayTypeTree) {
            this.visitTree(jCArrayTypeTree);
        }

        public void visitTypeApply(JCTypeApply jCTypeApply) {
            this.visitTree(jCTypeApply);
        }

        public void visitTypeUnion(JCTypeUnion jCTypeUnion) {
            this.visitTree(jCTypeUnion);
        }

        public void visitTypeIntersection(JCTypeIntersection jCTypeIntersection) {
            this.visitTree(jCTypeIntersection);
        }

        public void visitTypeParameter(JCTypeParameter jCTypeParameter) {
            this.visitTree(jCTypeParameter);
        }

        public void visitWildcard(JCWildcard jCWildcard) {
            this.visitTree(jCWildcard);
        }

        public void visitTypeBoundKind(TypeBoundKind typeBoundKind) {
            this.visitTree(typeBoundKind);
        }

        public void visitAnnotation(JCAnnotation jCAnnotation) {
            this.visitTree(jCAnnotation);
        }

        public void visitModifiers(JCModifiers jCModifiers) {
            this.visitTree(jCModifiers);
        }

        public void visitAnnotatedType(JCAnnotatedType jCAnnotatedType) {
            this.visitTree(jCAnnotatedType);
        }

        public void visitErroneous(JCErroneous jCErroneous) {
            this.visitTree(jCErroneous);
        }

        public void visitLetExpr(LetExpr letExpr) {
            this.visitTree(letExpr);
        }

        public void visitTree(JCTree jCTree) {
            Assert.error();
        }
    }
}

