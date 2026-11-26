/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.tools.internal.xjc.model.CAdapter;
import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.tools.internal.xjc.model.CNonElement;
import com.sun.tools.internal.xjc.model.CPropertyInfo;
import com.sun.tools.internal.xjc.model.CPropertyVisitor;
import com.sun.tools.internal.xjc.model.CTypeRef;
import com.sun.tools.internal.xjc.model.nav.NClass;
import com.sun.tools.internal.xjc.model.nav.NType;
import com.sun.xml.internal.bind.v2.model.core.ElementPropertyInfo;
import com.sun.xml.internal.bind.v2.model.core.ID;
import com.sun.xml.internal.bind.v2.model.core.PropertyKind;
import com.sun.xml.internal.xsom.XSComponent;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.activation.MimeType;
import javax.xml.namespace.QName;
import org.xml.sax.Locator;

public final class CElementPropertyInfo
extends CPropertyInfo
implements ElementPropertyInfo<NType, NClass> {
    private final boolean required;
    private final MimeType expectedMimeType;
    private CAdapter adapter;
    private final boolean isValueList;
    private ID id;
    private final List<CTypeRef> types = new ArrayList<CTypeRef>();
    private final List<CNonElement> ref = new AbstractList<CNonElement>(){

        @Override
        public CNonElement get(int index) {
            return CElementPropertyInfo.this.getTypes().get(index).getTarget();
        }

        @Override
        public int size() {
            return CElementPropertyInfo.this.getTypes().size();
        }
    };

    public CElementPropertyInfo(String name, CollectionMode collection, ID id, MimeType expectedMimeType, XSComponent source2, CCustomizations customizations, Locator locator, boolean required) {
        super(name, collection.col, source2, customizations, locator);
        this.required = required;
        this.id = id;
        this.expectedMimeType = expectedMimeType;
        this.isValueList = collection.val;
    }

    @Override
    public ID id() {
        return this.id;
    }

    @Override
    public List<CTypeRef> getTypes() {
        return this.types;
    }

    public List<CNonElement> ref() {
        return this.ref;
    }

    @Override
    public QName getSchemaType() {
        if (this.types.size() != 1) {
            return null;
        }
        CTypeRef t2 = this.types.get(0);
        if (CElementPropertyInfo.needsExplicitTypeName(t2.getTarget(), t2.typeName)) {
            return t2.typeName;
        }
        return null;
    }

    @Override
    @Deprecated
    public QName getXmlName() {
        return null;
    }

    @Override
    public boolean isCollectionRequired() {
        return false;
    }

    @Override
    public boolean isCollectionNillable() {
        return false;
    }

    @Override
    public boolean isRequired() {
        return this.required;
    }

    @Override
    public boolean isValueList() {
        return this.isValueList;
    }

    @Override
    public boolean isUnboxable() {
        if (!this.isCollection() && !this.required) {
            return false;
        }
        for (CTypeRef t2 : this.getTypes()) {
            if (!t2.isNillable()) continue;
            return false;
        }
        return super.isUnboxable();
    }

    @Override
    public boolean isOptionalPrimitive() {
        for (CTypeRef t2 : this.getTypes()) {
            if (!t2.isNillable()) continue;
            return false;
        }
        return !this.isCollection() && !this.required && super.isUnboxable();
    }

    @Override
    public <V> V accept(CPropertyVisitor<V> visitor) {
        return visitor.onElement(this);
    }

    @Override
    public CAdapter getAdapter() {
        return this.adapter;
    }

    public void setAdapter(CAdapter a) {
        assert (this.adapter == null);
        this.adapter = a;
    }

    @Override
    public final PropertyKind kind() {
        return PropertyKind.ELEMENT;
    }

    @Override
    public MimeType getExpectedMimeType() {
        return this.expectedMimeType;
    }

    @Override
    public QName collectElementNames(Map<QName, CPropertyInfo> table) {
        for (CTypeRef t2 : this.types) {
            QName n = t2.getTagName();
            if (table.containsKey(n)) {
                return n;
            }
            table.put(n, this);
        }
        return null;
    }

    public static enum CollectionMode {
        NOT_REPEATED(false, false),
        REPEATED_ELEMENT(true, false),
        REPEATED_VALUE(true, true);

        private final boolean col;
        private final boolean val;

        private CollectionMode(boolean col, boolean val) {
            this.col = col;
            this.val = val;
        }

        public boolean isRepeated() {
            return this.col;
        }
    }
}

