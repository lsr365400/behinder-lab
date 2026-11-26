/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl;

import com.sun.xml.internal.xsom.XSComplexType;
import com.sun.xml.internal.xsom.XSType;
import com.sun.xml.internal.xsom.impl.SchemaImpl;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

class Util {
    Util() {
    }

    private static XSType[] listDirectSubstitutables(XSType _this) {
        ArrayList<XSType> r = new ArrayList<XSType>();
        Iterator<XSType> itr = ((SchemaImpl)_this.getOwnerSchema()).parent.iterateTypes();
        while (itr.hasNext()) {
            XSType t2 = itr.next();
            if (t2.getBaseType() != _this) continue;
            r.add(t2);
        }
        return r.toArray(new XSType[r.size()]);
    }

    public static XSType[] listSubstitutables(XSType _this) {
        HashSet substitables = new HashSet();
        Util.buildSubstitutables(_this, substitables);
        return substitables.toArray(new XSType[substitables.size()]);
    }

    public static void buildSubstitutables(XSType _this, Set substitutables) {
        if (_this.isLocal()) {
            return;
        }
        Util.buildSubstitutables(_this, _this, substitutables);
    }

    private static void buildSubstitutables(XSType head, XSType _this, Set substitutables) {
        if (!Util.isSubstitutable(head, _this)) {
            return;
        }
        if (substitutables.add(_this)) {
            XSType[] child = Util.listDirectSubstitutables(_this);
            for (int i = 0; i < child.length; ++i) {
                Util.buildSubstitutables(head, child[i], substitutables);
            }
        }
    }

    private static boolean isSubstitutable(XSType _base, XSType derived) {
        if (_base.isComplexType()) {
            XSComplexType base = _base.asComplexType();
            while (base != derived) {
                if (base.isSubstitutionProhibited(derived.getDerivationMethod())) {
                    return false;
                }
                derived = derived.getBaseType();
            }
            return true;
        }
        return true;
    }
}

