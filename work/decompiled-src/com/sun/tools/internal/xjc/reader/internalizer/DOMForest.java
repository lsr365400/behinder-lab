/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.internalizer;

import com.sun.istack.internal.NotNull;
import com.sun.istack.internal.XMLStreamReaderToContentHandler;
import com.sun.tools.internal.xjc.ErrorReceiver;
import com.sun.tools.internal.xjc.Options;
import com.sun.tools.internal.xjc.reader.internalizer.ContentHandlerNamespacePrefixAdapter;
import com.sun.tools.internal.xjc.reader.internalizer.DOMBuilder;
import com.sun.tools.internal.xjc.reader.internalizer.DOMForestParser;
import com.sun.tools.internal.xjc.reader.internalizer.InternalizationLogic;
import com.sun.tools.internal.xjc.reader.internalizer.Internalizer;
import com.sun.tools.internal.xjc.reader.internalizer.LocatorTable;
import com.sun.tools.internal.xjc.reader.internalizer.Messages;
import com.sun.tools.internal.xjc.reader.internalizer.SCDBasedBindingSet;
import com.sun.tools.internal.xjc.reader.internalizer.VersionChecker;
import com.sun.tools.internal.xjc.reader.internalizer.WhitespaceStripper;
import com.sun.tools.internal.xjc.util.ErrorReceiverFilter;
import com.sun.xml.internal.bind.marshaller.DataWriter;
import com.sun.xml.internal.bind.v2.util.XmlFactory;
import com.sun.xml.internal.xsom.parser.JAXPParser;
import com.sun.xml.internal.xsom.parser.XMLParser;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.sax.SAXResult;
import javax.xml.transform.sax.SAXSource;
import javax.xml.validation.SchemaFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.ContentHandler;
import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.XMLFilterImpl;

public final class DOMForest {
    private final Map<String, Document> core = new HashMap<String, Document>();
    private final Set<String> rootDocuments = new HashSet<String>();
    public final LocatorTable locatorTable = new LocatorTable();
    public final Set<Element> outerMostBindings = new HashSet<Element>();
    private EntityResolver entityResolver = null;
    private ErrorReceiver errorReceiver = null;
    protected final InternalizationLogic logic;
    private final SAXParserFactory parserFactory;
    private final DocumentBuilder documentBuilder;
    private final Options options;

    public DOMForest(SAXParserFactory parserFactory, DocumentBuilder documentBuilder, InternalizationLogic logic) {
        this.parserFactory = parserFactory;
        this.documentBuilder = documentBuilder;
        this.logic = logic;
        this.options = null;
    }

    public DOMForest(InternalizationLogic logic, Options opt) {
        if (opt == null) {
            throw new AssertionError((Object)"Options object null");
        }
        this.options = opt;
        try {
            DocumentBuilderFactory dbf = XmlFactory.createDocumentBuilderFactory(opt.disableXmlSecurity);
            this.documentBuilder = dbf.newDocumentBuilder();
            this.parserFactory = XmlFactory.createParserFactory(opt.disableXmlSecurity);
        } catch (ParserConfigurationException e) {
            throw new AssertionError((Object)e);
        }
        this.logic = logic;
    }

    public Document get(String systemId) {
        Document doc = this.core.get(systemId);
        if (doc == null && systemId.startsWith("file:/") && !systemId.startsWith("file://")) {
            doc = this.core.get("file://" + systemId.substring(5));
        }
        if (doc == null && systemId.startsWith("file:")) {
            String systemPath = this.getPath(systemId);
            for (String key : this.core.keySet()) {
                if (!key.startsWith("file:") || !this.getPath(key).equalsIgnoreCase(systemPath)) continue;
                doc = this.core.get(key);
                break;
            }
        }
        return doc;
    }

    private String getPath(String key) {
        key = key.substring(5);
        while (key.length() > 0 && key.charAt(0) == '/') {
            key = key.substring(1);
        }
        return key;
    }

    public Set<String> getRootDocuments() {
        return Collections.unmodifiableSet(this.rootDocuments);
    }

    public Document getOneDocument() {
        for (Document dom : this.core.values()) {
            if (dom.getDocumentElement().getNamespaceURI().equals("http://java.sun.com/xml/ns/jaxb")) continue;
            return dom;
        }
        throw new AssertionError();
    }

