/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JGenerable;

public interface JAssignmentTarget
extends JGenerable,
JExpression {
    public JExpression assign(JExpression var1);

    public JExpression assignPlus(JExpression var1);
}

