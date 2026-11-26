/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSAttributeDecl;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XmlString;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.DeclarationImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import com.sun.xml.internal.xsom.visitor.XSVisitor;
import org.xml.sax.Locator;

public class AttributeDeclImpl
extends DeclarationImpl
implements XSAttributeDecl,
Ref.Attribute {
    private final Ref.SimpleType type;
    private final XmlString defaultValue;
    private final XmlString fixedValue;

    public AttributeDeclImpl(SchemaDocumentImpl owner, String _targetNamespace, String _name, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl _fa, boolean _anonymous, XmlString _defValue, XmlString _fixedValue, Ref.SimpleType _type) {
        super(owner, _annon, _loc, _fa, _targetNamespace, _name, _anonymous);
        if (_name == null) {
            throw new IllegalArgumentException();
        }
        this.defaultValue = _defValue;
        this.fixedValue = _fixedValue;
        this.type = _type;
    }

    @Override
    public XSSimpleType getType() {
        return this.type.getType();
    }

    @Override
    public XmlString getDefaultValue() {
        return this.defaultValue;
    }

    @Override
    public XmlString getFixedValue() {
        return this.fixedValue;
    }

    @Override
    public void visit(XSVisitor visitor) {
        visitor.attributeDecl(this);
    }

    public Object apply(XSFunction function) {
        return function.attributeDecl(this);
    }

    @Override
    public XSAttributeDecl getAttribute() {
        return this;
    }
}

