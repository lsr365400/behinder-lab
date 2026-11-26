/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.javac.tree;

import com.sun.source.doctree.AttributeTree;
import com.sun.source.doctree.AuthorTree;
import com.sun.source.doctree.BlockTagTree;
import com.sun.source.doctree.CommentTree;
import com.sun.source.doctree.DeprecatedTree;
import com.sun.source.doctree.DocCommentTree;
import com.sun.source.doctree.DocRootTree;
import com.sun.source.doctree.DocTree;
import com.sun.source.doctree.DocTreeVisitor;
import com.sun.source.doctree.EndElementTree;
import com.sun.source.doctree.EntityTree;
import com.sun.source.doctree.ErroneousTree;
import com.sun.source.doctree.IdentifierTree;
import com.sun.source.doctree.InheritDocTree;
import com.sun.source.doctree.InlineTagTree;
import com.sun.source.doctree.LinkTree;
import com.sun.source.doctree.LiteralTree;
import com.sun.source.doctree.ParamTree;
import com.sun.source.doctree.ReferenceTree;
import com.sun.source.doctree.ReturnTree;
import com.sun.source.doctree.SeeTree;
import com.sun.source.doctree.SerialDataTree;
import com.sun.source.doctree.SerialFieldTree;
import com.sun.source.doctree.SerialTree;
import com.sun.source.doctree.SinceTree;
import com.sun.source.doctree.StartElementTree;
import com.sun.source.doctree.TextTree;
import com.sun.source.doctree.ThrowsTree;
import com.sun.source.doctree.UnknownBlockTagTree;
import com.sun.source.doctree.UnknownInlineTagTree;
import com.sun.source.doctree.ValueTree;
import com.sun.source.doctree.VersionTree;
import com.sun.tools.javac.parser.Tokens;
import com.sun.tools.javac.tree.DocPretty;
import com.sun.tools.javac.tree.EndPosTable;
import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.util.Assert;
import com.sun.tools.javac.util.DiagnosticSource;
import com.sun.tools.javac.util.JCDiagnostic;
import com.sun.tools.javac.util.List;
import com.sun.tools.javac.util.Name;
import java.io.IOException;
import java.io.StringWriter;
import javax.tools.Diagnostic;
import javax.tools.JavaFileObject;

