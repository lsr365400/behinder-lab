/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.ForeignAttributes;
import com.sun.xml.internal.xsom.SCD;
import com.sun.xml.internal.xsom.XSAnnotation;
import com.sun.xml.internal.xsom.XSAttGroupDecl;
import com.sun.xml.internal.xsom.XSAttributeDecl;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSIdentityConstraint;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSNotation;
import com.sun.xml.internal.xsom.XSSchema;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XSType;
import com.sun.xml.internal.xsom.impl.AnnotationImpl;
import com.sun.xml.internal.xsom.impl.ForeignAttributesImpl;
import com.sun.xml.internal.xsom.impl.IdentityConstraintImpl;
import com.sun.xml.internal.xsom.impl.SchemaSetImpl;
import com.sun.xml.internal.xsom.parser.SchemaDocument;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import com.sun.xml.internal.xsom.visitor.XSVisitor;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.xml.namespace.NamespaceContext;
import org.xml.sax.Locator;

public class SchemaImpl
implements XSSchema {
    protected final SchemaSetImpl parent;
    private final String targetNamespace;
    private XSAnnotation annotation;
    private final Locator locator;
    private final Map<String, XSAttributeDecl> atts = new HashMap<String, XSAttributeDecl>();
    private final Map<String, XSAttributeDecl> attsView = Collections.unmodifiableMap(this.atts);
    private final Map<String, XSElementDecl> elems = new HashMap<String, XSElementDecl>();
    private final Map<String, XSElementDecl> elemsView = Collections.unmodifiableMap(this.elems);
    private final Map<String, XSAttGroupDecl> attGroups = new HashMap<String, XSAttGroupDecl>();
    private final Map<String, XSAttGroupDecl> attGroupsView = Collections.unmodifiableMap(this.attGroups);
    private final Map<String, XSNotation> notations = new HashMap<String, XSNotation>();
    private final Map<String, XSNotation> notationsView = Collections.unmodifiableMap(this.notations);
    private final Map<String, XSModelGroupDecl> modelGroups = new HashMap<String, XSModelGroupDecl>();
    private final Map<String, XSModelGroupDecl> modelGroupsView = Collections.unmodifiableMap(this.modelGroups);
    private final Map<String, XSIdentityConstraint> idConstraints = new HashMap<String, XSIdentityConstraint>();
    private final Map<String, XSIdentityConstraint> idConstraintsView = Collections.unmodifiableMap(this.idConstraints);
    private final Map<String, XSType> allTypes = new HashMap<String, XSType>();
    private final Map<String, XSType> allTypesView = Collections.unmodifiableMap(this.allTypes);
    private final Map<String, XSSimpleType> simpleTypes = new HashMap<String, XSSimpleType>();
    private final Map<String, XSSimpleType> simpleTypesView = Collections.unmodifiableMap(this.simpleTypes);
    private final Map<String, XSComplexType> complexTypes = new HashMap<String, XSComplexType>();
    private final Map<String, XSComplexType> complexTypesView = Collections.unmodifiableMap(this.complexTypes);
    private List<ForeignAttributes> foreignAttributes = null;
    private List<ForeignAttributes> readOnlyForeignAttributes = null;

    public SchemaImpl(SchemaSetImpl _parent, Locator loc, String tns) {
        if (tns == null) {
            throw new IllegalArgumentException();
        }
        this.targetNamespace = tns;
        this.parent = _parent;
        this.locator = loc;
    }

    @Override
    public SchemaDocument getSourceDocument() {
        return null;
    }

    @Override
    public SchemaSetImpl getRoot() {
        return this.parent;
    }

    @Override
    public String getTargetNamespace() {
        return this.targetNamespace;
    }

    @Override
    public XSSchema getOwnerSchema() {
        return this;
    }

    public void setAnnotation(XSAnnotation a) {
        this.annotation = a;
    }

    @Override
    public XSAnnotation getAnnotation() {
        return this.annotation;
    }

    @Override
    public XSAnnotation getAnnotation(boolean createIfNotExist) {
        if (createIfNotExist && this.annotation == null) {
            this.annotation = new AnnotationImpl();
        }
        return this.annotation;
    }

    @Override
    public Locator getLocator() {
        return this.locator;
    }

    public void addAttributeDecl(XSAttributeDecl newDecl) {
        this.atts.put(newDecl.getName(), newDecl);
    }

    @Override
    public Map<String, XSAttributeDecl> getAttributeDecls() {
        return this.attsView;
    }

    @Override
    public XSAttributeDecl getAttributeDecl(String name) {
        return this.atts.get(name);
    }

    @Override
    public Iterator<XSAttributeDecl> iterateAttributeDecls() {
        return this.atts.values().iterator();
    }

    public void addElementDecl(XSElementDecl newDecl) {
        this.elems.put(newDecl.getName(), newDecl);
    }

    @Override
    public Map<String, XSElementDecl> getElementDecls() {
        return this.elemsView;
    }

    @Override
    public XSElementDecl getElementDecl(String name) {
        return this.elems.get(name);
    }

    @Override
    public Iterator<XSElementDecl> iterateElementDecls() {
        return this.elems.values().iterator();
    }

    public void addAttGroupDecl(XSAttGroupDecl newDecl, boolean overwrite) {
        if (overwrite || !this.attGroups.containsKey(newDecl.getName())) {
            this.attGroups.put(newDecl.getName(), newDecl);
        }
    }

    @Override
    public Map<String, XSAttGroupDecl> getAttGroupDecls() {
        return this.attGroupsView;
    }

    @Override
    public XSAttGroupDecl getAttGroupDecl(String name) {
        return this.attGroups.get(name);
    }

    @Override
    public Iterator<XSAttGroupDecl> iterateAttGroupDecls() {
        return this.attGroups.values().iterator();
    }

    public void addNotation(XSNotation newDecl) {
        this.notations.put(newDecl.getName(), newDecl);
    }

    @Override
    public Map<String, XSNotation> getNotations() {
        return this.notationsView;
    }

    @Override
    public XSNotation getNotation(String name) {
        return this.notations.get(name);
    }

    @Override
    public Iterator<XSNotation> iterateNotations() {
        return this.notations.values().iterator();
    }

    public void addModelGroupDecl(XSModelGroupDecl newDecl, boolean overwrite) {
        if (overwrite || !this.modelGroups.containsKey(newDecl.getName())) {
            this.modelGroups.put(newDecl.getName(), newDecl);
        }
    }

    @Override
    public Map<String, XSModelGroupDecl> getModelGroupDecls() {
        return this.modelGroupsView;
    }

    @Override
    public XSModelGroupDecl getModelGroupDecl(String name) {
        return this.modelGroups.get(name);
    }

    @Override
    public Iterator<XSModelGroupDecl> iterateModelGroupDecls() {
        return this.modelGroups.values().iterator();
    }

    protected void addIdentityConstraint(IdentityConstraintImpl c) {
        this.idConstraints.put(c.getName(), c);
    }

    @Override
    public Map<String, XSIdentityConstraint> getIdentityConstraints() {
        return this.idConstraintsView;
    }

    @Override
    public XSIdentityConstraint getIdentityConstraint(String localName) {
        return this.idConstraints.get(localName);
    }

    public void addSimpleType(XSSimpleType newDecl, boolean overwrite) {
        if (overwrite || !this.simpleTypes.containsKey(newDecl.getName())) {
            this.simpleTypes.put(newDecl.getName(), newDecl);
            this.allTypes.put(newDecl.getName(), newDecl);
        }
    }

    @Override
    public Map<String, XSSimpleType> getSimpleTypes() {
        return this.simpleTypesView;
    }

    @Override
    public XSSimpleType getSimpleType(String name) {
        return this.simpleTypes.get(name);
    }

    @Override
    public Iterator<XSSimpleType> iterateSimpleTypes() {
        return this.simpleTypes.values().iterator();
    }

    public void addComplexType(XSComplexType newDecl, boolean overwrite) {
        if (overwrite || !this.complexTypes.containsKey(newDecl.getName())) {
            this.complexTypes.put(newDecl.getName(), newDecl);
            this.allTypes.put(newDecl.getName(), newDecl);
        }
    }

    @Override
    public Map<String, XSComplexType> getComplexTypes() {
        return this.complexTypesView;
    }

    @Override
    public XSComplexType getComplexType(String name) {
        return this.complexTypes.get(name);
    }

    @Override
    public Iterator<XSComplexType> iterateComplexTypes() {
        return this.complexTypes.values().iterator();
    }

    @Override
    public Map<String, XSType> getTypes() {
        return this.allTypesView;
    }

    @Override
    public XSType getType(String name) {
        return this.allTypes.get(name);
    }

    @Override
    public Iterator<XSType> iterateTypes() {
        return this.allTypes.values().iterator();
    }

    @Override
    public void visit(XSVisitor visitor) {
        visitor.schema(this);
    }

    public Object apply(XSFunction function) {
        return function.schema(this);
    }

    public void addForeignAttributes(ForeignAttributesImpl fa) {
        if (this.foreignAttributes == null) {
            this.foreignAttributes = new ArrayList<ForeignAttributes>();
        }
        this.foreignAttributes.add(fa);
    }

    public List<ForeignAttributes> getForeignAttributes() {
        if (this.readOnlyForeignAttributes == null) {
            this.readOnlyForeignAttributes = this.foreignAttributes == null ? Collections.EMPTY_LIST : Collections.unmodifiableList(this.foreignAttributes);
        }
        return this.readOnlyForeignAttributes;
    }

    @Override
    public String getForeignAttribute(String nsUri, String localName) {
        for (ForeignAttributes fa : this.getForeignAttributes()) {
            String v = fa.getValue(nsUri, localName);
            if (v == null) continue;
            return v;
        }
        return null;
    }

    @Override
    public Collection<XSComponent> select(String scd, NamespaceContext nsContext) {
        try {
            return SCD.create(scd, nsContext).select(this);
        } catch (ParseException e) {
            throw new IllegalArgumentException(e);
        }
    }

    @Override
    public XSComponent selectSingle(String scd, NamespaceContext nsContext) {
        try {
            return SCD.create(scd, nsContext).selectSingle(this);
        } catch (ParseException e) {
            throw new IllegalArgumentException(e);
        }
    }
}

