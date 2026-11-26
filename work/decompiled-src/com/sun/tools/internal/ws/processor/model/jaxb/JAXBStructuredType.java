/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.processor.model.jaxb;

import com.sun.tools.internal.ws.processor.model.ModelException;
import com.sun.tools.internal.ws.processor.model.java.JavaStructureType;
import com.sun.tools.internal.ws.processor.model.jaxb.JAXBElementMember;
import com.sun.tools.internal.ws.processor.model.jaxb.JAXBType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.xml.namespace.QName;

public class JAXBStructuredType
extends JAXBType {
    private List _elementMembers = new ArrayList();
    private Map _elementMembersByName = new HashMap();
    private Set _subtypes = null;
    private JAXBStructuredType _parentType = null;

    public JAXBStructuredType(JAXBType jaxbType) {
        super(jaxbType);
    }

    public JAXBStructuredType() {
    }

    public JAXBStructuredType(QName name) {
        this(name, (JavaStructureType)null);
    }

    public JAXBStructuredType(QName name, JavaStructureType javaType) {
        super(name, javaType);
    }

    public void add(JAXBElementMember m) {
        if (this._elementMembersByName.containsKey(m.getName())) {
            throw new ModelException("model.uniqueness", new Object[0]);
        }
        this._elementMembers.add(m);
        if (m.getName() != null) {
            this._elementMembersByName.put(m.getName().getLocalPart(), m);
        }
    }

    public Iterator getElementMembers() {
        return this._elementMembers.iterator();
    }

    public int getElementMembersCount() {
        return this._elementMembers.size();
    }

    public List getElementMembersList() {
        return this._elementMembers;
    }

    public void setElementMembersList(List l) {
        this._elementMembers = l;
    }

    public void addSubtype(JAXBStructuredType type) {
        if (this._subtypes == null) {
            this._subtypes = new HashSet();
        }
        this._subtypes.add(type);
        type.setParentType(this);
    }

    public Iterator getSubtypes() {
        if (this._subtypes != null) {
            return this._subtypes.iterator();
        }
        return null;
    }

    @Override
    public boolean isUnwrapped() {
        return true;
    }

    public Set getSubtypesSet() {
        return this._subtypes;
    }

    public void setSubtypesSet(Set s) {
        this._subtypes = s;
    }

    public void setParentType(JAXBStructuredType parent) {
        if (this._parentType != null && parent != null && !this._parentType.equals(parent)) {
            throw new ModelException("model.parent.type.already.set", this.getName().toString(), this._parentType.getName().toString(), parent.getName().toString());
        }
        this._parentType = parent;
    }

    public JAXBStructuredType getParentType() {
        return this._parentType;
    }
}

