/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JArrayCompRef;
import com.sun.codemodel.internal.JFieldRef;
import com.sun.codemodel.internal.JGenerable;
import com.sun.codemodel.internal.JInvocation;
import com.sun.codemodel.internal.JMethod;
import com.sun.codemodel.internal.JType;
import com.sun.codemodel.internal.JVar;

public interface JExpression
extends JGenerable {
    public JExpression minus();

    public JExpression not();

    public JExpression complement();

    public JExpression incr();

    public JExpression decr();

    public JExpression plus(JExpression var1);

    public JExpression minus(JExpression var1);

    public JExpression mul(JExpression var1);

    public JExpression div(JExpression var1);

    public JExpression mod(JExpression var1);

    public JExpression shl(JExpression var1);

    public JExpression shr(JExpression var1);

    public JExpression shrz(JExpression var1);

    public JExpression band(JExpression var1);

    public JExpression bor(JExpression var1);

    public JExpression cand(JExpression var1);

    public JExpression cor(JExpression var1);

    public JExpression xor(JExpression var1);

    public JExpression lt(JExpression var1);

    public JExpression lte(JExpression var1);

    public JExpression gt(JExpression var1);

    public JExpression gte(JExpression var1);

    public JExpression eq(JExpression var1);

    public JExpression ne(JExpression var1);

    public JExpression _instanceof(JType var1);

    public JInvocation invoke(JMethod var1);

    public JInvocation invoke(String var1);

    public JFieldRef ref(JVar var1);

    public JFieldRef ref(String var1);

    public JArrayCompRef component(JExpression var1);
}

