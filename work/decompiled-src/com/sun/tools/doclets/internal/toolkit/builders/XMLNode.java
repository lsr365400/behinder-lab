/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.doclets.internal.toolkit.builders;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class XMLNode {
    final XMLNode parent;
    final String name;
    final Map<String, String> attrs;
    final List<XMLNode> children;

    XMLNode(XMLNode xMLNode, String string) {
        this.parent = xMLNode;
        this.name = string;
        this.attrs = new HashMap<String, String>();
        this.children = new ArrayList<XMLNode>();
        if (xMLNode != null) {
            xMLNode.children.add(this);
        }
    }

    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("<");
        stringBuilder.append(this.name);
        for (Map.Entry<String, String> object : this.attrs.entrySet()) {
            stringBuilder.append(" " + object.getKey() + "=\"" + object.getValue() + "\"");
        }
        if (this.children.size() == 0) {
            stringBuilder.append("/>");
        } else {
            stringBuilder.append(">");
            for (XMLNode xMLNode : this.children) {
                stringBuilder.append(xMLNode.toString());
            }
            stringBuilder.append("</" + this.name + ">");
        }
        return stringBuilder.toString();
    }
}

