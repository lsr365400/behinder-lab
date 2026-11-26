/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JJavaName;
import com.sun.codemodel.internal.JType;
import com.sun.tools.internal.xjc.generator.bean.field.FieldRenderer;
import com.sun.tools.internal.xjc.model.CAdapter;
import com.sun.tools.internal.xjc.model.CClassInfo;
import com.sun.tools.internal.xjc.model.CCustomizable;
import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.tools.internal.xjc.model.CDefaultValue;
import com.sun.tools.internal.xjc.model.CPropertyVisitor;
import com.sun.tools.internal.xjc.model.CTypeInfo;
import com.sun.tools.internal.xjc.model.Model;
import com.sun.tools.internal.xjc.model.TypeUse;
import com.sun.tools.internal.xjc.model.nav.NClass;
import com.sun.tools.internal.xjc.model.nav.NType;
import com.sun.tools.internal.xjc.reader.Ring;
import com.sun.xml.internal.bind.api.impl.NameConverter;
import com.sun.xml.internal.bind.v2.model.core.PropertyInfo;
import com.sun.xml.internal.bind.v2.runtime.RuntimeUtil;
import com.sun.xml.internal.xsom.XSComponent;
import java.lang.annotation.Annotation;
import java.util.Collection;
import java.util.Map;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import javax.xml.namespace.QName;
import org.xml.sax.Locator;

public abstract class CPropertyInfo
implements PropertyInfo<NType, NClass>,
CCustomizable {
    @XmlTransient
    private CClassInfo parent;
    private String privateName;
    private String publicName;
    private final boolean isCollection;
    @XmlTransient
    public final Locator locator;
    private final XSComponent source;
    public JType baseType;
    public String javadoc = "";
    public boolean inlineBinaryData;
    @XmlJavaTypeAdapter(value=RuntimeUtil.ToStringAdapter.class)
    public FieldRenderer realization;
    public CDefaultValue defaultValue;
    private final CCustomizations customizations;

    protected CPropertyInfo(String name, boolean collection, XSComponent source2, CCustomizations customizations, Locator locator) {
        this.publicName = name;
        String n = null;
        Model m = Ring.get(Model.class);
        n = m != null ? m.getNameConverter().toVariableName(name) : NameConverter.standard.toVariableName(name);
        if (!JJavaName.isJavaIdentifier(n)) {
            n = '_' + n;
        }
        this.privateName = n;
        this.isCollection = collection;
        this.locator = locator;
        this.customizations = customizations == null ? CCustomizations.EMPTY : customizations;
        this.source = source2;
    }

    final void setParent(CClassInfo parent) {
        assert (this.parent == null);
        assert (parent != null);
        this.parent = parent;
        this.customizations.setParent(parent.model, this);
    }

    public CTypeInfo parent() {
        return this.parent;
    }

    @Override
    public Locator getLocator() {
        return this.locator;
    }

    @Override
    public final XSComponent getSchemaComponent() {
        return this.source;
    }

    public abstract CAdapter getAdapter();

    @Override
    public String getName() {
        return this.getName(false);
    }

    public String getName(boolean isPublic) {
        return isPublic ? this.publicName : this.privateName;
    }

    public void setName(boolean isPublic, String newName) {
        if (isPublic) {
            this.publicName = newName;
        } else {
            this.privateName = newName;
        }
    }

    @Override
    public String displayName() {
        return this.parent.toString() + '#' + this.getName(false);
    }

    @Override
    public boolean isCollection() {
        return this.isCollection;
    }

    @Override
    public abstract Collection<? extends CTypeInfo> ref();

    public boolean isUnboxable() {
        Collection<? extends CTypeInfo> ts = this.ref();
        if (ts.size() != 1) {
            return false;
        }
        if (this.baseType != null && this.baseType instanceof JClass) {
            return false;
        }
        CTypeInfo t2 = ts.iterator().next();
        return ((NType)t2.getType()).isBoxedType();
    }

    public boolean isOptionalPrimitive() {
        return false;
    }

    @Override
    public CCustomizations getCustomizations() {
        return this.customizations;
    }

    @Override
    public boolean inlineBinaryData() {
        return this.inlineBinaryData;
    }

    public abstract <V> V accept(CPropertyVisitor<V> var1);

    protected static boolean needsExplicitTypeName(TypeUse type, QName typeName) {
        if (typeName == null) {
            return false;
        }
        if (!"http://www.w3.org/2001/XMLSchema".equals(typeName.getNamespaceURI())) {
            return false;
        }
        if (type.isCollection()) {
            return true;
        }
        QName itemType = type.getInfo().getTypeName();
        if (itemType == null) {
            return true;
        }
        return !itemType.equals(typeName);
    }

    public QName collectElementNames(Map<QName, CPropertyInfo> table) {
        return null;
    }

    @Override
    public final <A extends Annotation> A readAnnotation(Class<A> annotationType) {
        throw new UnsupportedOperationException();
    }

    @Override
    public final boolean hasAnnotation(Class<? extends Annotation> annotationType) {
        throw new UnsupportedOperationException();
    }
}

