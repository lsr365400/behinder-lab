/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.generator.bean.field;

import com.sun.codemodel.internal.JClass;
import com.sun.tools.internal.xjc.generator.bean.ClassOutlineImpl;
import com.sun.tools.internal.xjc.generator.bean.field.ContentListField;
import com.sun.tools.internal.xjc.generator.bean.field.DummyListField;
import com.sun.tools.internal.xjc.generator.bean.field.FieldRenderer;
import com.sun.tools.internal.xjc.generator.bean.field.UntypedListField;
import com.sun.tools.internal.xjc.model.CPropertyInfo;
import com.sun.tools.internal.xjc.outline.FieldOutline;

public final class UntypedListFieldRenderer
implements FieldRenderer {
    private JClass coreList;
    private boolean dummy;
    private boolean content;

    protected UntypedListFieldRenderer(JClass coreList) {
        this(coreList, false, false);
    }

    protected UntypedListFieldRenderer(JClass coreList, boolean dummy, boolean content) {
        this.coreList = coreList;
        this.dummy = dummy;
        this.content = content;
    }

    @Override
    public FieldOutline generate(ClassOutlineImpl context, CPropertyInfo prop) {
        if (this.dummy) {
            return new DummyListField(context, prop, this.coreList);
        }
        if (this.content) {
            return new ContentListField(context, prop, this.coreList);
        }
        return new UntypedListField(context, prop, this.coreList);
    }
}

