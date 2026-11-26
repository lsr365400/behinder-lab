/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.util;

import com.sun.source.doctree.AttributeTree;
import com.sun.source.doctree.AuthorTree;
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
import jdk.Exported;

@Exported
public class SimpleDocTreeVisitor<R, P>
implements DocTreeVisitor<R, P> {
    protected final R DEFAULT_VALUE;

    protected SimpleDocTreeVisitor() {
        this.DEFAULT_VALUE = null;
    }

    protected SimpleDocTreeVisitor(R r) {
        this.DEFAULT_VALUE = r;
    }

    protected R defaultAction(DocTree docTree, P p) {
        return this.DEFAULT_VALUE;
    }

    public final R visit(DocTree docTree, P p) {
        return docTree == null ? null : (R)docTree.accept(this, p);
    }

    public final R visit(Iterable<? extends DocTree> iterable, P p) {
        R r = null;
        if (iterable != null) {
            for (DocTree docTree : iterable) {
                r = this.visit(docTree, p);
            }
        }
        return r;
    }

    @Override
    public R visitAttribute(AttributeTree attributeTree, P p) {
        return this.defaultAction(attributeTree, p);
    }

    @Override
    public R visitAuthor(AuthorTree authorTree, P p) {
        return this.defaultAction(authorTree, p);
    }

    @Override
    public R visitComment(CommentTree commentTree, P p) {
        return this.defaultAction(commentTree, p);
    }

    @Override
    public R visitDeprecated(DeprecatedTree deprecatedTree, P p) {
        return this.defaultAction(deprecatedTree, p);
    }

    @Override
    public R visitDocComment(DocCommentTree docCommentTree, P p) {
        return this.defaultAction(docCommentTree, p);
    }

    @Override
    public R visitDocRoot(DocRootTree docRootTree, P p) {
        return this.defaultAction(docRootTree, p);
    }

    @Override
    public R visitEndElement(EndElementTree endElementTree, P p) {
        return this.defaultAction(endElementTree, p);
    }

    @Override
    public R visitEntity(EntityTree entityTree, P p) {
        return this.defaultAction(entityTree, p);
    }

    @Override
    public R visitErroneous(ErroneousTree erroneousTree, P p) {
        return this.defaultAction(erroneousTree, p);
    }

    @Override
    public R visitIdentifier(IdentifierTree identifierTree, P p) {
        return this.defaultAction(identifierTree, p);
    }

    @Override
    public R visitInheritDoc(InheritDocTree inheritDocTree, P p) {
        return this.defaultAction(inheritDocTree, p);
    }

    @Override
    public R visitLink(LinkTree linkTree, P p) {
        return this.defaultAction(linkTree, p);
    }

    @Override
    public R visitLiteral(LiteralTree literalTree, P p) {
        return this.defaultAction(literalTree, p);
    }

    @Override
    public R visitParam(ParamTree paramTree, P p) {
        return this.defaultAction(paramTree, p);
    }

    @Override
    public R visitReference(ReferenceTree referenceTree, P p) {
        return this.defaultAction(referenceTree, p);
    }

    @Override
    public R visitReturn(ReturnTree returnTree, P p) {
        return this.defaultAction(returnTree, p);
    }

    @Override
    public R visitSee(SeeTree seeTree, P p) {
        return this.defaultAction(seeTree, p);
    }

    @Override
    public R visitSerial(SerialTree serialTree, P p) {
        return this.defaultAction(serialTree, p);
    }

    @Override
    public R visitSerialData(SerialDataTree serialDataTree, P p) {
        return this.defaultAction(serialDataTree, p);
    }

    @Override
    public R visitSerialField(SerialFieldTree serialFieldTree, P p) {
        return this.defaultAction(serialFieldTree, p);
    }

    @Override
    public R visitSince(SinceTree sinceTree, P p) {
        return this.defaultAction(sinceTree, p);
    }

    @Override
    public R visitStartElement(StartElementTree startElementTree, P p) {
        return this.defaultAction(startElementTree, p);
    }

    @Override
    public R visitText(TextTree textTree, P p) {
        return this.defaultAction(textTree, p);
    }

    @Override
    public R visitThrows(ThrowsTree throwsTree, P p) {
        return this.defaultAction(throwsTree, p);
    }

    @Override
    public R visitUnknownBlockTag(UnknownBlockTagTree unknownBlockTagTree, P p) {
        return this.defaultAction(unknownBlockTagTree, p);
    }

    @Override
    public R visitUnknownInlineTag(UnknownInlineTagTree unknownInlineTagTree, P p) {
        return this.defaultAction(unknownInlineTagTree, p);
    }

    @Override
    public R visitValue(ValueTree valueTree, P p) {
        return this.defaultAction(valueTree, p);
    }

    @Override
    public R visitVersion(VersionTree versionTree, P p) {
        return this.defaultAction(versionTree, p);
    }

    @Override
    public R visitOther(DocTree docTree, P p) {
        return this.defaultAction(docTree, p);
    }
}

