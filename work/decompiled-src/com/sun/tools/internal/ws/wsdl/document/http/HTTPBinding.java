/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wsdl.document.http;

import com.sun.tools.internal.ws.wsdl.document.http.HTTPConstants;
import com.sun.tools.internal.ws.wsdl.framework.ExtensionImpl;
import javax.xml.namespace.QName;
import org.xml.sax.Locator;

public class HTTPBinding
extends ExtensionImpl {
    private String _verb;

    public HTTPBinding(Locator locator) {
        super(locator);
    }

    @Override
    public QName getElementName() {
        return HTTPConstants.QNAME_BINDING;
    }

    public String getVerb() {
        return this._verb;
    }

    public void setVerb(String s) {
        this._verb = s;
    }

    @Override
    public void validateThis() {
        if (this._verb == null) {
            this.failValidation("validation.missingRequiredAttribute", "verb");
        }
    }
}

