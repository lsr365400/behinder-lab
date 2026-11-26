/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wsdl.document.mime;

import com.sun.tools.internal.ws.wsdl.document.mime.MIMEConstants;
import com.sun.tools.internal.ws.wsdl.framework.ExtensionImpl;
import javax.xml.namespace.QName;
import org.xml.sax.Locator;

public class MIMEXml
extends ExtensionImpl {
    private String _part;

    public MIMEXml(Locator locator) {
        super(locator);
    }

    @Override
    public QName getElementName() {
        return MIMEConstants.QNAME_MIME_XML;
    }

    public String getPart() {
        return this._part;
    }

    public void setPart(String s) {
        this._part = s;
    }

    @Override
    public void validateThis() {
    }
}

