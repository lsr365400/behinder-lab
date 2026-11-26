/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.ast.om.ParsedElementAnnotation;
import org.w3c.dom.Element;

final class ElementWrapper
implements ParsedElementAnnotation {
    final Element element;

    public ElementWrapper(Element e) {
        this.element = e;
    }
}