    public boolean checkSchemaCorrectness(ErrorReceiver errorHandler) {
        try {
            boolean disableXmlSecurity = false;
            if (this.options != null) {
                disableXmlSecurity = this.options.disableXmlSecurity;
            }
            SchemaFactory sf = XmlFactory.createSchemaFactory("http://www.w3.org/2001/XMLSchema", disableXmlSecurity);
            ErrorReceiverFilter filter = new ErrorReceiverFilter(errorHandler);
            sf.setErrorHandler(filter);
            Set<String> roots = this.getRootDocuments();
            Source[] sources = new Source[roots.size()];
            int i = 0;
            for (String root : roots) {
                sources[i++] = new DOMSource(this.get(root), root);
            }
            sf.newSchema(sources);
            return !filter.hadError();
        } catch (SAXException e) {
            return false;
        }
    }

    public String getSystemId(Document dom) {
        for (Map.Entry<String, Document> e : this.core.entrySet()) {
            if (e.getValue() != dom) continue;
            return e.getKey();
        }
        return null;
    }

    public Document parse(InputSource source2, boolean root) throws SAXException {
        if (source2.getSystemId() == null) {
            throw new IllegalArgumentException();
        }
        return this.parse(source2.getSystemId(), source2, root);
    }

    public Document parse(String systemId, boolean root) throws SAXException, IOException {
        if (this.core.containsKey(systemId = Options.normalizeSystemId(systemId))) {
            return this.core.get(systemId);
        }
        InputSource is = null;
        if (this.entityResolver != null) {
            is = this.entityResolver.resolveEntity(null, systemId);
        }
        if (is == null) {
            is = new InputSource(systemId);
        }
        return this.parse(systemId, is, root);
    }

    private ContentHandler getParserHandler(Document dom) {
        ContentHandler handler = new DOMBuilder(dom, this.locatorTable, this.outerMostBindings);
        handler = new WhitespaceStripper(handler, this.errorReceiver, this.entityResolver);
        handler = new VersionChecker(handler, this.errorReceiver, this.entityResolver);
        XMLFilterImpl f = this.logic.createExternalReferenceFinder(this);
        f.setContentHandler(handler);
        if (this.errorReceiver != null) {
            f.setErrorHandler(this.errorReceiver);
        }
        if (this.entityResolver != null) {
            f.setEntityResolver(this.entityResolver);
        }
        return f;
    }

    public Handler getParserHandler(String systemId, boolean root) {
        final Document dom = this.documentBuilder.newDocument();
        this.core.put(systemId, dom);
        if (root) {
            this.rootDocuments.add(systemId);
        }
        ContentHandler handler = this.getParserHandler(dom);
        HandlerImpl x = new HandlerImpl(){

            @Override
            public Document getDocument() {
                return dom;
            }
        };
        x.setContentHandler(handler);
        return x;
    }

    public Document parse(String systemId, InputSource inputSource, boolean root) throws SAXException {
        Document dom = this.documentBuilder.newDocument();
        systemId = Options.normalizeSystemId(systemId);
        this.core.put(systemId, dom);
        if (root) {
            this.rootDocuments.add(systemId);
        }
        try {
            XMLReader reader = this.parserFactory.newSAXParser().getXMLReader();
            reader.setContentHandler(this.getParserHandler(dom));
            if (this.errorReceiver != null) {
                reader.setErrorHandler(this.errorReceiver);
            }
            if (this.entityResolver != null) {
                reader.setEntityResolver(this.entityResolver);
            }
            reader.parse(inputSource);
        } catch (ParserConfigurationException e) {
            this.errorReceiver.error(e.getMessage(), e);
            this.core.remove(systemId);
            this.rootDocuments.remove(systemId);
            return null;
        } catch (IOException e) {
            this.errorReceiver.error(Messages.format("DOMFOREST_INPUTSOURCE_IOEXCEPTION", systemId, e.toString()), e);
            this.core.remove(systemId);
            this.rootDocuments.remove(systemId);
            return null;
        }
        return dom;
    }

