/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.ast.builder.BuildException;
import com.sun.xml.internal.rngom.ast.builder.SchemaBuilder;
import com.sun.xml.internal.rngom.ast.util.CheckingSchemaBuilder;
import com.sun.xml.internal.rngom.digested.DAnnotation;
import com.sun.xml.internal.rngom.digested.DAttributePattern;
import com.sun.xml.internal.rngom.digested.DChoicePattern;
import com.sun.xml.internal.rngom.digested.DDataPattern;
import com.sun.xml.internal.rngom.digested.DDefine;
import com.sun.xml.internal.rngom.digested.DElementPattern;
import com.sun.xml.internal.rngom.digested.DEmptyPattern;
import com.sun.xml.internal.rngom.digested.DGrammarPattern;
import com.sun.xml.internal.rngom.digested.DGroupPattern;
import com.sun.xml.internal.rngom.digested.DInterleavePattern;
import com.sun.xml.internal.rngom.digested.DListPattern;
import com.sun.xml.internal.rngom.digested.DMixedPattern;
import com.sun.xml.internal.rngom.digested.DNotAllowedPattern;
import com.sun.xml.internal.rngom.digested.DOMPrinter;
import com.sun.xml.internal.rngom.digested.DOneOrMorePattern;
import com.sun.xml.internal.rngom.digested.DOptionalPattern;
import com.sun.xml.internal.rngom.digested.DPattern;
import com.sun.xml.internal.rngom.digested.DPatternVisitor;
import com.sun.xml.internal.rngom.digested.DRefPattern;
import com.sun.xml.internal.rngom.digested.DSchemaBuilderImpl;
import com.sun.xml.internal.rngom.digested.DTextPattern;
import com.sun.xml.internal.rngom.digested.DValuePattern;
import com.sun.xml.internal.rngom.digested.DZeroOrMorePattern;
import com.sun.xml.internal.rngom.nc.NameClass;
import com.sun.xml.internal.rngom.nc.NameClassVisitor;
import com.sun.xml.internal.rngom.nc.SimpleNameClass;
import com.sun.xml.internal.rngom.parse.Parseable;
import com.sun.xml.internal.rngom.parse.compact.CompactParseable;
import com.sun.xml.internal.rngom.parse.xml.SAXParseable;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.List;
import javax.xml.namespace.QName;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

public class DXMLPrinter {
    protected XMLStreamWriter out;
    protected String indentStep = "\t";
    protected String newLine = System.getProperty("line.separator");
    protected int indent;
    protected boolean afterEnd = false;
    protected DXMLPrinterVisitor visitor;
    protected NameClassXMLPrinterVisitor ncVisitor;
    protected DOMPrinter domPrinter;

    public DXMLPrinter(XMLStreamWriter out) {
        this.out = out;
        this.visitor = new DXMLPrinterVisitor();
        this.ncVisitor = new NameClassXMLPrinterVisitor();
        this.domPrinter = new DOMPrinter(out);
    }

    public void printDocument(DGrammarPattern grammar) throws XMLStreamException {
        try {
            this.visitor.startDocument();
            this.visitor.on(grammar);
            this.visitor.endDocument();
        } catch (XMLWriterException e) {
            if (e.getCause() instanceof XMLStreamException) {
                throw (XMLStreamException)e.getCause();
            }
            throw new XMLStreamException(e);
        }
    }

    public void print(DPattern pattern) throws XMLStreamException {
        try {
            pattern.accept(this.visitor);
        } catch (XMLWriterException e) {
            if (e.getCause() instanceof XMLStreamException) {
                throw (XMLStreamException)e.getCause();
            }
            throw new XMLStreamException(e);
        }
    }

    public void print(NameClass nc) throws XMLStreamException {
        try {
            nc.accept(this.ncVisitor);
        } catch (XMLWriterException e) {
            if (e.getCause() instanceof XMLStreamException) {
                throw (XMLStreamException)e.getCause();
            }
            throw new XMLStreamException(e);
        }
    }

    public void print(Node node) throws XMLStreamException {
        this.domPrinter.print(node);
    }

