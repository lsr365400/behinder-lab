/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.SCD;
import com.sun.xml.internal.xsom.XSAttGroupDecl;
import com.sun.xml.internal.xsom.XSAttributeDecl;
import com.sun.xml.internal.xsom.XSAttributeUse;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSFacet;
import com.sun.xml.internal.xsom.XSIdentityConstraint;
import com.sun.xml.internal.xsom.XSListSimpleType;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSNotation;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSRestrictionSimpleType;
import com.sun.xml.internal.xsom.XSSchema;
import com.sun.xml.internal.xsom.XSSchemaSet;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XSType;
import com.sun.xml.internal.xsom.XSUnionSimpleType;
import com.sun.xml.internal.xsom.XSVariety;
import com.sun.xml.internal.xsom.XSWildcard;
import com.sun.xml.internal.xsom.impl.DeclarationImpl;
import com.sun.xml.internal.xsom.impl.EmptyImpl;
import com.sun.xml.internal.xsom.impl.ModelGroupImpl;
import com.sun.xml.internal.xsom.impl.ParticleImpl;
import com.sun.xml.internal.xsom.impl.Ref;
import com.sun.xml.internal.xsom.impl.SchemaImpl;
import com.sun.xml.internal.xsom.impl.Util;
import com.sun.xml.internal.xsom.impl.WildcardImpl;
import com.sun.xml.internal.xsom.impl.scd.Iterators;
import com.sun.xml.internal.xsom.visitor.XSContentTypeFunction;
import com.sun.xml.internal.xsom.visitor.XSContentTypeVisitor;
import com.sun.xml.internal.xsom.visitor.XSFunction;
import com.sun.xml.internal.xsom.visitor.XSSimpleTypeFunction;
import com.sun.xml.internal.xsom.visitor.XSSimpleTypeVisitor;
import com.sun.xml.internal.xsom.visitor.XSVisitor;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import javax.xml.namespace.NamespaceContext;
import org.xml.sax.Locator;

