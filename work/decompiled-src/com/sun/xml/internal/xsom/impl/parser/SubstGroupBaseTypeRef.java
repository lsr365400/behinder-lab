/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser;

import com.sun.xml.internal.xsom.XSType;
import com.sun.xml.internal.xsom.impl.Ref;

public class SubstGroupBaseTypeRef
implements Ref.Type {
    private final Ref.Element e;

    public SubstGroupBaseTypeRef(Ref.Element _e) {
        this.e = _e;
    }

    @Override
    public XSType getType() {
        return this.e.get().getType();
    }
}

