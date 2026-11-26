/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.tools.internal.xjc.model.CAdapter;
import com.sun.tools.internal.xjc.model.CBuiltinLeafInfo;
import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.tools.internal.xjc.model.CElement;
import com.sun.tools.internal.xjc.model.CElementInfo;
import com.sun.tools.internal.xjc.model.CPropertyInfo;
import com.sun.tools.internal.xjc.model.CPropertyVisitor;
import com.sun.tools.internal.xjc.model.CTypeInfo;
import com.sun.tools.internal.xjc.model.CWildcardTypeInfo;
import com.sun.tools.internal.xjc.model.nav.NClass;
import com.sun.tools.internal.xjc.model.nav.NType;
import com.sun.tools.internal.xjc.model.nav.NavigatorImpl;
import com.sun.xml.internal.bind.v2.model.core.ID;
import com.sun.xml.internal.bind.v2.model.core.PropertyKind;
import com.sun.xml.internal.bind.v2.model.core.ReferencePropertyInfo;
import com.sun.xml.internal.bind.v2.model.core.WildcardMode;
import com.sun.xml.internal.xsom.XSComponent;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.activation.MimeType;
import javax.xml.bind.annotation.W3CDomHandler;
import javax.xml.namespace.QName;
import org.xml.sax.Locator;

public final class CReferencePropertyInfo
extends CPropertyInfo
implements ReferencePropertyInfo<NType, NClass> {
    private final boolean required;
    private final Set<CElement> elements = new HashSet<CElement>();
    private final boolean isMixed;
    private WildcardMode wildcard;
    private boolean dummy;
    private boolean content;
    private boolean isMixedExtendedCust = false;

    public CReferencePropertyInfo(String name, boolean collection, boolean required, boolean isMixed, XSComponent source2, CCustomizations customizations, Locator locator, boolean dummy, boolean content, boolean isMixedExtended) {
        super(name, (collection || isMixed) && !dummy, source2, customizations, locator);
        this.isMixed = isMixed;
        this.required = required;
        this.dummy = dummy;
        this.content = content;
        this.isMixedExtendedCust = isMixedExtended;
    }

    public Set<? extends CTypeInfo> ref() {
        final class RefList
        extends HashSet<CTypeInfo> {
            RefList() {
                super(CReferencePropertyInfo.this.elements.size());
                this.addAll(CReferencePropertyInfo.this.elements);
            }

            @Override
            public boolean addAll(Collection<? extends CTypeInfo> col) {
                boolean r = false;
                for (CTypeInfo cTypeInfo : col) {
                    if (cTypeInfo instanceof CElementInfo) {
                        r |= this.addAll((Collection<? extends CTypeInfo>)((CElementInfo)cTypeInfo).getSubstitutionMembers());
                    }
                    r |= this.add(cTypeInfo);
                }
                return r;
            }
        }
        RefList r = new RefList();
        if (this.wildcard != null) {
            if (this.wildcard.allowDom) {
                r.add(CWildcardTypeInfo.INSTANCE);
            }
            if (this.wildcard.allowTypedObject) {
                r.add(CBuiltinLeafInfo.ANYTYPE);
            }
        }
        if (this.isMixed()) {
            r.add(CBuiltinLeafInfo.STRING);
        }
        return r;
    }

    @Override
    public Set<CElement> getElements() {
        return this.elements;
    }

    @Override
    public boolean isMixed() {
        return this.isMixed;
    }

    public boolean isDummy() {
        return this.dummy;
    }

    public boolean isContent() {
        return this.content;
    }

    public boolean isMixedExtendedCust() {
        return this.isMixedExtendedCust;
    }

    @Override
    @Deprecated
    public QName getXmlName() {
        return null;
    }

    @Override
    public boolean isUnboxable() {
        return false;
    }

    @Override
    public boolean isOptionalPrimitive() {
        return false;
    }

    @Override
    public <V> V accept(CPropertyVisitor<V> visitor) {
        return visitor.onReference(this);
    }

    @Override
    public CAdapter getAdapter() {
        return null;
    }

    @Override
    public final PropertyKind kind() {
        return PropertyKind.REFERENCE;
    }

    @Override
    public ID id() {
        return ID.NONE;
    }

    @Override
    public WildcardMode getWildcard() {
        return this.wildcard;
    }

    public void setWildcard(WildcardMode mode) {
        this.wildcard = mode;
    }

    @Override
    public NClass getDOMHandler() {
        if (this.getWildcard() != null) {
            return NavigatorImpl.create(W3CDomHandler.class);
        }
        return null;
    }

    @Override
    public MimeType getExpectedMimeType() {
        return null;
    }

    @Override
    public boolean isCollectionNillable() {
        return false;
    }

    @Override
    public boolean isCollectionRequired() {
        return false;
    }

    @Override
    public QName getSchemaType() {
        return null;
    }

    @Override
    public boolean isRequired() {
        return this.required;
    }

    @Override
    public QName collectElementNames(Map<QName, CPropertyInfo> table) {
        for (CElement e : this.elements) {
            QName n = e.getElementName();
            if (table.containsKey(n)) {
                return n;
            }
            table.put(n, this);
        }
        return null;
    }
}