public abstract class DCTree
implements DocTree {
    public int pos;

    public long getSourcePosition(DCDocComment dCDocComment) {
        return dCDocComment.comment.getSourcePos(this.pos);
    }

    public JCDiagnostic.DiagnosticPosition pos(DCDocComment dCDocComment) {
        return new JCDiagnostic.SimpleDiagnosticPosition(dCDocComment.comment.getSourcePos(this.pos));
    }

    public String toString() {
        StringWriter stringWriter = new StringWriter();
        try {
            new DocPretty(stringWriter).print(this);
        } catch (IOException iOException) {
            throw new AssertionError((Object)iOException);
        }
        return stringWriter.toString();
    }

    public static class DCAttribute
    extends DCTree
    implements AttributeTree {
        public final Name name;
        public final AttributeTree.ValueKind vkind;
        public final List<DCTree> value;

        DCAttribute(Name name, AttributeTree.ValueKind valueKind, List<DCTree> list) {
            Assert.check(valueKind == AttributeTree.ValueKind.EMPTY ? list == null : list != null);
            this.name = name;
            this.vkind = valueKind;
            this.value = list;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.ATTRIBUTE;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitAttribute(this, d);
        }

        @Override
        public Name getName() {
            return this.name;
        }

        @Override
        public AttributeTree.ValueKind getValueKind() {
            return this.vkind;
        }

        public List<DCTree> getValue() {
            return this.value;
        }
    }

    public static class DCAuthor
    extends DCBlockTag
    implements AuthorTree {
        public final List<DCTree> name;

        DCAuthor(List<DCTree> list) {
            this.name = list;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.AUTHOR;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitAuthor(this, d);
        }

        public List<? extends DocTree> getName() {
            return this.name;
        }
    }

    public static abstract class DCBlockTag
    extends DCTree
    implements BlockTagTree {
        @Override
        public String getTagName() {
            return this.getKind().tagName;
        }
    }

    public static class DCComment
    extends DCTree
    implements CommentTree {
        public final String body;

        DCComment(String string) {
            this.body = string;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.COMMENT;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitComment(this, d);
        }

        @Override
        public String getBody() {
            return this.body;
        }
    }

    public static class DCDeprecated
    extends DCBlockTag
    implements DeprecatedTree {
        public final List<DCTree> body;

        DCDeprecated(List<DCTree> list) {
            this.body = list;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.DEPRECATED;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitDeprecated(this, d);
        }

        public List<? extends DocTree> getBody() {
            return this.body;
        }
    }

    public static class DCDocComment
    extends DCTree
    implements DocCommentTree {
        public final Tokens.Comment comment;
        public final List<DCTree> firstSentence;
        public final List<DCTree> body;
        public final List<DCTree> tags;

        public DCDocComment(Tokens.Comment comment, List<DCTree> list, List<DCTree> list2, List<DCTree> list3) {
            this.comment = comment;
            this.firstSentence = list;
            this.body = list2;
            this.tags = list3;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.DOC_COMMENT;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitDocComment(this, d);
        }

        public List<? extends DocTree> getFirstSentence() {
            return this.firstSentence;
        }

        public List<? extends DocTree> getBody() {
            return this.body;
        }

        public List<? extends DocTree> getBlockTags() {
            return this.tags;
        }
    }

    public static class DCDocRoot
    extends DCInlineTag
    implements DocRootTree {
        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.DOC_ROOT;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitDocRoot(this, d);
        }
    }

    public static class DCEndElement
    extends DCTree
    implements EndElementTree {
        public final Name name;

        DCEndElement(Name name) {
            this.name = name;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.END_ELEMENT;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitEndElement(this, d);
        }

        @Override
        public Name getName() {
            return this.name;
        }
    }

    public static abstract class DCEndPosTree<T extends DCEndPosTree<T>>
    extends DCTree {
        private int endPos = -1;

        public int getEndPos(DCDocComment dCDocComment) {
            return dCDocComment.comment.getSourcePos(this.endPos);
        }

        public T setEndPos(int n) {
            this.endPos = n;
            return (T)this;
        }
    }

    public static class DCEntity
    extends DCTree
    implements EntityTree {
        public final Name name;

        DCEntity(Name name) {
            this.name = name;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.ENTITY;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitEntity(this, d);
        }

        @Override
        public Name getName() {
            return this.name;
        }
    }

    public static class DCErroneous
    extends DCTree
    implements ErroneousTree,
    JCDiagnostic.DiagnosticPosition {
        public final String body;
        public final JCDiagnostic diag;

        DCErroneous(String string, JCDiagnostic.Factory factory2, DiagnosticSource diagnosticSource, String string2, Object ... objectArray) {
            this.body = string;
            this.diag = factory2.error(diagnosticSource, this, string2, objectArray);
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.ERRONEOUS;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitErroneous(this, d);
        }

        @Override
        public String getBody() {
            return this.body;
        }

        @Override
        public Diagnostic<JavaFileObject> getDiagnostic() {
            return this.diag;
        }

        @Override
        public JCTree getTree() {
            return null;
        }

        @Override
        public int getStartPosition() {
            return this.pos;
        }

        @Override
        public int getPreferredPosition() {
            return this.pos + this.body.length() - 1;
        }

        @Override
        public int getEndPosition(EndPosTable endPosTable) {
            return this.pos + this.body.length();
        }
    }

    public static class DCIdentifier
    extends DCTree
    implements IdentifierTree {
        public final Name name;

        DCIdentifier(Name name) {
            this.name = name;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.IDENTIFIER;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitIdentifier(this, d);
        }

        @Override
        public Name getName() {
            return this.name;
        }
    }

    public static class DCInheritDoc
    extends DCInlineTag
    implements InheritDocTree {
        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.INHERIT_DOC;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitInheritDoc(this, d);
        }
    }

    public static abstract class DCInlineTag
    extends DCEndPosTree<DCInlineTag>
    implements InlineTagTree {
        @Override
        public String getTagName() {
            return this.getKind().tagName;
        }
    }

    public static class DCLink
    extends DCInlineTag
    implements LinkTree {
        public final DocTree.Kind kind;
        public final DCReference ref;
        public final List<DCTree> label;

        DCLink(DocTree.Kind kind, DCReference dCReference, List<DCTree> list) {
            Assert.check(kind == DocTree.Kind.LINK || kind == DocTree.Kind.LINK_PLAIN);
            this.kind = kind;
            this.ref = dCReference;
            this.label = list;
        }

        @Override
        public DocTree.Kind getKind() {
            return this.kind;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitLink(this, d);
        }

        @Override
        public ReferenceTree getReference() {
            return this.ref;
        }

        public List<? extends DocTree> getLabel() {
            return this.label;
        }
    }

    public static class DCLiteral
    extends DCInlineTag
    implements LiteralTree {
        public final DocTree.Kind kind;
        public final DCText body;

        DCLiteral(DocTree.Kind kind, DCText dCText) {
            Assert.check(kind == DocTree.Kind.CODE || kind == DocTree.Kind.LITERAL);
            this.kind = kind;
            this.body = dCText;
        }

        @Override
        public DocTree.Kind getKind() {
            return this.kind;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitLiteral(this, d);
        }

        @Override
        public DCText getBody() {
            return this.body;
        }
    }

    public static class DCParam
    extends DCBlockTag
    implements ParamTree {
        public final boolean isTypeParameter;
        public final DCIdentifier name;
        public final List<DCTree> description;

        DCParam(boolean bl, DCIdentifier dCIdentifier, List<DCTree> list) {
            this.isTypeParameter = bl;
            this.name = dCIdentifier;
            this.description = list;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.PARAM;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitParam(this, d);
        }

        @Override
        public boolean isTypeParameter() {
            return this.isTypeParameter;
        }

        @Override
        public IdentifierTree getName() {
            return this.name;
        }

        public List<? extends DocTree> getDescription() {
            return this.description;
        }
    }

    public static class DCReference
    extends DCEndPosTree<DCReference>
    implements ReferenceTree {
        public final String signature;
        public final JCTree qualifierExpression;
        public final Name memberName;
        public final List<JCTree> paramTypes;

        DCReference(String string, JCTree jCTree, Name name, List<JCTree> list) {
            this.signature = string;
            this.qualifierExpression = jCTree;
            this.memberName = name;
            this.paramTypes = list;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.REFERENCE;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitReference(this, d);
        }

        @Override
        public String getSignature() {
            return this.signature;
        }
    }

    public static class DCReturn
    extends DCBlockTag
    implements ReturnTree {
        public final List<DCTree> description;

        DCReturn(List<DCTree> list) {
            this.description = list;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.RETURN;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitReturn(this, d);
        }

        public List<? extends DocTree> getDescription() {
            return this.description;
        }
    }

    public static class DCSee
    extends DCBlockTag
    implements SeeTree {
        public final List<DCTree> reference;

        DCSee(List<DCTree> list) {
            this.reference = list;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.SEE;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitSee(this, d);
        }

        public List<? extends DocTree> getReference() {
            return this.reference;
        }
    }

    public static class DCSerial
    extends DCBlockTag
    implements SerialTree {
        public final List<DCTree> description;

        DCSerial(List<DCTree> list) {
            this.description = list;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.SERIAL;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitSerial(this, d);
        }

        public List<? extends DocTree> getDescription() {
            return this.description;
        }
    }

    public static class DCSerialData
    extends DCBlockTag
    implements SerialDataTree {
        public final List<DCTree> description;

        DCSerialData(List<DCTree> list) {
            this.description = list;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.SERIAL_DATA;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitSerialData(this, d);
        }

        public List<? extends DocTree> getDescription() {
            return this.description;
        }
    }

    public static class DCSerialField
    extends DCBlockTag
    implements SerialFieldTree {
        public final DCIdentifier name;
        public final DCReference type;
        public final List<DCTree> description;

        DCSerialField(DCIdentifier dCIdentifier, DCReference dCReference, List<DCTree> list) {
            this.description = list;
            this.name = dCIdentifier;
            this.type = dCReference;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.SERIAL_FIELD;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitSerialField(this, d);
        }

        public List<? extends DocTree> getDescription() {
            return this.description;
        }

        @Override
        public IdentifierTree getName() {
            return this.name;
        }

        @Override
        public ReferenceTree getType() {
            return this.type;
        }
    }

    public static class DCSince
    extends DCBlockTag
    implements SinceTree {
        public final List<DCTree> body;

        DCSince(List<DCTree> list) {
            this.body = list;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.SINCE;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitSince(this, d);
        }

        public List<? extends DocTree> getBody() {
            return this.body;
        }
    }

    public static class DCStartElement
    extends DCEndPosTree<DCStartElement>
    implements StartElementTree {
        public final Name name;
        public final List<DCTree> attrs;
        public final boolean selfClosing;

        DCStartElement(Name name, List<DCTree> list, boolean bl) {
            this.name = name;
            this.attrs = list;
            this.selfClosing = bl;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.START_ELEMENT;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitStartElement(this, d);
        }

        @Override
        public Name getName() {
            return this.name;
        }

        public List<? extends DocTree> getAttributes() {
            return this.attrs;
        }

        @Override
        public boolean isSelfClosing() {
            return this.selfClosing;
        }
    }

    public static class DCText
    extends DCTree
    implements TextTree {
        public final String text;

        DCText(String string) {
            this.text = string;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.TEXT;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitText(this, d);
        }

        @Override
        public String getBody() {
            return this.text;
        }
    }

    public static class DCThrows
    extends DCBlockTag
    implements ThrowsTree {
        public final DocTree.Kind kind;
        public final DCReference name;
        public final List<DCTree> description;

        DCThrows(DocTree.Kind kind, DCReference dCReference, List<DCTree> list) {
            Assert.check(kind == DocTree.Kind.EXCEPTION || kind == DocTree.Kind.THROWS);
            this.kind = kind;
            this.name = dCReference;
            this.description = list;
        }

        @Override
        public DocTree.Kind getKind() {
            return this.kind;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitThrows(this, d);
        }

        @Override
        public ReferenceTree getExceptionName() {
            return this.name;
        }

        public List<? extends DocTree> getDescription() {
            return this.description;
        }
    }

    public static class DCUnknownBlockTag
    extends DCBlockTag
    implements UnknownBlockTagTree {
        public final Name name;
        public final List<DCTree> content;

        DCUnknownBlockTag(Name name, List<DCTree> list) {
            this.name = name;
            this.content = list;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.UNKNOWN_BLOCK_TAG;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitUnknownBlockTag(this, d);
        }

        @Override
        public String getTagName() {
            return this.name.toString();
        }

        public List<? extends DocTree> getContent() {
            return this.content;
        }
    }

    public static class DCUnknownInlineTag
    extends DCInlineTag
    implements UnknownInlineTagTree {
        public final Name name;
        public final List<DCTree> content;

        DCUnknownInlineTag(Name name, List<DCTree> list) {
            this.name = name;
            this.content = list;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.UNKNOWN_INLINE_TAG;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitUnknownInlineTag(this, d);
        }

        @Override
        public String getTagName() {
            return this.name.toString();
        }

        public List<? extends DocTree> getContent() {
            return this.content;
        }
    }

    public static class DCValue
    extends DCInlineTag
    implements ValueTree {
        public final DCReference ref;

        DCValue(DCReference dCReference) {
            this.ref = dCReference;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.VALUE;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitValue(this, d);
        }

        @Override
        public ReferenceTree getReference() {
            return this.ref;
        }
    }

    public static class DCVersion
    extends DCBlockTag
    implements VersionTree {
        public final List<DCTree> body;

        DCVersion(List<DCTree> list) {
            this.body = list;
        }

        @Override
        public DocTree.Kind getKind() {
            return DocTree.Kind.VERSION;
        }

        @Override
        public <R, D> R accept(DocTreeVisitor<R, D> docTreeVisitor, D d) {
            return docTreeVisitor.visitVersion(this, d);
        }

        public List<? extends DocTree> getBody() {
            return this.body;
        }
    }
}

