/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JBlock;
import com.sun.codemodel.internal.JClass;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JGenerable;
import com.sun.codemodel.internal.JMods;
import com.sun.codemodel.internal.JVar;

public class JCatchBlock
implements JGenerable {
    JClass exception;
    private JVar var = null;
    private JBlock body = new JBlock();

    JCatchBlock(JClass exception) {
        this.exception = exception;
    }

    public JVar param(String name) {
        if (this.var != null) {
            throw new IllegalStateException();
        }
        this.var = new JVar(JMods.forVar(0), this.exception, name, null);
        return this.var;
    }

    public JBlock body() {
        return this.body;
    }

    @Override
    public void generate(JFormatter f) {
        if (this.var == null) {
            this.var = new JVar(JMods.forVar(0), this.exception, "_x", null);
        }
        f.p("catch (").b(this.var).p(')').g(this.body);
    }
}

