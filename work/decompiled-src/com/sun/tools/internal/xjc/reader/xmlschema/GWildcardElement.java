/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema;

import com.sun.tools.internal.xjc.reader.xmlschema.GElement;
import com.sun.xml.internal.xsom.XSWildcard;

final class GWildcardElement
extends GElement {
    private boolean strict = true;

    GWildcardElement() {
    }

    public String toString() {
        return "#any";
    }

    @Override
    String getPropertyNameSeed() {
        return "any";
    }

    public void merge(XSWildcard wc) {
        switch (wc.getMode()) {
            case 1: 
            case 3: {
                this.strict = false;
            }
        }
    }

    public boolean isStrict() {
        return this.strict;
    }
}

