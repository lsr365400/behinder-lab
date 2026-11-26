/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.outline;

import com.sun.codemodel.internal.JBlock;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JVar;
import com.sun.tools.internal.xjc.model.CPropertyInfo;
import com.sun.tools.internal.xjc.outline.FieldOutline;

public interface FieldAccessor {
    public void toRawValue(JBlock var1, JVar var2);

    public void fromRawValue(JBlock var1, String var2, JExpression var3);

    public void unsetValues(JBlock var1);

    public JExpression hasSetValue();

    public FieldOutline owner();

    public CPropertyInfo getPropertyInfo();
}

