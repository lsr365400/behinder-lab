/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.doctree;

import com.sun.source.doctree.AttributeTree;
import com.sun.source.doctree.AuthorTree;
import com.sun.source.doctree.CommentTree;
import com.sun.source.doctree.DeprecatedTree;
import com.sun.source.doctree.DocCommentTree;
import com.sun.source.doctree.DocRootTree;
import com.sun.source.doctree.DocTree;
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
public interface DocTreeVisitor<R, P> {
    public R visitAttribute(AttributeTree var1, P var2);

    public R visitAuthor(AuthorTree var1, P var2);

    public R visitComment(CommentTree var1, P var2);

    public R visitDeprecated(DeprecatedTree var1, P var2);

    public R visitDocComment(DocCommentTree var1, P var2);

    public R visitDocRoot(DocRootTree var1, P var2);

    public R visitEndElement(EndElementTree var1, P var2);

    public R visitEntity(EntityTree var1, P var2);

    public R visitErroneous(ErroneousTree var1, P var2);

    public R visitIdentifier(IdentifierTree var1, P var2);

    public R visitInheritDoc(InheritDocTree var1, P var2);

    public R visitLink(LinkTree var1, P var2);

    public R visitLiteral(LiteralTree var1, P var2);

    public R visitParam(ParamTree var1, P var2);

    public R visitReference(ReferenceTree var1, P var2);

    public R visitReturn(ReturnTree var1, P var2);

    public R visitSee(SeeTree var1, P var2);

    public R visitSerial(SerialTree var1, P var2);

    public R visitSerialData(SerialDataTree var1, P var2);

    public R visitSerialField(SerialFieldTree var1, P var2);

    public R visitSince(SinceTree var1, P var2);

    public R visitStartElement(StartElementTree var1, P var2);

    public R visitText(TextTree var1, P var2);

    public R visitThrows(ThrowsTree var1, P var2);

    public R visitUnknownBlockTag(UnknownBlockTagTree var1, P var2);

    public R visitUnknownInlineTag(UnknownInlineTagTree var1, P var2);

    public R visitValue(ValueTree var1, P var2);

    public R visitVersion(VersionTree var1, P var2);

    public R visitOther(DocTree var1, P var2);
}