    public static void main(String[] args2) throws Exception {
        DefaultHandler eh = new DefaultHandler(){

            @Override
            public void error(SAXParseException e) throws SAXException {
                throw e;
            }
        };
        String path = new File(args2[0]).toURL().toString();
        Parseable p = args2[0].endsWith(".rng") ? new SAXParseable(new InputSource(path), eh) : new CompactParseable(new InputSource(path), eh);
        CheckingSchemaBuilder sb = new CheckingSchemaBuilder((SchemaBuilder)new DSchemaBuilderImpl(), eh);
        try {
            DGrammarPattern grammar = (DGrammarPattern)p.parse(sb);
            FileOutputStream out = new FileOutputStream(args2[1]);
            XMLOutputFactory factory2 = XMLOutputFactory.newInstance();
            factory2.setProperty("javax.xml.stream.isRepairingNamespaces", Boolean.TRUE);
            XMLStreamWriter output = factory2.createXMLStreamWriter(out);
            DXMLPrinter printer = new DXMLPrinter(output);
            printer.printDocument(grammar);
            output.close();
            ((OutputStream)out).close();
        } catch (BuildException e) {
            SAXException se;
            if (e.getCause() instanceof SAXParseException) {
                SAXParseException se2 = (SAXParseException)e.getCause();
                System.out.println("(" + se2.getLineNumber() + "," + se2.getColumnNumber() + "): " + se2.getMessage());
                return;
            }
            if (e.getCause() instanceof SAXException && (se = (SAXException)e.getCause()).getException() != null) {
                se.getException().printStackTrace();
            }
            throw e;
        }
    }

