/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema;

import com.sun.xml.internal.rngom.nc.AnyNameExceptNameClass;
import com.sun.xml.internal.rngom.nc.ChoiceNameClass;
import com.sun.xml.internal.rngom.nc.NameClass;
import com.sun.xml.internal.rngom.nc.NsNameClass;
import com.sun.xml.internal.xsom.XSWildcard;
import com.sun.xml.internal.xsom.visitor.XSWildcardFunction;
import java.util.Iterator;

public final class WildcardNameClassBuilder
implements XSWildcardFunction<NameClass> {
    private static final XSWildcardFunction<NameClass> theInstance = new WildcardNameClassBuilder();

    private WildcardNameClassBuilder() {
    }

    public static NameClass build(XSWildcard wc) {
        return wc.apply(theInstance);
    }

    @Override
    public NameClass any(XSWildcard.Any wc) {
        return NameClass.ANY;
    }

    @Override
    public NameClass other(XSWildcard.Other wc) {
        return new AnyNameExceptNameClass(new ChoiceNameClass(new NsNameClass(""), new NsNameClass(wc.getOtherNamespace())));
    }

    @Override
    public NameClass union(XSWildcard.Union wc) {
        NameClass nc = null;
        Iterator<String> itr = wc.iterateNamespaces();
        while (itr.hasNext()) {
            String ns = itr.next();
            if (nc == null) {
                nc = new NsNameClass(ns);
                continue;
            }
            nc = new ChoiceNameClass(nc, new NsNameClass(ns));
        }
        assert (nc != null);
        return nc;
    }
}

