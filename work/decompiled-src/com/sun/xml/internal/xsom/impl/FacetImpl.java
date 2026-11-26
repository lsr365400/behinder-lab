/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSFacet;
import com.sun.xml.internal.xsom.XmlString;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ComponentImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import com.sun.xml.internal.xsom.visitor.XSVisitor;
import org.xml.sax.Locator;

public class FacetImpl
extends ComponentImpl
implements XSFacet {
    private final String name;
    private final XmlString value;
    private boolean fixed;

    public FacetImpl(SchemaDocumentImpl owner, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl _fa, String _name, XmlString _value, boolean _fixed) {
        super(owner, _annon, _loc, _fa);
        this.name = _name;
        this.value = _value;
        this.fixed = _fixed;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public XmlString getValue() {
        return this.value;
    }

    @Override
    public boolean isFixed() {
        return this.fixed;
    }

    @Override
    public void visit(XSVisitor visitor) {
        visitor.facet(this);
    }

    public Object apply(XSFunction function) {
        return function.facet(this);
    }
}

