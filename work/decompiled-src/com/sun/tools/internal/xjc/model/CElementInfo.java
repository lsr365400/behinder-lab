/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.codemodel.internal.JPackage;
import com.sun.codemodel.internal.JType;
import com.sun.istack.internal.Nullable;
import com.sun.tools.internal.xjc.model.AbstractCElement;
import com.sun.tools.internal.xjc.model.CClassInfo;
import com.sun.tools.internal.xjc.model.CClassInfoParent;
import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.tools.internal.xjc.model.CElementPropertyInfo;
import com.sun.tools.internal.xjc.model.CNonElement;
import com.sun.tools.internal.xjc.model.CTypeRef;
import com.sun.tools.internal.xjc.model.Model;
import com.sun.tools.internal.xjc.model.TypeUse;
import com.sun.tools.internal.xjc.model.nav.NClass;
import com.sun.tools.internal.xjc.model.nav.NType;
import com.sun.tools.internal.xjc.model.nav.NavigatorImpl;
import com.sun.tools.internal.xjc.outline.Aspect;
import com.sun.tools.internal.xjc.outline.Outline;
import com.sun.tools.internal.xjc.reader.Ring;
import com.sun.tools.internal.xjc.reader.xmlschema.BGMBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIFactoryMethod;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIInlineBinaryData;
import com.sun.xml.internal.bind.v2.model.core.ElementInfo;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XmlString;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.namespace.QName;
import org.xml.sax.Locator;

public final class CElementInfo
extends AbstractCElement
implements ElementInfo<NType, NClass>,
NType,
CClassInfoParent {
    private final QName tagName;
    private NType type;
    private String className;
    public final CClassInfoParent parent;
    private CElementInfo substitutionHead;
    private Set<CElementInfo> substitutionMembers;
    private final Model model;
    private CElementPropertyInfo property;
    @Nullable
    private String squeezedName;

    public CElementInfo(Model model, QName tagName, CClassInfoParent parent, TypeUse contentType, XmlString defaultValue, XSElementDecl source2, CCustomizations customizations, Locator location) {
        super(model, source2, location, customizations);
        this.tagName = tagName;
        this.model = model;
        this.parent = parent;
        if (contentType != null) {
            this.initContentType(contentType, source2, defaultValue);
        }
        model.add(this);
    }

    public CElementInfo(Model model, QName tagName, CClassInfoParent parent, String className, CCustomizations customizations, Locator location) {
        this(model, tagName, parent, null, null, null, customizations, location);
        this.className = className;
    }

    public void initContentType(TypeUse contentType, @Nullable XSElementDecl source2, XmlString defaultValue) {
        assert (this.property == null);
        this.property = new CElementPropertyInfo("Value", contentType.isCollection() ? CElementPropertyInfo.CollectionMode.REPEATED_VALUE : CElementPropertyInfo.CollectionMode.NOT_REPEATED, contentType.idUse(), contentType.getExpectedMimeType(), source2, null, this.getLocator(), true);
        this.property.setAdapter(contentType.getAdapterUse());
        BIInlineBinaryData.handle(source2, this.property);
        this.property.getTypes().add(new CTypeRef(contentType.getInfo(), this.tagName, CTypeRef.getSimpleTypeName(source2), true, defaultValue));
        this.type = NavigatorImpl.createParameterizedType(NavigatorImpl.theInstance.ref(JAXBElement.class), this.getContentInMemoryType());
        BIFactoryMethod factoryMethod = Ring.get(BGMBuilder.class).getBindInfo(source2).get(BIFactoryMethod.class);
        if (factoryMethod != null) {
            factoryMethod.markAsAcknowledged();
            this.squeezedName = factoryMethod.name;
        }
    }

    public final String getDefaultValue() {
        return this.getProperty().getTypes().get(0).getDefaultValue();
    }

    public final JPackage _package() {
        return this.parent.getOwnerPackage();
    }

    public CNonElement getContentType() {
        return (CNonElement)this.getProperty().ref().get(0);
    }

    @Override
    public NType getContentInMemoryType() {
        if (this.getProperty().getAdapter() == null) {
            NType itemType = (NType)this.getContentType().getType();
            if (!this.property.isCollection()) {
                return itemType;
            }
            return NavigatorImpl.createParameterizedType(List.class, itemType);
        }
        return (NType)this.getProperty().getAdapter().customType;
    }

    public CElementPropertyInfo getProperty() {
        return this.property;
    }

    public CClassInfo getScope() {
        if (this.parent instanceof CClassInfo) {
            return (CClassInfo)this.parent;
        }
        return null;
    }

    @Override
    public NType getType() {
        return this;
    }

    @Override
    public QName getElementName() {
        return this.tagName;
    }

    @Override
    public JType toType(Outline o, Aspect aspect) {
        if (this.className == null) {
            return this.type.toType(o, aspect);
        }
        return o.getElement((CElementInfo)this).implClass;
    }

    @XmlElement
    public String getSqueezedName() {
        if (this.squeezedName != null) {
            return this.squeezedName;
        }
        StringBuilder b = new StringBuilder();
        CClassInfo s = this.getScope();
        if (s != null) {
            b.append(s.getSqueezedName());
        }
        if (this.className != null) {
            b.append(this.className);
        } else {
            b.append(this.model.getNameConverter().toClassName(this.tagName.getLocalPart()));
        }
        return b.toString();
    }

    @Override
    public CElementInfo getSubstitutionHead() {
        return this.substitutionHead;
    }

    @Override
    public Collection<CElementInfo> getSubstitutionMembers() {
        if (this.substitutionMembers == null) {
            return Collections.emptyList();
        }
        return this.substitutionMembers;
    }

    public void setSubstitutionHead(CElementInfo substitutionHead) {
        assert (this.substitutionHead == null);
        assert (substitutionHead != null);
        this.substitutionHead = substitutionHead;
        if (substitutionHead.substitutionMembers == null) {
            substitutionHead.substitutionMembers = new HashSet<CElementInfo>();
        }
        substitutionHead.substitutionMembers.add(this);
    }

    @Override
    public boolean isBoxedType() {
        return false;
    }

    @Override
    public String fullName() {
        if (this.className == null) {
            return this.type.fullName();
        }
        String r = this.parent.fullName();
        if (r.length() == 0) {
            return this.className;
        }
        return r + '.' + this.className;
    }

    @Override
    public <T> T accept(CClassInfoParent.Visitor<T> visitor) {
        return visitor.onElement(this);
    }

    @Override
    public JPackage getOwnerPackage() {
        return this.parent.getOwnerPackage();
    }

    public String shortName() {
        return this.className;
    }

    public boolean hasClass() {
        return this.className != null;
    }
}

