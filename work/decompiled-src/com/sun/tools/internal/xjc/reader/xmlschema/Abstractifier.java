/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema;

import com.sun.tools.internal.xjc.model.CElement;
import com.sun.tools.internal.xjc.reader.xmlschema.ClassBinder;
import com.sun.tools.internal.xjc.reader.xmlschema.ClassBinderFilter;
import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSElementDecl;

class Abstractifier
extends ClassBinderFilter {
    public Abstractifier(ClassBinder core) {
        super(core);
    }

    @Override
    public CElement complexType(XSComplexType xs) {
        CElement ci = super.complexType(xs);
        if (ci != null && xs.isAbstract()) {
            ci.setAbstract();
        }
        return ci;
    }

    @Override
    public CElement elementDecl(XSElementDecl xs) {
        CElement ci = super.elementDecl(xs);
        if (ci != null && xs.isAbstract()) {
            ci.setAbstract();
        }
        return ci;
    }
}

