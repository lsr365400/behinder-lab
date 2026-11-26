/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wsdl.document.soap;

import com.sun.tools.internal.ws.wsdl.document.soap.SOAP12Constants;
import com.sun.tools.internal.ws.wsdl.document.soap.SOAPBinding;
import javax.xml.namespace.QName;
import org.xml.sax.Locator;

public class SOAP12Binding
extends SOAPBinding {
    public SOAP12Binding(Locator locator) {
        super(locator);
    }

    @Override
    public QName getElementName() {
        return SOAP12Constants.QNAME_BINDING;
    }
}

