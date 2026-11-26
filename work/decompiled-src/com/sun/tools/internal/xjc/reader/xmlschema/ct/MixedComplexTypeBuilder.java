/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.ct;

import com.sun.tools.internal.xjc.model.CBuiltinLeafInfo;
import com.sun.tools.internal.xjc.model.CClass;
import com.sun.tools.internal.xjc.model.CPropertyInfo;
import com.sun.tools.internal.xjc.reader.RawTypeSet;
import com.sun.tools.internal.xjc.reader.xmlschema.RawTypeSetBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIProperty;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.CTBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.ComplexTypeBindingMode;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSType;
import java.util.List;

final class MixedComplexTypeBuilder
extends CTBuilder {
    MixedComplexTypeBuilder() {
    }

    @Override
    public boolean isApplicable(XSComplexType ct) {
        XSType bt = ct.getBaseType();
        if (bt == this.schemas.getAnyType() && ct.isMixed()) {
            return true;
        }
        if (bt.isComplexType() && !bt.asComplexType().isMixed() && ct.isMixed() && ct.getDerivationMethod() == 1) {
            return this.bgmBuilder.isGenerateMixedExtensions() || ct.getContentType().asParticle() != null;
        }
        return false;
    }

    @Override
    public void build(XSComplexType ct) {
        CPropertyInfo p;
        XSContentType contentType = ct.getContentType();
        boolean generateMixedExtensions = this.bgmBuilder.isGenerateMixedExtensions();
        if (generateMixedExtensions && (ct.getBaseType() != this.schemas.getAnyType() || !ct.isMixed())) {
            XSComplexType baseType = ct.getBaseType().asComplexType();
            CClass baseClass = this.selector.bindToType(baseType, ct, true);
            this.selector.getCurrentBean().setBaseClass(baseClass);
        }
        this.builder.recordBindingMode(ct, ComplexTypeBindingMode.FALLBACK_CONTENT);
        BIProperty prop = BIProperty.getCustomization(ct);
        if (generateMixedExtensions) {
            boolean isSubtyped;
            List<XSComplexType> cType = ct.getSubtypes();
            boolean bl = isSubtyped = cType != null && cType.size() > 0;
            if (contentType.asEmpty() != null) {
                p = isSubtyped ? prop.createContentExtendedMixedReferenceProperty("Content", ct, null) : prop.createValueProperty("Content", false, ct, CBuiltinLeafInfo.STRING, null);
            } else if (contentType.asParticle() == null) {
                p = prop.createContentExtendedMixedReferenceProperty("Content", ct, null);
            } else {
                RawTypeSet ts = RawTypeSetBuilder.build(contentType.asParticle(), false);
                p = prop.createContentExtendedMixedReferenceProperty("Content", ct, ts);
            }
        } else if (contentType.asEmpty() != null) {
            p = prop.createValueProperty("Content", false, ct, CBuiltinLeafInfo.STRING, null);
        } else {
            RawTypeSet ts = RawTypeSetBuilder.build(contentType.asParticle(), false);
            p = prop.createReferenceProperty("Content", false, ct, ts, true, false, true, false);
        }
        this.selector.getCurrentBean().addProperty(p);
        this.green.attContainer(ct);
    }
}