    protected class DXMLPrinterVisitor
    extends XMLWriter
    implements DPatternVisitor<Void> {
        protected DXMLPrinterVisitor() {
        }

        protected void on(DPattern p) {
            p.accept(this);
        }

        protected void unwrapGroup(DPattern p) {
            if (p instanceof DGroupPattern && p.getAnnotation() == DAnnotation.EMPTY) {
                for (DPattern d : (DGroupPattern)p) {
                    this.on(d);
                }
            } else {
                this.on(p);
            }
        }

        protected void unwrapChoice(DPattern p) {
            if (p instanceof DChoicePattern && p.getAnnotation() == DAnnotation.EMPTY) {
                for (DPattern d : (DChoicePattern)p) {
                    this.on(d);
                }
            } else {
                this.on(p);
            }
        }

        protected void on(NameClass nc) {
            if (nc instanceof SimpleNameClass) {
                QName qname2 = ((SimpleNameClass)nc).name;
                String name = qname2.getLocalPart();
                if (!qname2.getPrefix().equals("")) {
                    name = qname2.getPrefix() + ":";
                }
                this.attr("name", name);
            } else {
                nc.accept(DXMLPrinter.this.ncVisitor);
            }
        }

        protected void on(DAnnotation ann) {
            if (ann == DAnnotation.EMPTY) {
                return;
            }
            for (DAnnotation.Attribute attr : ann.getAttributes().values()) {
                this.attr(attr.getPrefix(), attr.getNs(), attr.getLocalName(), attr.getValue());
            }
            for (Element elem : ann.getChildren()) {
                try {
                    this.newLine();
                    this.indent();
                    DXMLPrinter.this.print(elem);
                } catch (XMLStreamException e) {
                    throw new XMLWriterException((Throwable)e);
                }
            }
        }

        @Override
        public Void onAttribute(DAttributePattern p) {
            this.start("attribute");
            this.on(p.getName());
            this.on(p.getAnnotation());
            DPattern child = p.getChild();
            if (!(child instanceof DTextPattern)) {
                this.on(p.getChild());
            }
            this.end();
            return null;
        }

        @Override
        public Void onChoice(DChoicePattern p) {
            this.start("choice");
            this.on(p.getAnnotation());
            for (DPattern d : p) {
                this.on(d);
            }
            this.end();
            return null;
        }

        @Override
        public Void onData(DDataPattern p) {
            List<DDataPattern.Param> params = p.getParams();
            DPattern except = p.getExcept();
            this.start("data");
            this.attr("datatypeLibrary", p.getDatatypeLibrary());
            this.attr("type", p.getType());
            this.on(p.getAnnotation());
            for (DDataPattern.Param param : params) {
                this.start("param");
                this.attr("ns", param.getNs());
                this.attr("name", param.getName());
                this.body(param.getValue());
                this.end();
            }
            if (except != null) {
                this.start("except");
                this.unwrapChoice(except);
                this.end();
            }
            this.end();
            return null;
        }

        @Override
        public Void onElement(DElementPattern p) {
            this.start("element");
            this.on(p.getName());
            this.on(p.getAnnotation());
            this.unwrapGroup(p.getChild());
            this.end();
            return null;
        }

        @Override
        public Void onEmpty(DEmptyPattern p) {
            this.start("empty");
            this.on(p.getAnnotation());
            this.end();
            return null;
        }

        @Override
        public Void onGrammar(DGrammarPattern p) {
            this.start("grammar");
            this.ns(null, "http://relaxng.org/ns/structure/1.0");
            this.on(p.getAnnotation());
            this.start("start");
            this.on(p.getStart());
            this.end();
            for (DDefine d : p) {
                this.start("define");
                this.attr("name", d.getName());
                this.on(d.getAnnotation());
                this.unwrapGroup(d.getPattern());
                this.end();
            }
            this.end();
            return null;
        }

        @Override
        public Void onGroup(DGroupPattern p) {
            this.start("group");
            this.on(p.getAnnotation());
            for (DPattern d : p) {
                this.on(d);
            }
            this.end();
            return null;
        }

        @Override
        public Void onInterleave(DInterleavePattern p) {
            this.start("interleave");
            this.on(p.getAnnotation());
            for (DPattern d : p) {
                this.on(d);
            }
            this.end();
            return null;
        }

        @Override
        public Void onList(DListPattern p) {
            this.start("list");
            this.on(p.getAnnotation());
            this.unwrapGroup(p.getChild());
            this.end();
            return null;
        }

        @Override
        public Void onMixed(DMixedPattern p) {
            this.start("mixed");
            this.on(p.getAnnotation());
            this.unwrapGroup(p.getChild());
            this.end();
            return null;
        }

        @Override
        public Void onNotAllowed(DNotAllowedPattern p) {
            this.start("notAllowed");
            this.on(p.getAnnotation());
            this.end();
            return null;
        }

        @Override
        public Void onOneOrMore(DOneOrMorePattern p) {
            this.start("oneOrMore");
            this.on(p.getAnnotation());
            this.unwrapGroup(p.getChild());
            this.end();
            return null;
        }

        @Override
        public Void onOptional(DOptionalPattern p) {
            this.start("optional");
            this.on(p.getAnnotation());
            this.unwrapGroup(p.getChild());
            this.end();
            return null;
        }

        @Override
        public Void onRef(DRefPattern p) {
            this.start("ref");
            this.attr("name", p.getName());
            this.on(p.getAnnotation());
            this.end();
            return null;
        }

        @Override
        public Void onText(DTextPattern p) {
            this.start("text");
            this.on(p.getAnnotation());
            this.end();
            return null;
        }

        @Override
        public Void onValue(DValuePattern p) {
            this.start("value");
            if (!p.getNs().equals("")) {
                this.attr("ns", p.getNs());
            }
            this.attr("datatypeLibrary", p.getDatatypeLibrary());
            this.attr("type", p.getType());
            this.on(p.getAnnotation());
            this.body(p.getValue());
            this.end();
            return null;
        }

        @Override
        public Void onZeroOrMore(DZeroOrMorePattern p) {
            this.start("zeroOrMore");
            this.on(p.getAnnotation());
            this.unwrapGroup(p.getChild());
            this.end();
            return null;
        }
    }

