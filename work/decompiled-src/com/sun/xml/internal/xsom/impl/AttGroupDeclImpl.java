/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSAttGroupDecl;
import com.sun.xml.internal.xsom.XSAttributeUse;
import com.sun.xml.internal.xsom.XSWildcard;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.AttributesHolder;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.UName;
import com.sun.xml.internal.xsom.impl.WildcardImpl;
import com.sun.xml.internal.xsom.impl.parser.DelayedRef;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import com.sun.xml.internal.xsom.visitor.XSVisitor;
import java.util.Iterator;
import org.xml.sax.Locator;

public class AttGroupDeclImpl
extends AttributesHolder
implements XSAttGroupDecl {
    private WildcardImpl wildcard;

    public AttGroupDeclImpl(SchemaDocumentImpl _parent, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl _fa, String _name, WildcardImpl _wildcard) {
        this(_parent, _annon, _loc, _fa, _name);
        this.setWildcard(_wildcard);
    }

    public AttGroupDeclImpl(SchemaDocumentImpl _parent, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl _fa, String _name) {
        super(_parent, _annon, _loc, _fa, _name, false);
    }

    @Override
    public void setWildcard(WildcardImpl wc) {
        this.wildcard = wc;
    }

    @Override
    public XSWildcard getAttributeWildcard() {
        return this.wildcard;
    }

    @Override
    public XSAttributeUse getAttributeUse(String nsURI, String localName) {
        UName name = new UName(nsURI, localName);
        XSAttributeUse o = null;
        Iterator<XSAttGroupDecl> itr = this.iterateAttGroups();
        while (itr.hasNext() && o == null) {
            o = itr.next().getAttributeUse(nsURI, localName);
        }
        if (o == null) {
            o = (XSAttributeUse)this.attributes.get(name);
        }
        return o;
    }

    public void redefine(AttGroupDeclImpl ag) {
        for (DelayedRef.AttGroup r : this.attGroups) {
            r.redefine(ag);
        }
    }

    @Override
    public void visit(XSVisitor visitor) {
        visitor.attGroupDecl(this);
    }

    public Object apply(XSFunction function) {
        return function.attGroupDecl(this);
    }
}

