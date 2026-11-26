/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema;

import com.sun.tools.internal.xjc.model.CAttributePropertyInfo;
import com.sun.tools.internal.xjc.model.CClass;
import com.sun.tools.internal.xjc.model.CDefaultValue;
import com.sun.tools.internal.xjc.model.TypeUse;
import com.sun.tools.internal.xjc.reader.Ring;
import com.sun.tools.internal.xjc.reader.xmlschema.ColorBinder;
import com.sun.tools.internal.xjc.reader.xmlschema.ErrorReporter;
import com.sun.tools.internal.xjc.reader.xmlschema.SimpleTypeBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIProperty;
import com.sun.xml.internal.xsom.XSAttGroupDecl;
import com.sun.xml.internal.xsom.XSAttributeDecl;
import com.sun.xml.internal.xsom.XSAttributeUse;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSElementDecl;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSModelGroupDecl;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSSimpleType;
import com.sun.xml.internal.xsom.XSWildcard;

public class BindPurple
extends ColorBinder {
    @Override
    public void attGroupDecl(XSAttGroupDecl xsAttGroupDecl) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void attributeDecl(XSAttributeDecl xsAttributeDecl) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void attributeUse(XSAttributeUse use) {
        boolean hasFixedValue = use.getFixedValue() != null;
        BIProperty pc = BIProperty.getCustomization(use);
        boolean toConstant = pc.isConstantProperty() && hasFixedValue;
        TypeUse attType = this.bindAttDecl(use.getDecl());
        CAttributePropertyInfo prop = pc.createAttributeProperty(use, attType);
        if (toConstant) {
            prop.defaultValue = CDefaultValue.create(attType, use.getFixedValue());
            prop.realization = this.builder.fieldRendererFactory.getConst(prop.realization);
        } else if (!(attType.isCollection() || prop.baseType != null && prop.baseType.isPrimitive())) {
            if (use.getDefaultValue() != null) {
                prop.defaultValue = CDefaultValue.create(attType, use.getDefaultValue());
            } else if (use.getFixedValue() != null) {
                prop.defaultValue = CDefaultValue.create(attType, use.getFixedValue());
            }
        } else if (prop.baseType != null && prop.baseType.isPrimitive()) {
            ErrorReporter errorReporter = Ring.get(ErrorReporter.class);
            errorReporter.warning(prop.getLocator(), "WARN_DEFAULT_VALUE_PRIMITIVE_TYPE", prop.baseType.name());
        }
        this.getCurrentBean().addProperty(prop);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private TypeUse bindAttDecl(XSAttributeDecl decl) {
        SimpleTypeBuilder stb = Ring.get(SimpleTypeBuilder.class);
        stb.refererStack.push(decl);
        try {
            TypeUse typeUse = stb.build(decl.getType());
            return typeUse;
        } finally {
            stb.refererStack.pop();
        }
    }

    @Override
    public void complexType(XSComplexType ct) {
        CClass ctBean = this.selector.bindToType(ct, null, false);
        if (this.getCurrentBean() != ctBean) {
            this.getCurrentBean().setBaseClass(ctBean);
        }
    }

    @Override
    public void wildcard(XSWildcard xsWildcard) {
        this.getCurrentBean().hasAttributeWildcard(true);
    }

    @Override
    public void modelGroupDecl(XSModelGroupDecl xsModelGroupDecl) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void modelGroup(XSModelGroup xsModelGroup) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void elementDecl(XSElementDecl xsElementDecl) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void simpleType(XSSimpleType type) {
        this.createSimpleTypeProperty(type, "Value");
    }

    @Override
    public void particle(XSParticle xsParticle) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void empty(XSContentType ct) {
    }
}

