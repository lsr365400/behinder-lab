/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSIdentityConstraint;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSTerm;
import com.sun.xml.internal.xsom.XSType;
import com.sun.xml.internal.xsom.XSWildcard;
import com.sun.xml.internal.xsom.XmlString;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.DeclarationImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.IdentityConstraintImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.parser.PatcherManager;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import com.sun.xml.internal.xsom.visitor.XSTermFunction;
import com.sun.xml.internal.xsom.visitor.XSTermFunctionWithParam;
import com.sun.xml.internal.xsom.visitor.XSTermVisitor;
import com.sun.xml.internal.xsom.visitor.XSVisitor;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.xml.sax.Locator;

public class ElementDecl
extends DeclarationImpl
implements XSElementDecl,
Ref.Term {
    private XmlString defaultValue;
    private XmlString fixedValue;
    private boolean nillable;
    private boolean _abstract;
    private Ref.Type type;
    private Ref.Element substHead;
    private int substDisallowed;
    private int substExcluded;
    private final List<XSIdentityConstraint> idConstraints;
    private Boolean form;
    private Set<XSElementDecl> substitutables = null;
    private Set<XSElementDecl> substitutablesView = null;

    public ElementDecl(PatcherManager reader, SchemaDocumentImpl owner, AnnotationImpl _annon, Locator _loc, ForeignAttributesImpl fa, String _tns, String _name, boolean _anonymous, XmlString _defv, XmlString _fixedv, boolean _nillable, boolean _abstract, Boolean _form, Ref.Type _type, Ref.Element _substHead, int _substDisallowed, int _substExcluded, List<IdentityConstraintImpl> idConstraints) {
        super(owner, _annon, _loc, fa, _tns, _name, _anonymous);
        this.defaultValue = _defv;
        this.fixedValue = _fixedv;
        this.nillable = _nillable;
        this._abstract = _abstract;
        this.form = _form;
        this.type = _type;
        this.substHead = _substHead;
        this.substDisallowed = _substDisallowed;
        this.substExcluded = _substExcluded;
        this.idConstraints = Collections.unmodifiableList(idConstraints);
        for (IdentityConstraintImpl idc : idConstraints) {
            idc.setParent(this);
        }
        if (this.type == null) {
            throw new IllegalArgumentException();
        }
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
    public boolean isNillable() {
        return this.nillable;
    }

    @Override
    public boolean isAbstract() {
        return this._abstract;
    }

    @Override
    public XSType getType() {
        return this.type.getType();
    }

    @Override
    public XSElementDecl getSubstAffiliation() {
        if (this.substHead == null) {
            return null;
        }
        return this.substHead.get();
    }

    @Override
    public boolean isSubstitutionDisallowed(int method) {
        return (this.substDisallowed & method) != 0;
    }

    @Override
    public boolean isSubstitutionExcluded(int method) {
        return (this.substExcluded & method) != 0;
    }

    @Override
    public List<XSIdentityConstraint> getIdentityConstraints() {
        return this.idConstraints;
    }

    @Override
    public Boolean getForm() {
        return this.form;
    }

    @Override
    public XSElementDecl[] listSubstitutables() {
        Set<? extends XSElementDecl> s = this.getSubstitutables();
        return s.toArray(new XSElementDecl[s.size()]);
    }

    @Override
    public Set<? extends XSElementDecl> getSubstitutables() {
        if (this.substitutables == null) {
            this.substitutablesView = Collections.singleton(this);
            this.substitutables = this.substitutablesView;
        }
        return this.substitutablesView;
    }

    protected void addSubstitutable(ElementDecl decl) {
        if (this.substitutables == null) {
            this.substitutables = new HashSet<XSElementDecl>();
            this.substitutables.add(this);
            this.substitutablesView = Collections.unmodifiableSet(this.substitutables);
        }
        this.substitutables.add(decl);
    }

    public void updateSubstitutabilityMap() {
        ElementDecl parent = this;
        XSType type = this.getType();
        boolean rused = false;
        boolean eused = false;
        while ((parent = (ElementDecl)parent.getSubstAffiliation()) != null) {
            if (parent.isSubstitutionDisallowed(4)) continue;
            boolean rd = parent.isSubstitutionDisallowed(2);
            boolean ed = parent.isSubstitutionDisallowed(1);
            if (rd && rused || ed && eused) continue;
            XSType parentType = parent.getType();
            while (type != parentType) {
                if (type.getDerivationMethod() == 2) {
                    rused = true;
                } else {
                    eused = true;
                }
                type = type.getBaseType();
                if (type == null) break;
                if (type.isComplexType()) {
                    rd |= type.asComplexType().isSubstitutionProhibited(2);
                    ed |= type.asComplexType().isSubstitutionProhibited(1);
                }
                if (!this.getRoot().getAnyType().equals(type)) continue;
            }
            if (rd && rused || ed && eused) continue;
            parent.addSubstitutable(this);
        }
    }

    @Override
    public boolean canBeSubstitutedBy(XSElementDecl e) {
        return this.getSubstitutables().contains(e);
    }

    @Override
    public boolean isWildcard() {
        return false;
    }

    @Override
    public boolean isModelGroupDecl() {
        return false;
    }

    @Override
    public boolean isModelGroup() {
        return false;
    }

    @Override
    public boolean isElementDecl() {
        return true;
    }

    @Override
    public XSWildcard asWildcard() {
        return null;
    }

    @Override
    public XSModelGroupDecl asModelGroupDecl() {
        return null;
    }

    @Override
    public XSModelGroup asModelGroup() {
        return null;
    }

    @Override
    public XSElementDecl asElementDecl() {
        return this;
    }

    @Override
    public void visit(XSVisitor visitor) {
        visitor.elementDecl(this);
    }

    @Override
    public void visit(XSTermVisitor visitor) {
        visitor.elementDecl(this);
    }

    public Object apply(XSTermFunction function) {
        return function.elementDecl(this);
    }

    @Override
    public <T, P> T apply(XSTermFunctionWithParam<T, P> function, P param) {
        return function.elementDecl(this, param);
    }

    public Object apply(XSFunction function) {
        return function.elementDecl(this);
    }

    @Override
    public XSTerm getTerm() {
        return this;
    }
}

