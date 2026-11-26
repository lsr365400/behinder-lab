/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.api.wsdl;

import com.sun.tools.internal.ws.api.wsdl.TWSDLExtension;
import javax.xml.namespace.QName;

public interface TWSDLExtensible {
    public String getNameValue();

    public String getNamespaceURI();

    public QName getWSDLElementName();

    public void addExtension(TWSDLExtension var1);

    public Iterable<? extends TWSDLExtension> extensions();

    public TWSDLExtensible getParent();
}

