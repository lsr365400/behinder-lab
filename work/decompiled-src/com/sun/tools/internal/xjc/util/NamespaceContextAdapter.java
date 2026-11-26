/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.util;

import com.sun.xml.internal.xsom.XmlString;
import java.util.Collections;
import java.util.Iterator;
import javax.xml.namespace.NamespaceContext;

public final class NamespaceContextAdapter
implements NamespaceContext {
    private XmlString xstr;

    public NamespaceContextAdapter(XmlString xstr) {
        this.xstr = xstr;
    }

    @Override
    public String getNamespaceURI(String prefix) {
        return this.xstr.resolvePrefix(prefix);
    }

    @Override
    public String getPrefix(String namespaceURI) {
        return null;
    }

    @Override
    public Iterator getPrefixes(String namespaceURI) {
        return Collections.EMPTY_LIST.iterator();
    }
}

