/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.parser;

import com.sun.tools.internal.xjc.reader.internalizer.AbstractReferenceFinderImpl;
import com.sun.tools.internal.xjc.reader.internalizer.DOMForest;
import com.sun.tools.internal.xjc.reader.internalizer.InternalizationLogic;
import com.sun.tools.internal.xjc.util.DOMUtils;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.XMLFilterImpl;

public class XMLSchemaInternalizationLogic
implements InternalizationLogic {
    @Override
    public XMLFilterImpl createExternalReferenceFinder(DOMForest parent) {
        return new ReferenceFinder(parent);
    }

    @Override
    public boolean checkIfValidTargetNode(DOMForest parent, Element bindings, Element target) {
        return "http://www.w3.org/2001/XMLSchema".equals(target.getNamespaceURI());
    }

    @Override
    public Element refineTarget(Element target) {
        Element appinfo;
        Element annotation2 = DOMUtils.getFirstChildElement(target, "http://www.w3.org/2001/XMLSchema", "annotation");
        if (annotation2 == null) {
            annotation2 = this.insertXMLSchemaElement(target, "annotation");
        }
        if ((appinfo = DOMUtils.getFirstChildElement(annotation2, "http://www.w3.org/2001/XMLSchema", "appinfo")) == null) {
            appinfo = this.insertXMLSchemaElement(annotation2, "appinfo");
        }
        return appinfo;
    }

    private Element insertXMLSchemaElement(Element parent, String localName) {
        String qname2 = parent.getTagName();
        int idx = qname2.indexOf(58);
        qname2 = idx == -1 ? localName : qname2.substring(0, idx + 1) + localName;
        Element child = parent.getOwnerDocument().createElementNS("http://www.w3.org/2001/XMLSchema", qname2);
        NodeList children = parent.getChildNodes();
        if (children.getLength() == 0) {
            parent.appendChild(child);
        } else {
            parent.insertBefore(child, children.item(0));
        }
        return child;
    }

    private static final class ReferenceFinder
    extends AbstractReferenceFinderImpl {
        ReferenceFinder(DOMForest parent) {
            super(parent);
        }

        @Override
        protected String findExternalResource(String nsURI, String localName, Attributes atts) {
            if ("http://www.w3.org/2001/XMLSchema".equals(nsURI) && ("import".equals(localName) || "include".equals(localName))) {
                return atts.getValue("schemaLocation");
            }
            return null;
        }
    }
}

