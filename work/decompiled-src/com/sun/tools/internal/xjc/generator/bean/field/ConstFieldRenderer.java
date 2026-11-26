/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.bean.field;

import com.sun.tools.internal.xjc.generator.bean.ClassOutlineImpl;
import com.sun.tools.internal.xjc.generator.bean.field.ConstField;
import com.sun.tools.internal.xjc.generator.bean.field.FieldRenderer;
import com.sun.tools.internal.xjc.model.CPropertyInfo;
import com.sun.tools.internal.xjc.outline.FieldOutline;

final class ConstFieldRenderer
implements FieldRenderer {
    private final FieldRenderer fallback;

    protected ConstFieldRenderer(FieldRenderer fallback) {
        this.fallback = fallback;
    }

    @Override
    public FieldOutline generate(ClassOutlineImpl outline, CPropertyInfo prop) {
        if (prop.defaultValue.compute(outline.parent()) == null) {
            return this.fallback.generate(outline, prop);
        }
        return new ConstField(outline, prop);
    }
}

