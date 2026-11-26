/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSAttGroupDecl;
import com.sun.xml.internal.xsom.XSAttributeDecl;
import com.sun.xml.internal.xsom.XSAttributeUse;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSSchema;
import com.sun.xml.internal.xsom.XSSchemaSet;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XSType;
import com.sun.xml.internal.xsom.XSWildcard;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.AttributesHolder;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.UName;
import com.sun.xml.internal.xsom.impl.Util;
import com.sun.xml.internal.xsom.impl.WildcardImpl;
import com.sun.xml.internal.xsom.impl.parser.DelayedRef;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import com.sun.xml.internal.xsom.impl.scd.Iterators;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import com.sun.xml.internal.xsom.visitor.XSVisitor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import org.xml.sax.Locator;

public class ComplexTypeImpl
extends AttributesHolder
implements XSComplexType,
Ref.ComplexType {
    private int derivationMethod;
    private Ref.Type baseType;
    private short redefiningCount = 0;
    private ComplexTypeImpl redefinedBy = null;
    private XSElementDecl scope;
    private final boolean _abstract;
    private WildcardImpl localAttWildcard;
    private final int finalValue;
    private final int blockValue;
    private Ref.ContentType contentType;
    private XSContentType explicitContent;
    private final boolean mixed;

    public ComplexTypeImpl(SchemaDocumentImpl _parent, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl _fa, String _name, boolean _anonymous, boolean _abstract, int _derivationMethod, Ref.Type _base, int _final, int _block, boolean _mixed) {
        super(_parent, _annon, _loc, _fa, _name, _anonymous);
        if (_base == null) {
            throw new IllegalArgumentException();
        }
        this._abstract = _abstract;
        this.derivationMethod = _derivationMethod;
        this.baseType = _base;
        this.finalValue = _final;
        this.blockValue = _block;
        this.mixed = _mixed;
    }

    @Override
    public XSComplexType asComplexType() {
        return this;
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
    public XSSimpleType asSimpleType() {
        return null;
    }

    @Override
    public final boolean isSimpleType() {
        return false;
    }

    @Override
    public final boolean isComplexType() {
        return true;
    }

    @Override
    public int getDerivationMethod() {
        return this.derivationMethod;
    }

    @Override
    public XSType getBaseType() {
        return this.baseType.getType();
    }

    public void redefine(ComplexTypeImpl ct) {
        if (this.baseType instanceof DelayedRef) {
            ((DelayedRef)((Object)this.baseType)).redefine(ct);
        } else {
            this.baseType = ct;
        }
        ct.redefinedBy = this;
        this.redefiningCount = (short)(ct.redefiningCount + 1);
    }

    @Override
    public XSComplexType getRedefinedBy() {
        return this.redefinedBy;
    }

    @Override
    public int getRedefinedCount() {
        int i = 0;
        ComplexTypeImpl ct = this.redefinedBy;
        while (ct != null) {
            ++i;
            ct = ct.redefinedBy;
        }
        return i;
    }

    @Override
    public XSElementDecl getScope() {
        return this.scope;
    }

    public void setScope(XSElementDecl _scope) {
        this.scope = _scope;
    }

    @Override
    public boolean isAbstract() {
        return this._abstract;
    }

    @Override
    public void setWildcard(WildcardImpl wc) {
        this.localAttWildcard = wc;
    }

    @Override
    public XSWildcard getAttributeWildcard() {
        WildcardImpl complete = this.localAttWildcard;
        Iterator<XSAttGroupDecl> itr = this.iterateAttGroups();
        while (itr.hasNext()) {
            WildcardImpl w = (WildcardImpl)itr.next().getAttributeWildcard();
            if (w == null) continue;
            if (complete == null) {
                complete = w;
                continue;
            }
            complete = complete.union(this.ownerDocument, w);
        }
        if (this.getDerivationMethod() == 2) {
            return complete;
        }
        WildcardImpl base = null;
        XSType baseType = this.getBaseType();
        if (baseType.asComplexType() != null) {
            base = (WildcardImpl)baseType.asComplexType().getAttributeWildcard();
        }
        if (complete == null) {
            return base;
        }
        if (base == null) {
            return complete;
        }
        return complete.union(this.ownerDocument, base);
    }

    @Override
    public boolean isFinal(int derivationMethod) {
        return (this.finalValue & derivationMethod) != 0;
    }

    @Override
    public boolean isSubstitutionProhibited(int method) {
        return (this.blockValue & method) != 0;
    }

    public void setContentType(Ref.ContentType v) {
        this.contentType = v;
    }

    @Override
    public XSContentType getContentType() {
        return this.contentType.getContentType();
    }

    public void setExplicitContent(XSContentType v) {
        this.explicitContent = v;
    }

    @Override
    public XSContentType getExplicitContent() {
        return this.explicitContent;
    }

    @Override
    public boolean isMixed() {
        return this.mixed;
    }

    @Override
    public XSAttributeUse getAttributeUse(String nsURI, String localName) {
        XSType base;
        UName name = new UName(nsURI, localName);
        if (this.prohibitedAtts.contains(name)) {
            return null;
        }
        XSAttributeUse o = (XSAttributeUse)this.attributes.get(name);
        if (o == null) {
            Iterator<XSAttGroupDecl> itr = this.iterateAttGroups();
            while (itr.hasNext() && o == null) {
                o = itr.next().getAttributeUse(nsURI, localName);
            }
        }
        if (o == null && (base = this.getBaseType()).asComplexType() != null) {
            o = base.asComplexType().getAttributeUse(nsURI, localName);
        }
        return o;
    }

    @Override
    public Iterator<XSAttributeUse> iterateAttributeUses() {
        XSComplexType baseType = this.getBaseType().asComplexType();
        if (baseType == null) {
            return super.iterateAttributeUses();
        }
        return new Iterators.Union<XSAttributeUse>(new Iterators.Filter<XSAttributeUse>(baseType.iterateAttributeUses()){

            @Override
            protected boolean matches(XSAttributeUse value) {
                XSAttributeDecl u = value.getDecl();
                UName n = new UName(u.getTargetNamespace(), u.getName());
                return !ComplexTypeImpl.this.prohibitedAtts.contains(n);
            }
        }, super.iterateAttributeUses());
    }

    @Override
    public Collection<XSAttributeUse> getAttributeUses() {
        XSComplexType baseType = this.getBaseType().asComplexType();
        if (baseType == null) {
            return super.getAttributeUses();
        }
        HashMap<UName, XSAttributeUse> uses = new HashMap<UName, XSAttributeUse>();
        for (XSAttributeUse xSAttributeUse : baseType.getAttributeUses()) {
            uses.put(new UName(xSAttributeUse.getDecl()), xSAttributeUse);
        }
        uses.keySet().removeAll(this.prohibitedAtts);
        for (XSAttributeUse xSAttributeUse : super.getAttributeUses()) {
            uses.put(new UName(xSAttributeUse.getDecl()), xSAttributeUse);
        }
        return uses.values();
    }

    @Override
    public XSType[] listSubstitutables() {
        return Util.listSubstitutables(this);
    }

    @Override
    public void visit(XSVisitor visitor) {
        visitor.complexType(this);
    }

    @Override
    public <T> T apply(XSFunction<T> function) {
        return function.complexType(this);
    }

    @Override
    public XSComplexType getType() {
        return this;
    }

    @Override
    public List<XSComplexType> getSubtypes() {
        ArrayList<XSComplexType> subtypeList = new ArrayList<XSComplexType>();
        Iterator<XSComplexType> cTypes = this.getRoot().iterateComplexTypes();
        while (cTypes.hasNext()) {
            XSComplexType cType = cTypes.next();
            XSType base = cType.getBaseType();
            if (base == null || !base.equals(this)) continue;
            subtypeList.add(cType);
        }
        return subtypeList;
    }

    @Override
    public List<XSElementDecl> getElementDecls() {
        ArrayList<XSElementDecl> declList = new ArrayList<XSElementDecl>();
        XSSchemaSet schemaSet = this.getRoot();
        for (XSSchema sch : schemaSet.getSchemas()) {
            for (XSElementDecl decl : sch.getElementDecls().values()) {
                if (!decl.getType().equals(this)) continue;
                declList.add(decl);
            }
        }
        return declList;
    }
}

