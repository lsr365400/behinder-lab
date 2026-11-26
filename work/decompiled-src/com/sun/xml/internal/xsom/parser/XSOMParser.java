/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.xsom.parser;

import com.sun.xml.internal.xsom.XSSchemaSet;
import com.sun.xml.internal.xsom.impl.parser.NGCCRuntimeEx;
import com.sun.xml.internal.xsom.impl.parser.ParserContext;
import com.sun.xml.internal.xsom.impl.parser.state.Schema;
import com.sun.xml.internal.xsom.parser.AnnotationParser;
import com.sun.xml.internal.xsom.parser.AnnotationParserFactory;
import com.sun.xml.internal.xsom.parser.JAXPParser;
import com.sun.xml.internal.xsom.parser.SchemaDocument;
import com.sun.xml.internal.xsom.parser.XMLParser;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;
import javax.xml.parsers.SAXParserFactory;
import org.xml.sax.ContentHandler;
import org.xml.sax.EntityResolver;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

public final class XSOMParser {
    private EntityResolver entityResolver;
    private ErrorHandler userErrorHandler;
    private AnnotationParserFactory apFactory;
    private final ParserContext context;

    public XSOMParser() {
        this(new JAXPParser());
    }

    public XSOMParser(SAXParserFactory factory2) {
        this(new JAXPParser(factory2));
    }

    public XSOMParser(XMLParser parser) {
        this.context = new ParserContext(this, parser);
    }

    public void parse(InputStream is) throws SAXException {
        this.parse(new InputSource(is));
    }

    public void parse(Reader reader) throws SAXException {
        this.parse(new InputSource(reader));
    }

    public void parse(File schema) throws SAXException, IOException {
        this.parse(schema.toURL());
    }

    public void parse(URL url) throws SAXException {
        this.parse(url.toExternalForm());
    }

    public void parse(String systemId) throws SAXException {
        this.parse(new InputSource(systemId));
    }

    public void parse(InputSource source2) throws SAXException {
        this.context.parse(source2);
    }

    public ContentHandler getParserHandler() {
        NGCCRuntimeEx runtime = this.context.newNGCCRuntime();
        Schema s = new Schema(runtime, false, null);
        runtime.setRootHandler(s);
        return runtime;
    }

    public XSSchemaSet getResult() throws SAXException {
        return this.context.getResult();
    }

    public Set<SchemaDocument> getDocuments() {
        return new HashSet<SchemaDocument>(this.context.parsedDocuments.keySet());
    }

    public EntityResolver getEntityResolver() {
        return this.entityResolver;
    }

    public void setEntityResolver(EntityResolver resolver) {
        this.entityResolver = resolver;
    }

    public ErrorHandler getErrorHandler() {
        return this.userErrorHandler;
    }

    public void setErrorHandler(ErrorHandler errorHandler) {
        this.userErrorHandler = errorHandler;
    }

    public void setAnnotationParser(final Class annParser) {
        this.setAnnotationParser(new AnnotationParserFactory(){

            @Override
            public AnnotationParser create() {
                try {
                    return (AnnotationParser)annParser.newInstance();
                } catch (InstantiationException e) {
                    throw new InstantiationError(e.getMessage());
                } catch (IllegalAccessException e) {
                    throw new IllegalAccessError(e.getMessage());
                }
            }
        });
    }

    public void setAnnotationParser(AnnotationParserFactory factory2) {
        this.apFactory = factory2;
    }

    public AnnotationParserFactory getAnnotationParserFactory() {
        return this.apFactory;
    }
}

