/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.codemodel.internal;

import com.sun.codemodel.internal.JDefinedClass;
import com.sun.codemodel.internal.JDocComment;
import com.sun.codemodel.internal.JDocCommentable;
import com.sun.codemodel.internal.JExpression;
import com.sun.codemodel.internal.JFormatter;
import com.sun.codemodel.internal.JMods;
import com.sun.codemodel.internal.JType;
import com.sun.codemodel.internal.JVar;

public class JFieldVar
extends JVar
implements JDocCommentable {
    private JDocComment jdoc = null;
    private final JDefinedClass owner;

    JFieldVar(JDefinedClass owner, JMods mods, JType type, String name, JExpression init) {
        super(mods, type, name, init);
        this.owner = owner;
    }

    @Override
    public void name(String name) {
        if (this.owner.fields.containsKey(name)) {
            throw new IllegalArgumentException("name " + name + " is already in use");
        }
        String oldName = this.name();
        super.name(name);
        this.owner.fields.remove(oldName);
        this.owner.fields.put(name, this);
    }

    @Override
    public JDocComment javadoc() {
        if (this.jdoc == null) {
            this.jdoc = new JDocComment(this.owner.owner());
        }
        return this.jdoc;
    }

    @Override
    public void declare(JFormatter f) {
        if (this.jdoc != null) {
            f.g(this.jdoc);
        }
        super.declare(f);
    }
}