    public Document parse(String systemId, XMLStreamReader parser, boolean root) throws XMLStreamException {
        Document dom = this.documentBuilder.newDocument();
        systemId = Options.normalizeSystemId(systemId);
        if (root) {
            this.rootDocuments.add(systemId);
        }
        if (systemId == null) {
            throw new IllegalArgumentException("system id cannot be null");
        }
        this.core.put(systemId, dom);
        new XMLStreamReaderToContentHandler(parser, this.getParserHandler(dom), false, false).bridge();
        return dom;
    }

    public SCDBasedBindingSet transform(boolean enableSCD) {
        return Internalizer.transform(this, enableSCD, this.options.disableXmlSecurity);
    }

    public void weakSchemaCorrectnessCheck(SchemaFactory sf) {
        ArrayList<SAXSource> sources = new ArrayList<SAXSource>();
        for (String systemId : this.getRootDocuments()) {
            Document dom = this.get(systemId);
            if (dom.getDocumentElement().getNamespaceURI().equals("http://java.sun.com/xml/ns/jaxb")) continue;
            SAXSource ss = this.createSAXSource(systemId);
            try {
                ss.getXMLReader().setFeature("http://xml.org/sax/features/namespace-prefixes", true);
            } catch (SAXException e) {
                throw new AssertionError((Object)e);
            }
            sources.add(ss);
        }
        try {
            XmlFactory.allowExternalAccess(sf, "file,http", this.options.disableXmlSecurity).newSchema(sources.toArray(new SAXSource[0]));
        } catch (SAXException sAXException) {
        } catch (RuntimeException re) {
            try {
                sf.getErrorHandler().warning(new SAXParseException(Messages.format("ERR_GENERAL_SCHEMA_CORRECTNESS_ERROR", re.getMessage()), null, null, -1, -1, re));
            } catch (SAXException sAXException) {
                // empty catch block
            }
        }
    }

    @NotNull
    public SAXSource createSAXSource(String systemId) {
        ContentHandlerNamespacePrefixAdapter reader = new ContentHandlerNamespacePrefixAdapter(new XMLFilterImpl(){

            @Override
            public void parse(InputSource input) throws SAXException, IOException {
                DOMForest.this.createParser().parse(input, this, this, this);
            }

            @Override
            public void parse(String systemId) throws SAXException, IOException {
                this.parse(new InputSource(systemId));
            }
        });
        return new SAXSource(reader, new InputSource(systemId));
    }

    public XMLParser createParser() {
        return new DOMForestParser(this, new JAXPParser(XmlFactory.createParserFactory(this.options.disableXmlSecurity)));
    }

    public EntityResolver getEntityResolver() {
        return this.entityResolver;
    }

    public void setEntityResolver(EntityResolver entityResolver) {
        this.entityResolver = entityResolver;
    }

    public ErrorReceiver getErrorHandler() {
        return this.errorReceiver;
    }

    public void setErrorHandler(ErrorReceiver errorHandler) {
        this.errorReceiver = errorHandler;
    }

    public Document[] listDocuments() {
        return this.core.values().toArray(new Document[this.core.size()]);
    }

    public String[] listSystemIDs() {
        return this.core.keySet().toArray(new String[this.core.keySet().size()]);
    }

    public void dump(OutputStream out) throws IOException {
        try {
            boolean disableXmlSecurity = false;
            if (this.options != null) {
                disableXmlSecurity = this.options.disableXmlSecurity;
            }
            TransformerFactory tf = XmlFactory.createTransformerFactory(disableXmlSecurity);
            Transformer it = tf.newTransformer();
            for (Map.Entry<String, Document> e : this.core.entrySet()) {
                out.write(("---<< " + e.getKey() + '\n').getBytes());
                DataWriter dw = new DataWriter(new OutputStreamWriter(out), null);
                dw.setIndentStep("  ");
                it.transform(new DOMSource(e.getValue()), new SAXResult(dw));
                out.write("\n\n\n".getBytes());
            }
        } catch (TransformerException e) {
            e.printStackTrace();
        }
    }

    public static interface Handler
    extends ContentHandler {
        public Document getDocument();
    }

    private static abstract class HandlerImpl
    extends XMLFilterImpl
    implements Handler {
        private HandlerImpl() {
        }
    }
}

