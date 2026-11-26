/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSIdentityConstraint;
import com.sun.xml.internal.xsom.XSXPath;
import com.sun.xml.internal.xsom.XmlString;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ComponentImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import com.sun.xml.internal.xsom.visitor.XSVisitor;
import org.xml.sax.Locator;

public class XPathImpl
extends ComponentImpl
implements XSXPath {
    private XSIdentityConstraint parent;
    private final XmlString xpath;

    public XPathImpl(SchemaDocumentImpl _owner, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl fa, XmlString xpath2) {
        super(_owner, _annon, _loc, fa);
        this.xpath = xpath2;
    }

    public void setParent(XSIdentityConstraint parent) {
        this.parent = parent;
    }

    @Override
    public XSIdentityConstraint getParent() {
        return this.parent;
    }

    @Override
    public XmlString getXPath() {
        return this.xpath;
    }

    @Override
    public void visit(XSVisitor visitor) {
        visitor.xpath(this);
    }

    @Override
    public <T> T apply(XSFunction<T> function) {
        return function.xpath(this);
    }
}

