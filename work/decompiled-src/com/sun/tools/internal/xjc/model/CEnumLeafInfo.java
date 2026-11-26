/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JExpression;
import com.sun.tools.internal.xjc.model.CAdapter;
import com.sun.tools.internal.xjc.model.CClassInfoParent;
import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.tools.internal.xjc.model.CEnumConstant;
import com.sun.tools.internal.xjc.model.CNonElement;
import com.sun.tools.internal.xjc.model.Model;
import com.sun.tools.internal.xjc.model.nav.NClass;
import com.sun.tools.internal.xjc.model.nav.NType;
import com.sun.tools.internal.xjc.outline.Aspect;
import com.sun.tools.internal.xjc.outline.Outline;
import com.sun.xml.internal.bind.v2.model.annotation.Locatable;
import com.sun.xml.internal.bind.v2.model.core.Element;
import com.sun.xml.internal.bind.v2.model.core.EnumLeafInfo;
import com.sun.xml.internal.bind.v2.model.core.ID;
import com.sun.xml.internal.bind.v2.model.core.NonElement;
import com.sun.xml.internal.bind.v2.runtime.Location;
import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XmlString;
import java.util.Collection;
import javax.activation.MimeType;
import javax.xml.namespace.QName;
import org.xml.sax.Locator;

public final class CEnumLeafInfo
implements EnumLeafInfo<NType, NClass>,
NClass,
CNonElement {
    public final Model model;
    public final CClassInfoParent parent;
    public final String shortName;
    private final QName typeName;
    private final XSComponent source;
    public final CNonElement base;
    public final Collection<CEnumConstant> members;
    private final CCustomizations customizations;
    private final Locator sourceLocator;
    public String javadoc;

    public CEnumLeafInfo(Model model, QName typeName, CClassInfoParent container, String shortName, CNonElement base, Collection<CEnumConstant> _members, XSComponent source2, CCustomizations customizations, Locator _sourceLocator) {
        this.model = model;
        this.parent = container;
        this.shortName = model.allocator.assignClassName(this.parent, shortName);
        this.base = base;
        this.members = _members;
        this.source = source2;
        if (customizations == null) {
            customizations = CCustomizations.EMPTY;
        }
        this.customizations = customizations;
        this.sourceLocator = _sourceLocator;
        this.typeName = typeName;
        for (CEnumConstant mem : this.members) {
            mem.setParent(this);
        }
        model.add(this);
    }

    @Override
    public Locator getLocator() {
        return this.sourceLocator;
    }

    @Override
    public QName getTypeName() {
        return this.typeName;
    }

    @Override
    public NType getType() {
        return this;
    }

    @Override
    public boolean canBeReferencedByIDREF() {
        return false;
    }

    @Override
    public boolean isElement() {
        return false;
    }

    @Override
    public QName getElementName() {
        return null;
    }

    @Override
    public Element<NType, NClass> asElement() {
        return null;
    }

    @Override
    public NClass getClazz() {
        return this;
    }

    @Override
    public XSComponent getSchemaComponent() {
        return this.source;
    }

    @Override
    public JClass toType(Outline o, Aspect aspect) {
        return o.getEnum((CEnumLeafInfo)this).clazz;
    }

    @Override
    public boolean isAbstract() {
        return false;
    }

    @Override
    public boolean isBoxedType() {
        return false;
    }

    @Override
    public String fullName() {
        return this.parent.fullName() + '.' + this.shortName;
    }

    public boolean isPrimitive() {
        return false;
    }

    @Override
    public boolean isSimpleType() {
        return true;
    }

    public boolean needsValueField() {
        for (CEnumConstant cec : this.members) {
            if (cec.getName().equals(cec.getLexicalValue())) continue;
            return true;
        }
        return false;
    }

    @Override
    public JExpression createConstant(Outline outline, XmlString literal) {
        JClass type = this.toType(outline, Aspect.EXPOSED);
        for (CEnumConstant mem : this.members) {
            if (!mem.getLexicalValue().equals(literal.value)) continue;
            return type.staticRef(mem.getName());
        }
        return null;
    }

    @Override
    @Deprecated
    public boolean isCollection() {
        return false;
    }

    @Override
    @Deprecated
    public CAdapter getAdapterUse() {
        return null;
    }

    @Override
    @Deprecated
    public CNonElement getInfo() {
        return this;
    }

    @Override
    public ID idUse() {
        return ID.NONE;
    }

    @Override
    public MimeType getExpectedMimeType() {
        return null;
    }

    public Collection<CEnumConstant> getConstants() {
        return this.members;
    }

    @Override
    public NonElement<NType, NClass> getBaseType() {
        return this.base;
    }

    @Override
    public CCustomizations getCustomizations() {
        return this.customizations;
    }

    @Override
    public Locatable getUpstream() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Location getLocation() {
        throw new UnsupportedOperationException();
    }
}

