/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader;

import com.sun.tools.internal.xjc.Options;
import com.sun.tools.internal.xjc.reader.AbstractExtensionBindingChecker;
import com.sun.tools.internal.xjc.reader.Messages;
import java.util.StringTokenizer;
import org.xml.sax.Attributes;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;

public final class ExtensionBindingChecker
extends AbstractExtensionBindingChecker {
    private int count = 0;

    public ExtensionBindingChecker(String schemaLanguage, Options options, ErrorHandler handler) {
        super(schemaLanguage, options, handler);
    }

    private boolean needsToBePruned(String uri) {
        if (uri.equals(this.schemaLanguage)) {
            return false;
        }
        if (uri.equals("http://java.sun.com/xml/ns/jaxb")) {
            return false;
        }
        if (this.enabledExtensions.contains(uri)) {
            return false;
        }
        return this.isRecognizableExtension(uri);
    }

    @Override
    public void startDocument() throws SAXException {
        super.startDocument();
        this.count = 0;
    }

    @Override
    public void startElement(String namespaceURI, String localName, String qName, Attributes atts) throws SAXException {
        if (!this.isCutting()) {
            String v = atts.getValue("http://java.sun.com/xml/ns/jaxb", "extensionBindingPrefixes");
            if (v != null) {
                if (this.count != 0) {
                    this.error(Messages.ERR_UNEXPECTED_EXTENSION_BINDING_PREFIXES.format(new Object[0]));
                }
                if (!this.allowExtensions) {
                    this.error(Messages.ERR_VENDOR_EXTENSION_DISALLOWED_IN_STRICT_MODE.format(new Object[0]));
                }
                StringTokenizer tokens = new StringTokenizer(v);
                while (tokens.hasMoreTokens()) {
                    String prefix = tokens.nextToken();
                    String uri = this.nsSupport.getURI(prefix);
                    if (uri == null) {
                        this.error(Messages.ERR_UNDECLARED_PREFIX.format(prefix));
                        continue;
                    }
                    this.checkAndEnable(uri);
                }
            }
            if (this.needsToBePruned(namespaceURI)) {
                if (this.isRecognizableExtension(namespaceURI)) {
                    this.warning(Messages.ERR_SUPPORTED_EXTENSION_IGNORED.format(namespaceURI));
                }
                this.startCutting();
            } else {
                this.verifyTagName(namespaceURI, localName, qName);
            }
        }
        ++this.count;
        super.startElement(namespaceURI, localName, qName, atts);
    }
}

