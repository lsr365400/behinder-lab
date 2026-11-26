/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.ct;

import com.sun.tools.internal.xjc.reader.xmlschema.ct.CTBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.ComplexTypeBindingMode;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSModelGroup;
import com.sun.xml.internal.xsom.XSParticle;
import java.util.Collections;

final class ChoiceContentComplexTypeBuilder
extends CTBuilder {
    ChoiceContentComplexTypeBuilder() {
    }

    @Override
    public boolean isApplicable(XSComplexType ct) {
        if (!this.bgmBuilder.getGlobalBinding().isChoiceContentPropertyEnabled()) {
            return false;
        }
        if (ct.getBaseType() != this.schemas.getAnyType()) {
            return false;
        }
        XSParticle p = ct.getContentType().asParticle();
        if (p == null) {
            return false;
        }
        XSModelGroup mg = this.getTopLevelModelGroup(p);
        if (mg.getCompositor() != XSModelGroup.CHOICE) {
            return false;
        }
        return !p.isRepeated();
    }

    private XSModelGroup getTopLevelModelGroup(XSParticle p) {
        XSModelGroup mg = p.getTerm().asModelGroup();
        if (p.getTerm().isModelGroupDecl()) {
            mg = p.getTerm().asModelGroupDecl().getModelGroup();
        }
        return mg;
    }

    @Override
    public void build(XSComplexType ct) {
        XSParticle p = ct.getContentType().asParticle();
        this.builder.recordBindingMode(ct, ComplexTypeBindingMode.NORMAL);
        this.bgmBuilder.getParticleBinder().build(p, Collections.singleton(p));
        this.green.attContainer(ct);
    }
}

