/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.bindinfo;

import com.sun.xml.internal.bind.marshaller.SAX2DOMEx;
import com.sun.xml.internal.bind.v2.util.XmlFactory;
import javax.xml.bind.ValidationEventHandler;
import javax.xml.bind.annotation.DomHandler;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Source;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.sax.SAXResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;
import org.xml.sax.helpers.XMLFilterImpl;

final class DomHandlerEx
implements DomHandler<DomAndLocation, ResultImpl> {
    DomHandlerEx() {
    }

    @Override
    public ResultImpl createUnmarshaller(ValidationEventHandler errorHandler) {
        return new ResultImpl();
    }

    @Override
    public DomAndLocation getElement(ResultImpl r) {
        return new DomAndLocation(((Document)r.s2d.getDOM()).getDocumentElement(), r.location);
    }

    @Override
    public Source marshal(DomAndLocation domAndLocation, ValidationEventHandler errorHandler) {
        return new DOMSource(domAndLocation.element);
    }

    public static final class DomAndLocation {
        public final Element element;
        public final Locator loc;

        public DomAndLocation(Element element, Locator loc) {
            this.element = element;
            this.loc = loc;
        }
    }

    public static final class ResultImpl
    extends SAXResult {
        final SAX2DOMEx s2d;
        Locator location = null;

        ResultImpl() {
            try {
                DocumentBuilderFactory factory2 = XmlFactory.createDocumentBuilderFactory(false);
                this.s2d = new SAX2DOMEx(factory2);
            } catch (ParserConfigurationException e) {
                throw new AssertionError((Object)e);
            }
            XMLFilterImpl f = new XMLFilterImpl(){

                @Override
                public void setDocumentLocator(Locator locator) {
                    super.setDocumentLocator(locator);
                    location = new LocatorImpl(locator);
                }
            };
            f.setContentHandler(this.s2d);
            this.setHandler(f);
        }
    }
}

