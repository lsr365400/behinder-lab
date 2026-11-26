/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JAnnotationValue;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JFormatter;

final class JAnnotationStringValue
extends JAnnotationValue {
    private final JExpression value;

    JAnnotationStringValue(JExpression value) {
        this.value = value;
    }

    @Override
    public void generate(JFormatter f) {
        f.g(this.value);
    }
}

