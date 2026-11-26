/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.internalizer;

import com.sun.tools.internal.xjc.reader.internalizer.DOMForest;
import org.w3c.dom.Element;
import org.xml.sax.helpers.XMLFilterImpl;

public interface InternalizationLogic {
    public XMLFilterImpl createExternalReferenceFinder(DOMForest var1);

    public boolean checkIfValidTargetNode(DOMForest var1, Element var2, Element var3);

    public Element refineTarget(Element var1);
}

