/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.codemodel.internal.JClass;
import com.sun.tools.internal.xjc.model.AbstractCElement;
import com.sun.tools.internal.xjc.model.CClass;
import com.sun.tools.internal.xjc.model.CClassInfo;
import com.sun.tools.internal.xjc.model.CCustomizations;
import com.sun.tools.internal.xjc.model.CElement;
import com.sun.tools.internal.xjc.model.CNonElement;
import com.sun.tools.internal.xjc.model.Model;
import com.sun.tools.internal.xjc.model.nav.NClass;
import com.sun.tools.internal.xjc.model.nav.NType;
import com.sun.tools.internal.xjc.outline.Aspect;
import com.sun.tools.internal.xjc.outline.Outline;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIClass;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIEnum;
import com.sun.xml.internal.xsom.XSComponent;
import javax.xml.namespace.QName;

public final class CClassRef
extends AbstractCElement
implements NClass,
CClass {
    private final String fullyQualifiedClassName;
    private JClass clazz;

    public CClassRef(Model model, XSComponent source2, BIClass decl, CCustomizations customizations) {
        super(model, source2, decl.getLocation(), customizations);
        this.fullyQualifiedClassName = decl.getExistingClassRef();
        assert (this.fullyQualifiedClassName != null);
    }

    public CClassRef(Model model, XSComponent source2, BIEnum decl, CCustomizations customizations) {
        super(model, source2, decl.getLocation(), customizations);
        this.fullyQualifiedClassName = decl.ref;
        assert (this.fullyQualifiedClassName != null);
    }

    @Override
    public void setAbstract() {
    }

    @Override
    public boolean isAbstract() {
        return false;
    }

    @Override
    public NType getType() {
        return this;
    }

    @Override
    public JClass toType(Outline o, Aspect aspect) {
        if (this.clazz == null) {
            this.clazz = o.getCodeModel().ref(this.fullyQualifiedClassName);
        }
        return this.clazz;
    }

    @Override
    public String fullName() {
        return this.fullyQualifiedClassName;
    }

    @Override
    public QName getTypeName() {
        return null;
    }

    @Override
    @Deprecated
    public CNonElement getInfo() {
        return this;
    }

    public CElement getSubstitutionHead() {
        return null;
    }

    public CClassInfo getScope() {
        return null;
    }

    @Override
    public QName getElementName() {
        return null;
    }

    @Override
    public boolean isBoxedType() {
        return false;
    }

    @Override
    public boolean isSimpleType() {
        return false;
    }
}