    protected class NameClassXMLPrinterVisitor
    extends XMLWriter
    implements NameClassVisitor<Void> {
        protected NameClassXMLPrinterVisitor() {
        }

        @Override
        public Void visitChoice(NameClass nc1, NameClass nc2) {
            this.start("choice");
            nc1.accept(this);
            nc2.accept(this);
            this.end();
            return null;
        }

        @Override
        public Void visitNsName(String ns) {
            this.start("nsName");
            this.attr("ns", ns);
            this.end();
            return null;
        }

        @Override
        public Void visitNsNameExcept(String ns, NameClass nc) {
            this.start("nsName");
            this.attr("ns", ns);
            this.start("except");
            nc.accept(this);
            this.end();
            this.end();
            return null;
        }

        @Override
        public Void visitAnyName() {
            this.start("anyName");
            this.end();
            return null;
        }

        @Override
        public Void visitAnyNameExcept(NameClass nc) {
            this.start("anyName");
            this.start("except");
            nc.accept(this);
            this.end();
            this.end();
            return null;
        }

        @Override
        public Void visitName(QName name) {
            this.start("name");
            if (!name.getPrefix().equals("")) {
                this.body(name.getPrefix() + ":");
            }
            this.body(name.getLocalPart());
            this.end();
            return null;
        }

        @Override
        public Void visitNull() {
            throw new UnsupportedOperationException("visitNull");
        }
    }

    protected class XMLWriter {
        protected XMLWriter() {
        }

        protected void newLine() {
            try {
                DXMLPrinter.this.out.writeCharacters(DXMLPrinter.this.newLine);
            } catch (XMLStreamException e) {
                throw new XMLWriterException((Throwable)e);
            }
        }

        protected void indent() {
            try {
                for (int i = 0; i < DXMLPrinter.this.indent; ++i) {
                    DXMLPrinter.this.out.writeCharacters(DXMLPrinter.this.indentStep);
                }
            } catch (XMLStreamException e) {
                throw new XMLWriterException((Throwable)e);
            }
        }

        public void startDocument() {
            try {
                DXMLPrinter.this.out.writeStartDocument();
            } catch (XMLStreamException e) {
                throw new XMLWriterException((Throwable)e);
            }
        }

        public void endDocument() {
            try {
                DXMLPrinter.this.out.writeEndDocument();
            } catch (XMLStreamException e) {
                throw new XMLWriterException((Throwable)e);
            }
        }

        public final void start(String element) {
            try {
                this.newLine();
                this.indent();
                DXMLPrinter.this.out.writeStartElement(element);
                ++DXMLPrinter.this.indent;
                DXMLPrinter.this.afterEnd = false;
            } catch (XMLStreamException e) {
                throw new XMLWriterException((Throwable)e);
            }
        }

        public void end() {
            try {
                --DXMLPrinter.this.indent;
                if (DXMLPrinter.this.afterEnd) {
                    this.newLine();
                    this.indent();
                }
                DXMLPrinter.this.out.writeEndElement();
                DXMLPrinter.this.afterEnd = true;
            } catch (XMLStreamException e) {
                throw new XMLWriterException((Throwable)e);
            }
        }

        public void attr(String prefix, String ns, String name, String value) {
            try {
                DXMLPrinter.this.out.writeAttribute(prefix, ns, name, value);
            } catch (XMLStreamException e) {
                throw new XMLWriterException((Throwable)e);
            }
        }

        public void attr(String name, String value) {
            try {
                DXMLPrinter.this.out.writeAttribute(name, value);
            } catch (XMLStreamException e) {
                throw new XMLWriterException((Throwable)e);
            }
        }

        public void ns(String prefix, String uri) {
            try {
                DXMLPrinter.this.out.writeNamespace(prefix, uri);
            } catch (XMLStreamException e) {
                throw new XMLWriterException((Throwable)e);
            }
        }

        public void body(String text) {
            try {
                DXMLPrinter.this.out.writeCharacters(text);
                DXMLPrinter.this.afterEnd = false;
            } catch (XMLStreamException e) {
                throw new XMLWriterException((Throwable)e);
            }
        }
    }

    protected class XMLWriterException
    extends RuntimeException {
        protected XMLWriterException(Throwable cause) {
            super(cause);
        }
    }
}

