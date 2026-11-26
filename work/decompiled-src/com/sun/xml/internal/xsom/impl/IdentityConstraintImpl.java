/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSIdentityConstraint;
import com.sun.xml.internal.xsom.XSXPath;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ComponentImpl;
import com.sun.xml.internal.xsom.impl.ElementDecl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.XPathImpl;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import com.sun.xml.internal.xsom.visitor.XSVisitor;
import java.util.Collections;
import java.util.List;
import org.xml.sax.Locator;

public class IdentityConstraintImpl
extends ComponentImpl
implements XSIdentityConstraint,
Ref.IdentityConstraint {
    private XSElementDecl parent;
    private final short category;
    private final String name;
    private final XSXPath selector;
    private final List<XSXPath> fields;
    private final Ref.IdentityConstraint refer;

    public IdentityConstraintImpl(SchemaDocumentImpl _owner, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl fa, short category, String name, XPathImpl selector, List<XPathImpl> fields, Ref.IdentityConstraint refer) {
        super(_owner, _annon, _loc, fa);
        this.category = category;
        this.name = name;
        this.selector = selector;
        selector.setParent(this);
        this.fields = Collections.unmodifiableList(fields);
        for (XPathImpl xp : fields) {
            xp.setParent(this);
        }
        this.refer = refer;
    }

    @Override
    public void visit(XSVisitor visitor) {
        visitor.identityConstraint(this);
    }

    @Override
    public <T> T apply(XSFunction<T> function) {
        return function.identityConstraint(this);
    }

    public void setParent(ElementDecl parent) {
        this.parent = parent;
        parent.getOwnerSchema().addIdentityConstraint(this);
    }

    @Override
    public XSElementDecl getParent() {
        return this.parent;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public String getTargetNamespace() {
        return this.getParent().getTargetNamespace();
    }

    @Override
    public short getCategory() {
        return this.category;
    }

    @Override
    public XSXPath getSelector() {
        return this.selector;
    }

    @Override
    public List<XSXPath> getFields() {
        return this.fields;
    }

    @Override
    public XSIdentityConstraint getReferencedKey() {
        if (this.category == 1) {
            return this.refer.get();
        }
        throw new IllegalStateException("not a keyref");
    }

    @Override
    public XSIdentityConstraint get() {
        return this;
    }
}

