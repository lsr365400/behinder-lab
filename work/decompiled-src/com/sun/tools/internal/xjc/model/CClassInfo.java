/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JCodeModel;
import com.sun.codemodel.internal.JPackage;
import com.sun.istack.internal.Nullable;
import com.sun.tools.internal.xjc.Language;
import com.sun.tools.internal.xjc.model.AbstractCElement;
import com.sun.tools.internal.xjc.model.CClass;
import com.sun.tools.internal.xjc.model.CClassInfoParent;
import com.sun.tools.internal.xjc.model.CClassRef;
import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.tools.internal.xjc.model.CElementInfo;
import com.sun.tools.internal.xjc.model.CNonElement;
import com.sun.tools.internal.xjc.model.CPropertyInfo;
import com.sun.tools.internal.xjc.model.Constructor;
import com.sun.tools.internal.xjc.model.Model;
import com.sun.tools.internal.xjc.model.nav.NClass;
import com.sun.tools.internal.xjc.model.nav.NType;
import com.sun.tools.internal.xjc.outline.Aspect;
import com.sun.tools.internal.xjc.outline.Outline;
import com.sun.tools.internal.xjc.reader.Ring;
import com.sun.tools.internal.xjc.reader.xmlschema.BGMBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIFactoryMethod;
import com.sun.xml.internal.bind.v2.model.core.ClassInfo;
import com.sun.xml.internal.bind.v2.model.core.Element;
import com.sun.xml.internal.xsom.XSComponent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlID;
import javax.xml.bind.annotation.XmlIDREF;
import javax.xml.namespace.QName;
import org.xml.sax.Locator;

