/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.ct;

import com.sun.tools.internal.xjc.model.CClass;
import com.sun.tools.internal.xjc.model.CReferencePropertyInfo;
import com.sun.tools.internal.xjc.reader.RawTypeSet;
import com.sun.tools.internal.xjc.reader.xmlschema.RawTypeSetBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.bindinfo.BIProperty;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.AbstractExtendedComplexTypeBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.ComplexTypeBindingMode;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.Messages;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSType;

final class MixedExtendedComplexTypeBuilder
extends AbstractExtendedComplexTypeBuilder {
    MixedExtendedComplexTypeBuilder() {
    }

    @Override
    public boolean isApplicable(XSComplexType ct) {
        if (!this.bgmBuilder.isGenerateMixedExtensions()) {
            return false;
        }
        XSType bt = ct.getBaseType();
        return bt.isComplexType() && bt.asComplexType().isMixed() && ct.isMixed() && ct.getDerivationMethod() == 1 && ct.getContentType().asParticle() != null && ct.getExplicitContent().asEmpty() == null;
    }

    @Override
    public void build(XSComplexType ct) {
        XSComplexType baseType = ct.getBaseType().asComplexType();
        CClass baseClass = this.selector.bindToType(baseType, ct, true);
        assert (baseClass != null);
        if (!this.checkIfExtensionSafe(baseType, ct)) {
            this.errorReceiver.error(ct.getLocator(), Messages.ERR_NO_FURTHER_EXTENSION.format(baseType.getName(), ct.getName()));
            return;
        }
        this.selector.getCurrentBean().setBaseClass(baseClass);
        this.builder.recordBindingMode(ct, ComplexTypeBindingMode.FALLBACK_EXTENSION);
        BIProperty prop = BIProperty.getCustomization(ct);
        RawTypeSet ts = RawTypeSetBuilder.build(ct.getContentType().asParticle(), false);
        CReferencePropertyInfo p = prop.createDummyExtendedMixedReferenceProperty("contentOverrideFor" + ct.getName(), ct, ts);
        this.selector.getCurrentBean().addProperty(p);
        this.green.attContainer(ct);
    }
}

