/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.impl.parser;

import com.sun.xml.internal.xsom.parser.XMLParser;
import java.io.IOException;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import org.xml.sax.InputSource;
import org.xml.sax.Parser;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.XMLFilterImpl;
import org.xml.sax.helpers.XMLReaderAdapter;

public class SAXParserFactoryAdaptor
extends SAXParserFactory {
    private final XMLParser parser;

    public SAXParserFactoryAdaptor(XMLParser _parser) {
        this.parser = _parser;
    }

    @Override
    public SAXParser newSAXParser() throws ParserConfigurationException, SAXException {
        return new SAXParserImpl();
    }

    @Override
    public void setFeature(String name, boolean value) {
        throw new UnsupportedOperationException("XSOM parser does not support JAXP features.");
    }

    @Override
    public boolean getFeature(String name) {
        return false;
    }

    private class SAXParserImpl
    extends SAXParser {
        private final XMLReaderImpl reader;

        private SAXParserImpl() {
            this.reader = new XMLReaderImpl();
        }

        @Override
        public Parser getParser() throws SAXException {
            return new XMLReaderAdapter(this.reader);
        }

        @Override
        public XMLReader getXMLReader() throws SAXException {
            return this.reader;
        }

        @Override
        public boolean isNamespaceAware() {
            return true;
        }

        @Override
        public boolean isValidating() {
            return false;
        }

        @Override
        public void setProperty(String name, Object value) {
        }

        @Override
        public Object getProperty(String name) {
            return null;
        }
    }

    private class XMLReaderImpl
    extends XMLFilterImpl {
        private XMLReaderImpl() {
        }

        @Override
        public void parse(InputSource input) throws IOException, SAXException {
            SAXParserFactoryAdaptor.this.parser.parse(input, this, this, this);
        }

        @Override
        public void parse(String systemId) throws IOException, SAXException {
            SAXParserFactoryAdaptor.this.parser.parse(new InputSource(systemId), this, this, this);
        }
    }
}