public class SchemaSetImpl
implements XSSchemaSet {
    private final Map<String, XSSchema> schemas = new HashMap<String, XSSchema>();
    private final Vector<XSSchema> schemas2 = new Vector();
    private final List<XSSchema> readonlySchemaList = Collections.unmodifiableList(this.schemas2);
    public final EmptyImpl empty = new EmptyImpl();
    public final AnySimpleType anySimpleType = new AnySimpleType();
    public final AnyType anyType = new AnyType();

    public SchemaImpl createSchema(String targetNamespace, Locator location) {
        SchemaImpl obj = (SchemaImpl)this.schemas.get(targetNamespace);
        if (obj == null) {
            obj = new SchemaImpl(this, location, targetNamespace);
            this.schemas.put(targetNamespace, obj);
            this.schemas2.add(obj);
        }
        return obj;
    }

    @Override
    public int getSchemaSize() {
        return this.schemas.size();
    }

    @Override
    public XSSchema getSchema(String targetNamespace) {
        return this.schemas.get(targetNamespace);
    }

    @Override
    public XSSchema getSchema(int idx) {
        return this.schemas2.get(idx);
    }

    @Override
    public Iterator<XSSchema> iterateSchema() {
        return this.schemas2.iterator();
    }

    @Override
    public final Collection<XSSchema> getSchemas() {
        return this.readonlySchemaList;
    }

    @Override
    public XSType getType(String ns, String localName) {
        XSSchema schema = this.getSchema(ns);
        if (schema == null) {
            return null;
        }
        return schema.getType(localName);
    }

    @Override
    public XSSimpleType getSimpleType(String ns, String localName) {
        XSSchema schema = this.getSchema(ns);
        if (schema == null) {
            return null;
        }
        return schema.getSimpleType(localName);
    }

    @Override
    public XSElementDecl getElementDecl(String ns, String localName) {
        XSSchema schema = this.getSchema(ns);
        if (schema == null) {
            return null;
        }
        return schema.getElementDecl(localName);
    }

    @Override
    public XSAttributeDecl getAttributeDecl(String ns, String localName) {
        XSSchema schema = this.getSchema(ns);
        if (schema == null) {
            return null;
        }
        return schema.getAttributeDecl(localName);
    }

    @Override
    public XSModelGroupDecl getModelGroupDecl(String ns, String localName) {
        XSSchema schema = this.getSchema(ns);
        if (schema == null) {
            return null;
        }
        return schema.getModelGroupDecl(localName);
    }

    @Override
    public XSAttGroupDecl getAttGroupDecl(String ns, String localName) {
        XSSchema schema = this.getSchema(ns);
        if (schema == null) {
            return null;
        }
        return schema.getAttGroupDecl(localName);
    }

    @Override
    public XSComplexType getComplexType(String ns, String localName) {
        XSSchema schema = this.getSchema(ns);
        if (schema == null) {
            return null;
        }
        return schema.getComplexType(localName);
    }

    @Override
    public XSIdentityConstraint getIdentityConstraint(String ns, String localName) {
        XSSchema schema = this.getSchema(ns);
        if (schema == null) {
            return null;
        }
        return schema.getIdentityConstraint(localName);
    }

    @Override
    public Iterator<XSElementDecl> iterateElementDecls() {
        return new Iterators.Map<XSElementDecl, XSSchema>(this.iterateSchema()){

            @Override
            protected Iterator<XSElementDecl> apply(XSSchema u) {
                return u.iterateElementDecls();
            }
        };
    }

    @Override
    public Iterator<XSType> iterateTypes() {
        return new Iterators.Map<XSType, XSSchema>(this.iterateSchema()){

            @Override
            protected Iterator<XSType> apply(XSSchema u) {
                return u.iterateTypes();
            }
        };
    }

    @Override
    public Iterator<XSAttributeDecl> iterateAttributeDecls() {
        return new Iterators.Map<XSAttributeDecl, XSSchema>(this.iterateSchema()){

            @Override
            protected Iterator<XSAttributeDecl> apply(XSSchema u) {
                return u.iterateAttributeDecls();
            }
        };
    }

    @Override
    public Iterator<XSAttGroupDecl> iterateAttGroupDecls() {
        return new Iterators.Map<XSAttGroupDecl, XSSchema>(this.iterateSchema()){

            @Override
            protected Iterator<XSAttGroupDecl> apply(XSSchema u) {
                return u.iterateAttGroupDecls();
            }
        };
    }

    @Override
    public Iterator<XSModelGroupDecl> iterateModelGroupDecls() {
        return new Iterators.Map<XSModelGroupDecl, XSSchema>(this.iterateSchema()){

            @Override
            protected Iterator<XSModelGroupDecl> apply(XSSchema u) {
                return u.iterateModelGroupDecls();
            }
        };
    }

    @Override
    public Iterator<XSSimpleType> iterateSimpleTypes() {
        return new Iterators.Map<XSSimpleType, XSSchema>(this.iterateSchema()){

            @Override
            protected Iterator<XSSimpleType> apply(XSSchema u) {
                return u.iterateSimpleTypes();
            }
        };
    }

    @Override
    public Iterator<XSComplexType> iterateComplexTypes() {
        return new Iterators.Map<XSComplexType, XSSchema>(this.iterateSchema()){

            @Override
            protected Iterator<XSComplexType> apply(XSSchema u) {
                return u.iterateComplexTypes();
            }
        };
    }

    @Override
    public Iterator<XSNotation> iterateNotations() {
        return new Iterators.Map<XSNotation, XSSchema>(this.iterateSchema()){

            @Override
            protected Iterator<XSNotation> apply(XSSchema u) {
                return u.iterateNotations();
            }
        };
    }

    @Override
    public Iterator<XSIdentityConstraint> iterateIdentityConstraints() {
        return new Iterators.Map<XSIdentityConstraint, XSSchema>(this.iterateSchema()){

            @Override
            protected Iterator<XSIdentityConstraint> apply(XSSchema u) {
                return u.getIdentityConstraints().values().iterator();
            }
        };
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

    @Override
    public XSContentType getEmpty() {
        return this.empty;
    }

    @Override
    public XSSimpleType getAnySimpleType() {
        return this.anySimpleType;
    }

    @Override
    public XSComplexType getAnyType() {
        return this.anyType;
    }

    private class AnySimpleType
    extends DeclarationImpl
    implements XSRestrictionSimpleType,
    Ref.SimpleType {
        AnySimpleType() {
            super(null, null, null, null, "http://www.w3.org/2001/XMLSchema", "anySimpleType", false);
        }

        @Override
        public SchemaImpl getOwnerSchema() {
            return SchemaSetImpl.this.createSchema("http://www.w3.org/2001/XMLSchema", null);
        }

        @Override
        public XSSimpleType asSimpleType() {
            return this;
        }

        @Override
        public XSComplexType asComplexType() {
            return null;
        }

        @Override
        public boolean isDerivedFrom(XSType t2) {
            return t2 == this || t2 == SchemaSetImpl.this.anyType;
        }

        @Override
        public boolean isSimpleType() {
            return true;
        }

        @Override
        public boolean isComplexType() {
            return false;
        }

        @Override
        public XSContentType asEmpty() {
            return null;
        }

        @Override
        public XSParticle asParticle() {
            return null;
        }

        @Override
        public XSType getBaseType() {
            return SchemaSetImpl.this.anyType;
        }

        @Override
        public XSSimpleType getSimpleBaseType() {
            return null;
        }

        @Override
        public int getDerivationMethod() {
            return 2;
        }

        @Override
        public Iterator<XSFacet> iterateDeclaredFacets() {
            return Iterators.empty();
        }

        @Override
        public Collection<? extends XSFacet> getDeclaredFacets() {
            return Collections.EMPTY_LIST;
        }

        @Override
        public void visit(XSSimpleTypeVisitor visitor) {
            visitor.restrictionSimpleType(this);
        }

        @Override
        public void visit(XSContentTypeVisitor visitor) {
            visitor.simpleType(this);
        }

        @Override
        public void visit(XSVisitor visitor) {
            visitor.simpleType(this);
        }

        @Override
        public <T> T apply(XSSimpleTypeFunction<T> f) {
            return f.restrictionSimpleType(this);
        }

        @Override
        public <T> T apply(XSContentTypeFunction<T> f) {
            return f.simpleType(this);
        }

        @Override
        public <T> T apply(XSFunction<T> f) {
            return f.simpleType(this);
        }

        @Override
        public XSVariety getVariety() {
            return XSVariety.ATOMIC;
        }

        @Override
        public XSSimpleType getPrimitiveType() {
            return this;
        }

        @Override
        public boolean isPrimitive() {
            return true;
        }

        @Override
        public XSListSimpleType getBaseListType() {
            return null;
        }

        @Override
        public XSUnionSimpleType getBaseUnionType() {
            return null;
        }

        @Override
        public XSFacet getFacet(String name) {
            return null;
        }

        @Override
        public List<XSFacet> getFacets(String name) {
            return Collections.EMPTY_LIST;
        }

        @Override
        public XSFacet getDeclaredFacet(String name) {
            return null;
        }

        @Override
        public List<XSFacet> getDeclaredFacets(String name) {
            return Collections.EMPTY_LIST;
        }

        @Override
        public boolean isRestriction() {
            return true;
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
        public boolean isFinal(XSVariety v) {
            return false;
        }

        @Override
        public XSRestrictionSimpleType asRestriction() {
            return this;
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
        public XSSimpleType getType() {
            return this;
        }

        @Override
        public XSSimpleType getRedefinedBy() {
            return null;
        }

        @Override
        public int getRedefinedCount() {
            return 0;
        }

        @Override
        public XSType[] listSubstitutables() {
            return Util.listSubstitutables(this);
        }
    }

    private class AnyType
    extends DeclarationImpl
    implements XSComplexType,
    Ref.Type {
        private final WildcardImpl anyWildcard;
        private final XSContentType contentType;

        AnyType() {
            super(null, null, null, null, "http://www.w3.org/2001/XMLSchema", "anyType", false);
            this.anyWildcard = new WildcardImpl.Any(null, null, null, null, 3);
            this.contentType = new ParticleImpl(null, null, (Ref.Term)new ModelGroupImpl(null, null, null, null, XSModelGroup.SEQUENCE, new ParticleImpl[]{new ParticleImpl(null, null, (Ref.Term)this.anyWildcard, null, -1, 0)}), null, 1, 1);
        }

        @Override
        public SchemaImpl getOwnerSchema() {
            return SchemaSetImpl.this.createSchema("http://www.w3.org/2001/XMLSchema", null);
        }

        @Override
        public boolean isAbstract() {
            return false;
        }

        @Override
        public XSWildcard getAttributeWildcard() {
            return this.anyWildcard;
        }

        @Override
        public XSAttributeUse getAttributeUse(String nsURI, String localName) {
            return null;
        }

        public Iterator<XSAttributeUse> iterateAttributeUses() {
            return Iterators.empty();
        }

        @Override
        public XSAttributeUse getDeclaredAttributeUse(String nsURI, String localName) {
            return null;
        }

        public Iterator<XSAttributeUse> iterateDeclaredAttributeUses() {
            return Iterators.empty();
        }

        public Iterator<XSAttGroupDecl> iterateAttGroups() {
            return Iterators.empty();
        }

        public Collection<XSAttributeUse> getAttributeUses() {
            return Collections.EMPTY_LIST;
        }

        @Override
        public Collection<? extends XSAttributeUse> getDeclaredAttributeUses() {
            return Collections.EMPTY_LIST;
        }

        @Override
        public Collection<? extends XSAttGroupDecl> getAttGroups() {
            return Collections.EMPTY_LIST;
        }

        @Override
        public boolean isFinal(int i) {
            return false;
        }

        @Override
        public boolean isSubstitutionProhibited(int i) {
            return false;
        }

        @Override
        public boolean isMixed() {
            return true;
        }

        @Override
        public XSContentType getContentType() {
            return this.contentType;
        }

        @Override
        public XSContentType getExplicitContent() {
            return null;
        }

        @Override
        public XSType getBaseType() {
            return this;
        }

        @Override
        public XSSimpleType asSimpleType() {
            return null;
        }

        @Override
        public XSComplexType asComplexType() {
            return this;
        }

        @Override
        public boolean isDerivedFrom(XSType t2) {
            return t2 == this;
        }

        @Override
        public boolean isSimpleType() {
            return false;
        }

        @Override
        public boolean isComplexType() {
            return true;
        }

        public XSContentType asEmpty() {
            return null;
        }

        @Override
        public int getDerivationMethod() {
            return 2;
        }

        @Override
        public XSElementDecl getScope() {
            return null;
        }

        @Override
        public void visit(XSVisitor visitor) {
            visitor.complexType(this);
        }

        @Override
        public <T> T apply(XSFunction<T> f) {
            return f.complexType(this);
        }

        @Override
        public XSType getType() {
            return this;
        }

        @Override
        public XSComplexType getRedefinedBy() {
            return null;
        }

        @Override
        public int getRedefinedCount() {
            return 0;
        }

        @Override
        public XSType[] listSubstitutables() {
            return Util.listSubstitutables(this);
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
}

