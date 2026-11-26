/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.internalizer;

import java.util.Iterator;
import javax.xml.namespace.NamespaceContext;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

final class NamespaceContextImpl
implements NamespaceContext {
    private final Element e;

    public NamespaceContextImpl(Element e) {
        this.e = e;
    }

    @Override
    public String getNamespaceURI(String prefix) {
        String namespace = null;
        String prefixColon = prefix + ':';
        if (prefix.equals("xml")) {
            namespace = "http://www.w3.org/XML/1998/namespace";
        } else {
            short type;
            block0: for (Node parent = this.e; null != parent && null == namespace && ((type = parent.getNodeType()) == 1 || type == 5); parent = parent.getParentNode()) {
                if (type != 1) continue;
                if (parent.getNodeName().startsWith(prefixColon)) {
                    return parent.getNamespaceURI();
                }
                NamedNodeMap nnm = parent.getAttributes();
                for (int i = 0; i < nnm.getLength(); ++i) {
                    String p;
                    Node attr = nnm.item(i);
                    String aname = attr.getNodeName();
                    boolean isPrefix = aname.startsWith("xmlns:");
                    if (!isPrefix && !aname.equals("xmlns")) continue;
                    int index = aname.indexOf(58);
                    String string = p = isPrefix ? aname.substring(index + 1) : "";
                    if (!p.equals(prefix)) continue;
                    namespace = attr.getNodeValue();
                    continue block0;
                }
            }
        }
        if (prefix.equals("")) {
            return "";
        }
        return namespace;
    }

    @Override
    public String getPrefix(String namespaceURI) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Iterator getPrefixes(String namespaceURI) {
        throw new UnsupportedOperationException();
    }
}

