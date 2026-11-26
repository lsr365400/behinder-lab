/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSAttGroupDecl;
import com.sun.xml.internal.xsom.XSAttributeUse;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.AttributeUseImpl;
import com.sun.xml.internal.xsom.impl.DeclarationImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.UName;
import com.sun.xml.internal.xsom.impl.WildcardImpl;
import com.sun.xml.internal.xsom.impl.parser.SchemaDocumentImpl;
import com.sun.xml.internal.xsom.impl.scd.Iterators;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.xml.sax.Locator;

public abstract class AttributesHolder
extends DeclarationImpl {
    protected final Map<UName, AttributeUseImpl> attributes = new LinkedHashMap<UName, AttributeUseImpl>();
    protected final Set<UName> prohibitedAtts = new HashSet<UName>();
    protected final Set<Ref.AttGroup> attGroups = new HashSet<Ref.AttGroup>();

    protected AttributesHolder(SchemaDocumentImpl _parent, AnnotationImpl _annon, Locator loc, ForeignAttributesImpl _fa, String _name, boolean _anonymous) {
        super(_parent, _annon, loc, _fa, _parent.getTargetNamespace(), _name, _anonymous);
    }

    public abstract void setWildcard(WildcardImpl var1);

    public void addAttributeUse(UName name, AttributeUseImpl a) {
        this.attributes.put(name, a);
    }

    public void addProhibitedAttribute(UName name) {
        this.prohibitedAtts.add(name);
    }

    public Collection<XSAttributeUse> getAttributeUses() {
        ArrayList<XSAttributeUse> v = new ArrayList<XSAttributeUse>();
        v.addAll(this.attributes.values());
        for (XSAttGroupDecl agd : this.getAttGroups()) {
            v.addAll(agd.getAttributeUses());
        }
        return v;
    }

    public Iterator<XSAttributeUse> iterateAttributeUses() {
        return this.getAttributeUses().iterator();
    }

    public XSAttributeUse getDeclaredAttributeUse(String nsURI, String localName) {
        return this.attributes.get(new UName(nsURI, localName));
    }

    public Iterator<AttributeUseImpl> iterateDeclaredAttributeUses() {
        return this.attributes.values().iterator();
    }

    public Collection<AttributeUseImpl> getDeclaredAttributeUses() {
        return this.attributes.values();
    }

    public void addAttGroup(Ref.AttGroup a) {
        this.attGroups.add(a);
    }

    public Iterator<XSAttGroupDecl> iterateAttGroups() {
        return new Iterators.Adapter<XSAttGroupDecl, Ref.AttGroup>(this.attGroups.iterator()){

            @Override
            protected XSAttGroupDecl filter(Ref.AttGroup u) {
                return u.get();
            }
        };
    }

    public Set<XSAttGroupDecl> getAttGroups() {
        return new AbstractSet<XSAttGroupDecl>(){

            @Override
            public Iterator<XSAttGroupDecl> iterator() {
                return AttributesHolder.this.iterateAttGroups();
            }

            @Override
            public int size() {
                return AttributesHolder.this.attGroups.size();
            }
        };
    }
}

