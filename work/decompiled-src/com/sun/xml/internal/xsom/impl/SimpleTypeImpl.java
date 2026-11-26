/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSListSimpleType;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSRestrictionSimpleType;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XSType;
import com.sun.xml.internal.xsom.XSUnionSimpleType;
import com.sun.xml.internal.xsom.XSVariety;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ContentTypeImpl;
import com.sun.xml.internal.xsom.impl.DeclarationImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.Util;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import com.sun.xml.internal.xsom.visitor.XSContentTypeFunction;
import com.sun.xml.internal.xsom.visitor.XSContentTypeVisitor;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import com.sun.xml.internal.xsom.visitor.XSVisitor;
import java.util.Set;
import org.xml.sax.Locator;

public abstract class SimpleTypeImpl
extends DeclarationImpl
implements XSSimpleType,
ContentTypeImpl,
Ref.SimpleType {
    private Ref.SimpleType baseType;
    private short redefiningCount = 0;
    private SimpleTypeImpl redefinedBy = null;
    private final Set<XSVariety> finalSet;

    SimpleTypeImpl(SchemaDocumentImpl _parent, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl _fa, String _name, boolean _anonymous, Set<XSVariety> finalSet, Ref.SimpleType _baseType) {
        super(_parent, _annon, _loc, _fa, _parent.getTargetNamespace(), _name, _anonymous);
        this.baseType = _baseType;
        this.finalSet = finalSet;
    }

    @Override
    public XSType[] listSubstitutables() {
        return Util.listSubstitutables(this);
    }

    public void redefine(SimpleTypeImpl st) {
        this.baseType = st;
        st.redefinedBy = this;
        this.redefiningCount = (short)(st.redefiningCount + 1);
    }

    @Override
    public XSSimpleType getRedefinedBy() {
        return this.redefinedBy;
    }

    @Override
    public int getRedefinedCount() {
        int i = 0;
        SimpleTypeImpl st = this.redefinedBy;
        while (st != null) {
            ++i;
            st = st.redefinedBy;
        }
        return i;
    }

    @Override
    public XSType getBaseType() {
        return this.baseType.getType();
    }

    @Override
    public XSSimpleType getSimpleBaseType() {
        return this.baseType.getType();
    }

    @Override
    public boolean isPrimitive() {
        return false;
    }

    @Override
    public XSListSimpleType getBaseListType() {
        return this.getSimpleBaseType().getBaseListType();
    }

    @Override
    public XSUnionSimpleType getBaseUnionType() {
        return this.getSimpleBaseType().getBaseUnionType();
    }

    @Override
    public boolean isFinal(XSVariety v) {
        return this.finalSet.contains(v);
    }

    @Override
    public final int getDerivationMethod() {
        return 2;
    }

    @Override
    public final XSSimpleType asSimpleType() {
        return this;
    }

    @Override
    public final XSComplexType asComplexType() {
        return null;
    }

    @Override
    public boolean isDerivedFrom(XSType t2) {
        XSType x = this;
        while (t2 != x) {
            XSType s = x.getBaseType();
            if (s == x) {
                return false;
            }
            x = s;
        }
        return true;
    }

    @Override
    public final boolean isSimpleType() {
        return true;
    }

    @Override
    public final boolean isComplexType() {
        return false;
    }

    @Override
    public final XSParticle asParticle() {
        return null;
    }

    @Override
    public final XSContentType asEmpty() {
        return null;
    }

    @Override
    public boolean isRestriction() {
        return false;
    }

    @Override
    public boolean isList() {
        return false;
    }

    @Override
    public boolean isUnion() {
        return false;
    }

    @Override
    public XSRestrictionSimpleType asRestriction() {
        return null;
    }

    @Override
    public XSListSimpleType asList() {
        return null;
    }

    @Override
    public XSUnionSimpleType asUnion() {
        return null;
    }

    @Override
    public final void visit(XSVisitor visitor) {
        visitor.simpleType(this);
    }

    @Override
    public final void visit(XSContentTypeVisitor visitor) {
        visitor.simpleType(this);
    }

    public final Object apply(XSFunction function) {
        return function.simpleType(this);
    }

    public final Object apply(XSContentTypeFunction function) {
        return function.simpleType(this);
    }

    @Override
    public XSContentType getContentType() {
        return this;
    }

    @Override
    public XSSimpleType getType() {
        return this;
    }
}

