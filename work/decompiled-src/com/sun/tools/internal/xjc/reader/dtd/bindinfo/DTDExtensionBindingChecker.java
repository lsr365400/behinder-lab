/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.dtd.bindinfo;

import com.sun.tools.internal.xjc.Options;
import com.sun.tools.internal.xjc.reader.AbstractExtensionBindingChecker;
import org.xml.sax.Attributes;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;

final class DTDExtensionBindingChecker
extends AbstractExtensionBindingChecker {
    public DTDExtensionBindingChecker(String schemaLanguage, Options options, ErrorHandler handler) {
        super(schemaLanguage, options, handler);
    }

    private boolean needsToBePruned(String uri) {
        if (uri.equals(this.schemaLanguage)) {
            return false;
        }
        if (uri.equals("http://java.sun.com/xml/ns/jaxb")) {
            return false;
        }
        if (uri.equals("http://java.sun.com/xml/ns/jaxb/xjc")) {
            return false;
        }
        return this.enabledExtensions.contains(uri);
    }

    @Override
    public void startElement(String uri, String localName, String qName, Attributes atts) throws SAXException {
        if (!this.isCutting() && !uri.equals("")) {
            this.checkAndEnable(uri);
            this.verifyTagName(uri, localName, qName);
            if (this.needsToBePruned(uri)) {
                this.startCutting();
            }
        }
        super.startElement(uri, localName, qName, atts);
    }
}

