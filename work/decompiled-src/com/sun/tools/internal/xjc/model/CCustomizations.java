/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.model;

import com.sun.tools.internal.xjc.model.CCustomizable;
import com.sun.tools.internal.xjc.model.CPluginCustomization;
import com.sun.tools.internal.xjc.model.Model;
import java.util.ArrayList;
import java.util.Collection;

public final class CCustomizations
extends ArrayList<CPluginCustomization> {
    CCustomizations next;
    private CCustomizable owner;
    public static final CCustomizations EMPTY = new CCustomizations();

    public CCustomizations() {
    }

    public CCustomizations(Collection<? extends CPluginCustomization> cPluginCustomizations) {
        super(cPluginCustomizations);
    }

    void setParent(Model model, CCustomizable owner) {
        if (this.owner != null) {
            return;
        }
        this.next = model.customizations;
        model.customizations = this;
        assert (owner != null);
        this.owner = owner;
    }

    public CCustomizable getOwner() {
        assert (this.owner != null);
        return this.owner;
    }

    public CPluginCustomization find(String nsUri) {
        for (CPluginCustomization p : this) {
            if (!this.fixNull(p.element.getNamespaceURI()).equals(nsUri)) continue;
            return p;
        }
        return null;
    }

    public CPluginCustomization find(String nsUri, String localName) {
        for (CPluginCustomization p : this) {
            if (!this.fixNull(p.element.getNamespaceURI()).equals(nsUri) || !this.fixNull(p.element.getLocalName()).equals(localName)) continue;
            return p;
        }
        return null;
    }

    private String fixNull(String s) {
        if (s == null) {
            return "";
        }
        return s;
    }

    public static CCustomizations merge(CCustomizations lhs, CCustomizations rhs) {
        if (lhs == null || lhs.isEmpty()) {
            return rhs;
        }
        if (rhs == null || rhs.isEmpty()) {
            return lhs;
        }
        CCustomizations r = new CCustomizations(lhs);
        r.addAll(rhs);
        return r;
    }

    @Override
    public boolean equals(Object o) {
        return this == o;
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }
}

