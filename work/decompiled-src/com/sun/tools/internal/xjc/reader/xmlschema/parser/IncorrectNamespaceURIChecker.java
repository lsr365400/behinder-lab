/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.parser;

import com.sun.tools.internal.xjc.reader.xmlschema.parser.Messages;
import org.xml.sax.Attributes;
import org.xml.sax.ErrorHandler;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.XMLFilterImpl;

public class IncorrectNamespaceURIChecker
extends XMLFilterImpl {
    private ErrorHandler errorHandler;
    private Locator locator = null;
    private boolean isJAXBPrefixUsed = false;
    private boolean isCustomizationUsed = false;

    public IncorrectNamespaceURIChecker(ErrorHandler handler) {
        this.errorHandler = handler;
    }

    @Override
    public void endDocument() throws SAXException {
        if (this.isJAXBPrefixUsed && !this.isCustomizationUsed) {
            SAXParseException e = new SAXParseException(Messages.format("IncorrectNamespaceURIChecker.WarnIncorrectURI", "http://java.sun.com/xml/ns/jaxb"), this.locator);
            this.errorHandler.warning(e);
        }
        super.endDocument();
    }

    @Override
    public void startPrefixMapping(String prefix, String uri) throws SAXException {
        if ("http://www.w3.org/XML/1998/namespace".equals(uri)) {
            return;
        }
        if (prefix.equals("jaxb")) {
            this.isJAXBPrefixUsed = true;
        }
        if (uri.equals("http://java.sun.com/xml/ns/jaxb")) {
            this.isCustomizationUsed = true;
        }
        super.startPrefixMapping(prefix, uri);
    }

    @Override
    public void endPrefixMapping(String prefix) throws SAXException {
        if ("xml".equals(prefix)) {
            return;
        }
        super.endPrefixMapping(prefix);
    }

    @Override
    public void startElement(String namespaceURI, String localName, String qName, Attributes atts) throws SAXException {
        super.startElement(namespaceURI, localName, qName, atts);
        if (namespaceURI.equals("http://java.sun.com/xml/ns/jaxb")) {
            this.isCustomizationUsed = true;
        }
    }

    @Override
    public void setDocumentLocator(Locator locator) {
        super.setDocumentLocator(locator);
        this.locator = locator;
    }
}

