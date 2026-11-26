/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.ct;

import com.sun.tools.internal.xjc.reader.xmlschema.BindingComponent;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.CTBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.ComplexTypeBindingMode;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.ExtendedComplexTypeBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.FreshComplexTypeBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.MixedComplexTypeBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.MixedExtendedComplexTypeBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.MultiWildcardComplexTypeBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.RestrictedComplexTypeBuilder;
import com.sun.tools.internal.xjc.reader.xmlschema.ct.STDerivedComplexTypeBuilder;
import com.sun.xml.internal.xsom.XSComplexType;
import java.util.HashMap;
import java.util.Map;

public final class ComplexTypeFieldBuilder
extends BindingComponent {
    private final CTBuilder[] complexTypeBuilders = new CTBuilder[]{new MultiWildcardComplexTypeBuilder(), new MixedExtendedComplexTypeBuilder(), new MixedComplexTypeBuilder(), new FreshComplexTypeBuilder(), new ExtendedComplexTypeBuilder(), new RestrictedComplexTypeBuilder(), new STDerivedComplexTypeBuilder()};
    private final Map<XSComplexType, ComplexTypeBindingMode> complexTypeBindingModes = new HashMap<XSComplexType, ComplexTypeBindingMode>();

    public void build(XSComplexType type) {
        for (CTBuilder ctb : this.complexTypeBuilders) {
            if (!ctb.isApplicable(type)) continue;
            ctb.build(type);
            return;
        }
        assert (false);
    }

    public void recordBindingMode(XSComplexType type, ComplexTypeBindingMode flag) {
        ComplexTypeBindingMode o = this.complexTypeBindingModes.put(type, flag);
        assert (o == null);
    }

    protected ComplexTypeBindingMode getBindingMode(XSComplexType type) {
        ComplexTypeBindingMode r = this.complexTypeBindingModes.get(type);
        assert (r != null);
        return r;
    }
}

