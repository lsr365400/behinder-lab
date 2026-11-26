/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.dtd.bindinfo;

import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public final class DOMUtil {
    static final String getAttribute(Element e, String attName) {
        if (e.getAttributeNode(attName) == null) {
            return null;
        }
        return e.getAttribute(attName);
    }

    public static String getAttribute(Element e, String nsUri, String local) {
        if (e.getAttributeNodeNS(nsUri, local) == null) {
            return null;
        }
        return e.getAttributeNS(nsUri, local);
    }

    public static Element getElement(Element e, String nsUri, String localName) {
        NodeList l = e.getChildNodes();
        for (int i = 0; i < l.getLength(); ++i) {
            Element r;
            Node n = l.item(i);
            if (n.getNodeType() != 1 || !DOMUtil.equals((r = (Element)n).getLocalName(), localName) || !DOMUtil.equals(DOMUtil.fixNull(r.getNamespaceURI()), nsUri)) continue;
            return r;
        }
        return null;
    }

    private static boolean equals(String a, String b) {
        if (a == b) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return a.equals(b);
    }

    private static String fixNull(String s) {
        if (s == null) {
            return "";
        }
        return s;
    }

    public static Element getElement(Element e, String localName) {
        return DOMUtil.getElement(e, "", localName);
    }

    public static List<Element> getChildElements(Element e) {
        ArrayList<Element> r = new ArrayList<Element>();
        NodeList l = e.getChildNodes();
        for (int i = 0; i < l.getLength(); ++i) {
            Node n = l.item(i);
            if (n.getNodeType() != 1) continue;
            r.add((Element)n);
        }
        return r;
    }

    public static List<Element> getChildElements(Element e, String localName) {
        ArrayList<Element> r = new ArrayList<Element>();
        NodeList l = e.getChildNodes();
        for (int i = 0; i < l.getLength(); ++i) {
            Element c;
            Node n = l.item(i);
            if (n.getNodeType() != 1 || !(c = (Element)n).getLocalName().equals(localName)) continue;
            r.add(c);
        }
        return r;
    }
}

