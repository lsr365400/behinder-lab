/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.bean.field;

import com.sun.tools.internal.xjc.generator.bean.ClassOutlineImpl;
import com.sun.tools.internal.xjc.generator.bean.field.SingleField;
import com.sun.tools.internal.xjc.model.CPropertyInfo;

public class SinglePrimitiveAccessField
extends SingleField {
    protected SinglePrimitiveAccessField(ClassOutlineImpl context, CPropertyInfo prop) {
        super(context, prop, true);
    }
}

