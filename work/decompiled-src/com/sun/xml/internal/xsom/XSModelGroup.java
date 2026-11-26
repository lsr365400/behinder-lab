/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom;

import com.sun.xml.internal.xsom.XSComponent;
import com.sun.xml.internal.xsom.XSParticle;
import com.sun.xml.internal.xsom.XSTerm;

public interface XSModelGroup
extends XSComponent,
XSTerm,
Iterable<XSParticle> {
    public static final Compositor ALL = Compositor.ALL;
    public static final Compositor SEQUENCE = Compositor.SEQUENCE;
    public static final Compositor CHOICE = Compositor.CHOICE;

    public Compositor getCompositor();

    public XSParticle getChild(int var1);

    public int getSize();

    public XSParticle[] getChildren();

    public static enum Compositor {
        ALL("all"),
        CHOICE("choice"),
        SEQUENCE("sequence");

        private final String value;

        private Compositor(String _value) {
            this.value = _value;
        }

        public String toString() {
            return this.value;
        }
    }
}