public final class CClassInfo
extends AbstractCElement
implements ClassInfo<NType, NClass>,
CClassInfoParent,
CClass,
NClass {
    @XmlIDREF
    private CClass baseClass;
    private CClassInfo firstSubclass;
    private CClassInfo nextSibling = null;
    private final QName typeName;
    @Nullable
    private String squeezedName;
    @Nullable
    private final QName elementName;
    private boolean isOrdered = true;
    private final List<CPropertyInfo> properties = new ArrayList<CPropertyInfo>();
    public String javadoc;
    @XmlIDREF
    private final CClassInfoParent parent;
    public final String shortName;
    @Nullable
    private String implClass;
    public final Model model;
    private boolean hasAttributeWildcard;
    private static final CClassInfoParent.Visitor<String> calcSqueezedName = new CClassInfoParent.Visitor<String>(){

        @Override
        public String onBean(CClassInfo bean) {
            return bean.parent.accept(this) + bean.shortName;
        }

        @Override
        public String onElement(CElementInfo element) {
            return element.parent.accept(this) + element.shortName();
        }

        @Override
        public String onPackage(JPackage pkg) {
            return "";
        }
    };
    private Set<JClass> _implements = null;
    private final List<Constructor> constructors = new ArrayList<Constructor>(1);

    public CClassInfo(Model model, JPackage pkg, String shortName, Locator location, QName typeName, QName elementName, XSComponent source2, CCustomizations customizations) {
        this(model, model.getPackage(pkg), shortName, location, typeName, elementName, source2, customizations);
    }

    public CClassInfo(Model model, CClassInfoParent p, String shortName, Locator location, QName typeName, QName elementName, XSComponent source2, CCustomizations customizations) {
        super(model, source2, location, customizations);
        BIFactoryMethod factoryMethod;
        this.model = model;
        this.parent = p;
        this.shortName = model.allocator.assignClassName(this.parent, shortName);
        this.typeName = typeName;
        this.elementName = elementName;
        Language schemaLanguage = model.options.getSchemaLanguage();
        if (schemaLanguage != null && (schemaLanguage.equals((Object)Language.XMLSCHEMA) || schemaLanguage.equals((Object)Language.WSDL)) && (factoryMethod = Ring.get(BGMBuilder.class).getBindInfo(source2).get(BIFactoryMethod.class)) != null) {
            factoryMethod.markAsAcknowledged();
            this.squeezedName = factoryMethod.name;
        }
        model.add(this);
    }

    public CClassInfo(Model model, JCodeModel cm, String fullName, Locator location, QName typeName, QName elementName, XSComponent source2, CCustomizations customizations) {
        super(model, source2, location, customizations);
        this.model = model;
        int idx = fullName.indexOf(46);
        if (idx < 0) {
            this.parent = model.getPackage(cm.rootPackage());
            this.shortName = model.allocator.assignClassName(this.parent, fullName);
        } else {
            this.parent = model.getPackage(cm._package(fullName.substring(0, idx)));
            this.shortName = model.allocator.assignClassName(this.parent, fullName.substring(idx + 1));
        }
        this.typeName = typeName;
        this.elementName = elementName;
        model.add(this);
    }

    @Override
    public boolean hasAttributeWildcard() {
        return this.hasAttributeWildcard;
    }

    public void hasAttributeWildcard(boolean hasAttributeWildcard) {
        this.hasAttributeWildcard = hasAttributeWildcard;
    }

    @Override
    public boolean hasSubClasses() {
        return this.firstSubclass != null;
    }

    @Override
    public boolean declaresAttributeWildcard() {
        return this.hasAttributeWildcard && !this.inheritsAttributeWildcard();
    }

    @Override
    public boolean inheritsAttributeWildcard() {
        if (this.getRefBaseClass() != null) {
            CClassRef cref = (CClassRef)this.baseClass;
            if (cref.getSchemaComponent().getForeignAttributes().size() > 0) {
                return true;
            }
        } else {
            for (CClassInfo c = this.getBaseClass(); c != null; c = c.getBaseClass()) {
                if (!c.hasAttributeWildcard) continue;
                return true;
            }
        }
        return false;
    }

    @Override
    public NClass getClazz() {
        return this;
    }

    public CClassInfo getScope() {
        return null;
    }

    @Override
    @XmlID
    public String getName() {
        return this.fullName();
    }

    @XmlElement
    public String getSqueezedName() {
        if (this.squeezedName != null) {
            return this.squeezedName;
        }
        return calcSqueezedName.onBean(this);
    }

    @Override
    public List<CPropertyInfo> getProperties() {
        return this.properties;
    }

    @Override
    public boolean hasValueProperty() {
        throw new UnsupportedOperationException();
    }

    public CPropertyInfo getProperty(String name) {
        for (CPropertyInfo p : this.properties) {
            if (!p.getName(false).equals(name)) continue;
            return p;
        }
        return null;
    }

    @Override
    public boolean hasProperties() {
        return !this.getProperties().isEmpty();
    }

    @Override
    public boolean isElement() {
        return this.elementName != null;
    }

    @Override
    @Deprecated
    public CNonElement getInfo() {
        return this;
    }

    @Override
    public Element<NType, NClass> asElement() {
        if (this.isElement()) {
            return this;
        }
        return null;
    }

    @Override
    public boolean isOrdered() {
        return this.isOrdered;
    }

    @Override
    public boolean isFinal() {
        return false;
    }

    public void setOrdered(boolean value) {
        this.isOrdered = value;
    }

    @Override
    public QName getElementName() {
        return this.elementName;
    }

    @Override
    public QName getTypeName() {
        return this.typeName;
    }

    @Override
    public boolean isSimpleType() {
        throw new UnsupportedOperationException();
    }

    @Override
    public String fullName() {
        String r = this.parent.fullName();
        if (r.length() == 0) {
            return this.shortName;
        }
        return r + '.' + this.shortName;
    }

    public CClassInfoParent parent() {
        return this.parent;
    }

    public void setUserSpecifiedImplClass(String implClass) {
        assert (this.implClass == null);
        assert (implClass != null);
        this.implClass = implClass;
    }

    public String getUserSpecifiedImplClass() {
        return this.implClass;
    }

    public void addProperty(CPropertyInfo prop) {
        if (prop.ref().isEmpty()) {
            return;
        }
        prop.setParent(this);
        this.properties.add(prop);
    }

    public void setBaseClass(CClass base) {
        assert (this.baseClass == null);
        assert (base != null);
        this.baseClass = base;
        assert (this.nextSibling == null);
        if (base instanceof CClassInfo) {
            CClassInfo realBase = (CClassInfo)base;
            this.nextSibling = realBase.firstSubclass;
            realBase.firstSubclass = this;
        }
    }

    public CClassInfo getBaseClass() {
        if (this.baseClass instanceof CClassInfo) {
            return (CClassInfo)this.baseClass;
        }
        return null;
    }

    public CClassRef getRefBaseClass() {
        if (this.baseClass instanceof CClassRef) {
            return (CClassRef)this.baseClass;
        }
        return null;
    }

    public Iterator<CClassInfo> listSubclasses() {
        return new Iterator<CClassInfo>(){
            CClassInfo cur;
            {
                this.cur = CClassInfo.this.firstSubclass;
            }

            @Override
            public boolean hasNext() {
                return this.cur != null;
            }

            @Override
            public CClassInfo next() {
                CClassInfo r = this.cur;
                this.cur = this.cur.nextSibling;
                return r;
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
        };
    }

    public CClassInfo getSubstitutionHead() {
        CClassInfo c;
        for (c = this.getBaseClass(); c != null && !c.isElement(); c = c.getBaseClass()) {
        }
        return c;
    }

    public void _implements(JClass c) {
        if (this._implements == null) {
            this._implements = new HashSet<JClass>();
        }
        this._implements.add(c);
    }

    public void addConstructor(String ... fieldNames) {
        this.constructors.add(new Constructor(fieldNames));
    }

    public Collection<? extends Constructor> getConstructors() {
        return this.constructors;
    }

    @Override
    public final <T> T accept(CClassInfoParent.Visitor<T> visitor) {
        return visitor.onBean(this);
    }

    @Override
    public JPackage getOwnerPackage() {
        return this.parent.getOwnerPackage();
    }

    @Override
    public final NClass getType() {
        return this;
    }

    @Override
    public final JClass toType(Outline o, Aspect aspect) {
        switch (aspect) {
            case IMPLEMENTATION: {
                return o.getClazz((CClassInfo)this).implRef;
            }
            case EXPOSED: {
                return o.getClazz((CClassInfo)this).ref;
            }
        }
        throw new IllegalStateException();
    }

    @Override
    public boolean isBoxedType() {
        return false;
    }

    public String toString() {
        return this.fullName();
    }
}

