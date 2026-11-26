/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wsdl.parser;

import com.sun.istack.internal.SAXParseException2;
import com.sun.tools.internal.ws.resources.WsdlMessages;
import com.sun.tools.internal.ws.wsdl.parser.DOMForest;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.XMLFilterImpl;

public abstract class AbstractReferenceFinderImpl
extends XMLFilterImpl {
    protected final DOMForest parent;
    private Locator locator;

    protected AbstractReferenceFinderImpl(DOMForest _parent) {
        this.parent = _parent;
    }

    protected abstract String findExternalResource(String var1, String var2, Attributes var3);

    @Override
    public void startElement(String namespaceURI, String localName, String qName, Attributes atts) throws SAXException {
        super.startElement(namespaceURI, localName, qName, atts);
        String relativeRef = this.findExternalResource(namespaceURI, localName, atts);
        if (relativeRef == null) {
            return;
        }
        try {
            int bangIdx;
            assert (this.locator != null);
            String lsi = this.locator.getSystemId();
            String ref = lsi.startsWith("jar:") ? ((bangIdx = lsi.indexOf(33)) > 0 ? new URL(new URL(lsi), relativeRef).toString() : relativeRef) : new URI(lsi).resolve(new URI(relativeRef)).toString();
            this.parent.parse(ref, false);
        } catch (URISyntaxException e) {
            SAXParseException2 spe = new SAXParseException2(WsdlMessages.ABSTRACT_REFERENCE_FINDER_IMPL_UNABLE_TO_PARSE(relativeRef, e.getMessage()), this.locator, e);
            this.fatalError(spe);
            throw spe;
        } catch (IOException e) {
            SAXParseException2 spe = new SAXParseException2(WsdlMessages.ABSTRACT_REFERENCE_FINDER_IMPL_UNABLE_TO_PARSE(relativeRef, e.getMessage()), this.locator, e);
            this.fatalError(spe);
            throw spe;
        }
    }

    @Override
    public void setDocumentLocator(Locator locator) {
        super.setDocumentLocator(locator);
        this.locator = locator;
    }
}

