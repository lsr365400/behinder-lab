/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.internalizer;

import com.sun.istack.internal.SAXParseException2;
import com.sun.tools.internal.xjc.reader.internalizer.DOMForest;
import com.sun.tools.internal.xjc.reader.internalizer.Messages;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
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
            String lsi = this.locator.getSystemId();
            URI relRefURI = new URI(relativeRef);
            String ref = relRefURI.isAbsolute() ? relativeRef : (lsi.startsWith("jar:") ? ((bangIdx = lsi.indexOf(33)) > 0 ? lsi.substring(0, bangIdx + 1) + new URI(lsi.substring(bangIdx + 1)).resolve(new URI(relativeRef)).toString() : relativeRef) : new URI(lsi).resolve(new URI(relativeRef)).toString());
            if (this.parent != null) {
                this.parent.parse(ref, false);
            }
        } catch (URISyntaxException e) {
            String msg = e.getMessage();
            if (new File(relativeRef).exists()) {
                msg = Messages.format("ERR_FILENAME_IS_NOT_URI", new Object[0]) + ' ' + msg;
            }
            SAXParseException2 spe = new SAXParseException2(Messages.format("AbstractReferenceFinderImpl.UnableToParse", relativeRef, msg), this.locator, e);
            this.fatalError(spe);
            throw spe;
        } catch (IOException e) {
            SAXParseException2 spe = new SAXParseException2(Messages.format("AbstractReferenceFinderImpl.UnableToParse", relativeRef, e.getMessage()), this.locator, e);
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

