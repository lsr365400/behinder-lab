/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.ct;

import com.sun.tools.internal.xjc.model.CBuiltinLeafInfo;
import com.sun.tools.internal.xjc.model.CPropertyInfo;
import com.sun.tools.internal.xjc.reader.RawTypeSet;
import com.sun.tools.internal.xjc.reader.xmlschema.RawTypeSetBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIProperty;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.CTBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.ComplexTypeBindingMode;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSContentType;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSType;

final class MultiWildcardComplexTypeBuilder
extends CTBuilder {
    MultiWildcardComplexTypeBuilder() {
    }

    @Override
    public boolean isApplicable(XSComplexType ct) {
        XSParticle part;
        if (!this.bgmBuilder.model.options.contentForWildcard) {
            return false;
        }
        XSType bt = ct.getBaseType();
        if (bt == this.schemas.getAnyType() && ct.getContentType() != null && (part = ct.getContentType().asParticle()) != null && part.getTerm().isModelGroup()) {
            XSParticle[] parts = part.getTerm().asModelGroup().getChildren();
            int wildcardCount = 0;
            for (int i = 0; i < parts.length && wildcardCount <= 1; ++i) {
                if (!parts[i].getTerm().isWildcard()) continue;
                ++wildcardCount;
            }
            return wildcardCount > 1;
        }
        return false;
    }

    @Override
    public void build(XSComplexType ct) {
        CPropertyInfo p;
        XSContentType contentType = ct.getContentType();
        this.builder.recordBindingMode(ct, ComplexTypeBindingMode.FALLBACK_CONTENT);
        BIProperty prop = BIProperty.getCustomization(ct);
        if (contentType.asEmpty() != null) {
            p = prop.createValueProperty("Content", false, ct, CBuiltinLeafInfo.STRING, null);
        } else {
            RawTypeSet ts = RawTypeSetBuilder.build(contentType.asParticle(), false);
            p = prop.createReferenceProperty("Content", false, ct, ts, true, false, true, false);
        }
        this.selector.getCurrentBean().addProperty(p);
        this.green.attContainer(ct);
    }
}

