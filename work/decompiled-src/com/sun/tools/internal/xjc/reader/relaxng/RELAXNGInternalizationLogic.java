/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.relaxng;

import com.sun.tools.internal.xjc.reader.internalizer.AbstractReferenceFinderImpl;
import com.sun.tools.internal.xjc.reader.internalizer.DOMForest;
import com.sun.tools.internal.xjc.reader.internalizer.InternalizationLogic;
import org.w3c.dom.Element;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.XMLFilterImpl;

public class RELAXNGInternalizationLogic
implements InternalizationLogic {
    @Override
    public XMLFilterImpl createExternalReferenceFinder(DOMForest parent) {
        return new ReferenceFinder(parent);
    }

    @Override
    public boolean checkIfValidTargetNode(DOMForest parent, Element bindings, Element target) {
        return "http://relaxng.org/ns/structure/1.0".equals(target.getNamespaceURI());
    }

    @Override
    public Element refineTarget(Element target) {
        return target;
    }

    private static final class ReferenceFinder
    extends AbstractReferenceFinderImpl {
        ReferenceFinder(DOMForest parent) {
            super(parent);
        }

        @Override
        protected String findExternalResource(String nsURI, String localName, Attributes atts) {
            if ("http://relaxng.org/ns/structure/1.0".equals(nsURI) && ("include".equals(localName) || "externalRef".equals(localName))) {
                return atts.getValue("href");
            }
            return null;
        }
    }
}

