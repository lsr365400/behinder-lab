/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.parse.xml;

import com.sun.xml.internal.rngom.ast.builder.Annotations;
import com.sun.xml.internal.rngom.ast.builder.CommentList;
import com.sun.xml.internal.rngom.ast.builder.DataPatternBuilder;
import com.sun.xml.internal.rngom.ast.builder.Div;
import com.sun.xml.internal.rngom.ast.builder.ElementAnnotationBuilder;
import com.sun.xml.internal.rngom.ast.builder.Grammar;
import com.sun.xml.internal.rngom.ast.builder.GrammarSection;
import com.sun.xml.internal.rngom.ast.builder.Include;
import com.sun.xml.internal.rngom.ast.builder.IncludedGrammar;
import com.sun.xml.internal.rngom.ast.builder.NameClassBuilder;
import com.sun.xml.internal.rngom.ast.builder.SchemaBuilder;
import com.sun.xml.internal.rngom.ast.builder.Scope;
import com.sun.xml.internal.rngom.ast.om.Location;
import com.sun.xml.internal.rngom.ast.om.ParsedElementAnnotation;
import com.sun.xml.internal.rngom.ast.om.ParsedNameClass;
import com.sun.xml.internal.rngom.ast.om.ParsedPattern;
import com.sun.xml.internal.rngom.parse.Context;
import com.sun.xml.internal.rngom.parse.IllegalSchemaException;
import com.sun.xml.internal.rngom.parse.Parseable;
import com.sun.xml.internal.rngom.parse.xml.DtdContext;
import com.sun.xml.internal.rngom.parse.xml.SAXParseable;
import com.sun.xml.internal.rngom.util.Localizer;
import com.sun.xml.internal.rngom.util.Uri;
import com.sun.xml.internal.rngom.xml.sax.AbstractLexicalHandler;
import com.sun.xml.internal.rngom.xml.sax.XmlBaseHandler;
import com.sun.xml.internal.rngom.xml.util.Naming;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.List;
import java.util.Stack;
import java.util.Vector;
import org.xml.sax.Attributes;
import org.xml.sax.ContentHandler;
import org.xml.sax.ErrorHandler;
import org.xml.sax.Locator;
import org.xml.sax.SAXException;
import org.xml.sax.SAXNotRecognizedException;
import org.xml.sax.SAXNotSupportedException;
import org.xml.sax.SAXParseException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.DefaultHandler;

class SchemaParser {
    private static final String relaxngURIPrefix = "http://relaxng.org/ns/structure/1.0".substring(0, "http://relaxng.org/ns/structure/1.0".lastIndexOf(47) + 1);
    static final String relaxng10URI = "http://relaxng.org/ns/structure/1.0";
    private static final Localizer localizer = new Localizer(new Localizer(Parseable.class), SchemaParser.class);
    private String relaxngURI;
    private final XMLReader xr;
    private final ErrorHandler eh;
    private final SchemaBuilder schemaBuilder;
    private final NameClassBuilder nameClassBuilder;
    private ParsedPattern startPattern;
    private Locator locator;
    private final XmlBaseHandler xmlBaseHandler = new XmlBaseHandler();
    private final ContextImpl context = new ContextImpl();
    private boolean hadError = false;
    private Hashtable patternTable;
    private Hashtable nameClassTable;
    private static final int INIT_CHILD_ALLOC = 5;
    private static final int PATTERN_CONTEXT = 0;
    private static final int ANY_NAME_CONTEXT = 1;
    private static final int NS_NAME_CONTEXT = 2;
    private SAXParseable parseable;

    private void initPatternTable() {
        this.patternTable = new Hashtable();
        this.patternTable.put("zeroOrMore", new ZeroOrMoreState());
        this.patternTable.put("oneOrMore", new OneOrMoreState());
        this.patternTable.put("optional", new OptionalState());
        this.patternTable.put("list", new ListState());
        this.patternTable.put("choice", new ChoiceState());
        this.patternTable.put("interleave", new InterleaveState());
        this.patternTable.put("group", new GroupState());
        this.patternTable.put("mixed", new MixedState());
        this.patternTable.put("element", new ElementState());
        this.patternTable.put("attribute", new AttributeState());
        this.patternTable.put("empty", new EmptyState());
        this.patternTable.put("text", new TextState());
        this.patternTable.put("value", new ValueState());
        this.patternTable.put("data", new DataState());
        this.patternTable.put("notAllowed", new NotAllowedState());
        this.patternTable.put("grammar", new GrammarState());
        this.patternTable.put("ref", new RefState());
        this.patternTable.put("parentRef", new ParentRefState());
        this.patternTable.put("externalRef", new ExternalRefState());
    }

    private void initNameClassTable() {
        this.nameClassTable = new Hashtable();
        this.nameClassTable.put("name", new NameState());
        this.nameClassTable.put("anyName", new AnyNameState());
        this.nameClassTable.put("nsName", new NsNameState());
        this.nameClassTable.put("choice", new NameClassChoiceState());
    }

    public ParsedPattern getParsedPattern() throws IllegalSchemaException {
        if (this.hadError) {
            throw new IllegalSchemaException();
        }
        return this.startPattern;
    }

    private void error(String key) throws SAXException {
        this.error(key, this.locator);
    }

    private void error(String key, String arg) throws SAXException {
        this.error(key, arg, this.locator);
    }

    void error(String key, String arg1, String arg2) throws SAXException {
        this.error(key, arg1, arg2, this.locator);
    }

    private void error(String key, Locator loc) throws SAXException {
        this.error(new SAXParseException(localizer.message(key), loc));
    }

    private void error(String key, String arg, Locator loc) throws SAXException {
        this.error(new SAXParseException(localizer.message(key, arg), loc));
    }

    private void error(String key, String arg1, String arg2, Locator loc) throws SAXException {
        this.error(new SAXParseException(localizer.message(key, arg1, arg2), loc));
    }

    private void error(SAXParseException e) throws SAXException {
        this.hadError = true;
        if (this.eh != null) {
            this.eh.error(e);
        }
    }

    void warning(String key) throws SAXException {
        this.warning(key, this.locator);
    }

    private void warning(String key, String arg) throws SAXException {
        this.warning(key, arg, this.locator);
    }

    private void warning(String key, String arg1, String arg2) throws SAXException {
        this.warning(key, arg1, arg2, this.locator);
    }

    private void warning(String key, Locator loc) throws SAXException {
        this.warning(new SAXParseException(localizer.message(key), loc));
    }

    private void warning(String key, String arg, Locator loc) throws SAXException {
        this.warning(new SAXParseException(localizer.message(key, arg), loc));
    }

    private void warning(String key, String arg1, String arg2, Locator loc) throws SAXException {
        this.warning(new SAXParseException(localizer.message(key, arg1, arg2), loc));
    }

    private void warning(SAXParseException e) throws SAXException {
        if (this.eh != null) {
            this.eh.warning(e);
        }
    }

    SchemaParser(SAXParseable parseable, XMLReader xr, ErrorHandler eh, SchemaBuilder schemaBuilder, IncludedGrammar grammar, Scope scope, String inheritedNs) throws SAXException {
        this.parseable = parseable;
        this.xr = xr;
        this.eh = eh;
        this.schemaBuilder = schemaBuilder;
        this.nameClassBuilder = schemaBuilder.getNameClassBuilder();
        if (eh != null) {
            xr.setErrorHandler(eh);
        }
        xr.setDTDHandler(this.context);
        if (schemaBuilder.usesComments()) {
            try {
                xr.setProperty("http://xml.org/sax/properties/lexical-handler", new LexicalHandlerImpl());
            } catch (SAXNotRecognizedException e) {
                this.warning("no_comment_support", xr.getClass().getName());
            } catch (SAXNotSupportedException e) {
                this.warning("no_comment_support", xr.getClass().getName());
            }
        }
        this.initPatternTable();
        this.initNameClassTable();
        new RootState(grammar, scope, inheritedNs).set();
    }

    private Context getContext() {
        return this.context;
    }

    private ParsedNameClass expandName(String name, String ns, Annotations anno) throws SAXException {
        int ic = name.indexOf(58);
        if (ic == -1) {
            return this.nameClassBuilder.makeName(ns, this.checkNCName(name), null, null, anno);
        }
        String prefix = this.checkNCName(name.substring(0, ic));
        String localName = this.checkNCName(name.substring(ic + 1));
        PrefixMapping tem = this.context.prefixMapping;
        while (tem != null) {
            if (tem.prefix.equals(prefix)) {
                return this.nameClassBuilder.makeName(tem.uri, localName, prefix, null, anno);
            }
            tem = tem.next;
        }
        this.error("undefined_prefix", prefix);
        return this.nameClassBuilder.makeName("", localName, null, null, anno);
    }

    private String findPrefix(String qName, String uri) {
        String prefix = null;
        if (qName == null || qName.equals("")) {
            PrefixMapping p = this.context.prefixMapping;
            while (p != null) {
                if (p.uri.equals(uri)) {
                    prefix = p.prefix;
                    break;
                }
                p = p.next;
            }
        } else {
            int off = qName.indexOf(58);
            if (off > 0) {
                prefix = qName.substring(0, off);
            }
        }
        return prefix;
    }

    private String checkNCName(String str) throws SAXException {
        if (!Naming.isNcname(str)) {
            this.error("invalid_ncname", str);
        }
        return str;
    }

    private String resolve(String systemId) throws SAXException {
        if (Uri.hasFragmentId(systemId)) {
            this.error("href_fragment_id");
        }
        systemId = Uri.escapeDisallowedChars(systemId);
        return Uri.resolve(this.xmlBaseHandler.getBaseUri(), systemId);
    }

    private Location makeLocation() {
        if (this.locator == null) {
            return null;
        }
        return this.schemaBuilder.makeLocation(this.locator.getSystemId(), this.locator.getLineNumber(), this.locator.getColumnNumber());
    }

    private void checkUri(String s) throws SAXException {
        if (!Uri.isValid(s)) {
            this.error("invalid_uri", s);
        }
    }

    static abstract class AbstractContext
    extends DtdContext
    implements Context {
        PrefixMapping prefixMapping;

        AbstractContext() {
            this.prefixMapping = new PrefixMapping("xml", "http://www.w3.org/XML/1998/namespace", null);
        }

        AbstractContext(AbstractContext context) {
            super(context);
            this.prefixMapping = context.prefixMapping;
        }

        @Override
        public String resolveNamespacePrefix(String prefix) {
            PrefixMapping p = this.prefixMapping;
            while (p != null) {
                if (p.prefix.equals(prefix)) {
                    return p.uri;
                }
                p = p.next;
            }
            return null;
        }

        @Override
        public Enumeration prefixes() {
            Vector<String> v = new Vector<String>();
            PrefixMapping p = this.prefixMapping;
            while (p != null) {
                if (!v.contains(p.prefix)) {
                    v.addElement(p.prefix);
                }
                p = p.next;
            }
            return v.elements();
        }

        @Override
        public Context copy() {
            return new SavedContext(this);
        }
    }

    class AnyNameState
    extends NameClassBaseState {
        ParsedNameClass except;

        AnyNameState() {
            this.except = null;
        }

        @Override
        State create() {
            return new AnyNameState();
        }

        @Override
        State createChildState(String localName) throws SAXException {
            if (localName.equals("except")) {
                if (this.except != null) {
                    SchemaParser.this.error("multiple_except");
                }
                return new NameClassChoiceState(this.getContext());
            }
            SchemaParser.this.error("expected_except", localName);
            return null;
        }

        int getContext() {
            return 1;
        }

        @Override
        ParsedNameClass makeNameClass() {
            if (this.except == null) {
                return this.makeNameClassNoExcept();
            }
            return this.makeNameClassExcept(this.except);
        }

        ParsedNameClass makeNameClassNoExcept() {
            return SchemaParser.this.nameClassBuilder.makeAnyName(this.startLocation, this.annotations);
        }

        ParsedNameClass makeNameClassExcept(ParsedNameClass except) {
            return SchemaParser.this.nameClassBuilder.makeAnyName(except, this.startLocation, this.annotations);
        }

        @Override
        void endChild(ParsedNameClass nameClass) {
            this.except = nameClass;
        }
    }

    class AttributeState
    extends PatternContainerState
    implements NameClassRef {
        ParsedNameClass nameClass;
        boolean nameClassWasAttribute;
        String name;

        AttributeState() {
        }

        @Override
        State create() {
            return new AttributeState();
        }

        @Override
        void setName(String name) {
            this.name = name;
        }

        @Override
        public void setNameClass(ParsedNameClass nc) {
            this.nameClass = nc;
        }

        @Override
        void endAttributes() throws SAXException {
            if (this.name != null) {
                String nsUse = this.ns != null ? this.ns : "";
                this.nameClass = SchemaParser.this.expandName(this.name, nsUse, null);
                this.nameClassWasAttribute = true;
            } else {
                new NameClassChildState(this, this).set();
            }
        }

        @Override
        void endForeignChild(ParsedElementAnnotation ea) {
            if (this.nameClassWasAttribute || this.childPatterns != null || this.nameClass == null) {
                super.endForeignChild(ea);
            } else {
                this.nameClass = SchemaParser.this.nameClassBuilder.annotateAfter(this.nameClass, ea);
            }
        }

        @Override
        void end() throws SAXException {
            if (this.childPatterns == null) {
                this.endChild((ParsedPattern)SchemaParser.this.schemaBuilder.makeText(this.startLocation, null));
            }
            super.end();
        }

        @Override
        ParsedPattern buildPattern(List<ParsedPattern> patterns, Location loc, Annotations anno) throws SAXException {
            return SchemaParser.this.schemaBuilder.makeAttribute(this.nameClass, super.buildPattern(patterns, loc, null), loc, anno);
        }

        @Override
        State createChildState(String localName) throws SAXException {
            State tem = super.createChildState(localName);
            if (tem != null && this.childPatterns != null) {
                SchemaParser.this.error("attribute_multi_pattern");
            }
            return tem;
        }
    }

    class ChoiceState
    extends PatternContainerState {
        ChoiceState() {
        }

        @Override
        State create() {
            return new ChoiceState();
        }

        @Override
        ParsedPattern buildPattern(List<ParsedPattern> patterns, Location loc, Annotations anno) throws SAXException {
            return SchemaParser.this.schemaBuilder.makeChoice(patterns, loc, anno);
        }
    }

    static interface CommentHandler {
        public void comment(String var1);
    }

    class ContextImpl
    extends AbstractContext {
        ContextImpl() {
        }

        @Override
        public String getBaseUri() {
            return SchemaParser.this.xmlBaseHandler.getBaseUri();
        }
    }

    class DataState
    extends State {
        String type;
        ParsedPattern except;
        DataPatternBuilder dpb;

        DataState() {
            this.except = null;
            this.dpb = null;
        }

        @Override
        State create() {
            return new DataState();
        }

        @Override
        State createChildState(String localName) throws SAXException {
            if (localName.equals("param")) {
                if (this.except != null) {
                    SchemaParser.this.error("param_after_except");
                }
                return new ParamState(this.dpb);
            }
            if (localName.equals("except")) {
                if (this.except != null) {
                    SchemaParser.this.error("multiple_except");
                }
                return new ChoiceState();
            }
            SchemaParser.this.error("expected_param_except", localName);
            return null;
        }

        @Override
        void setOtherAttribute(String name, String value) throws SAXException {
            if (name.equals("type")) {
                this.type = SchemaParser.this.checkNCName(value.trim());
            } else {
                super.setOtherAttribute(name, value);
            }
        }

        @Override
        void endAttributes() throws SAXException {
            if (this.type == null) {
                SchemaParser.this.error("missing_type_attribute");
            } else {
                this.dpb = SchemaParser.this.schemaBuilder.makeDataPatternBuilder(this.datatypeLibrary, this.type, this.startLocation);
            }
        }

        @Override
        void end() throws SAXException {
            Object p = this.dpb != null ? (this.except != null ? this.dpb.makePattern(this.except, this.startLocation, this.annotations) : this.dpb.makePattern(this.startLocation, this.annotations)) : SchemaParser.this.schemaBuilder.makeErrorPattern();
            this.parent.endChild((ParsedPattern)p);
        }

        @Override
        void endChild(ParsedPattern pattern) {
            this.except = pattern;
        }
    }

    class DefineState
    extends DefinitionState {
        String name;

        DefineState(GrammarSection section) {
            super(section);
        }

        @Override
        State create() {
            return new DefineState(null);
        }

        @Override
        void setName(String name) throws SAXException {
            this.name = SchemaParser.this.checkNCName(name);
        }

        @Override
        void endAttributes() throws SAXException {
            if (this.name == null) {
                SchemaParser.this.error("missing_name_attribute");
            }
        }

        @Override
        void sendPatternToParent(ParsedPattern p) {
            if (this.name != null) {
                this.section.define(this.name, this.combine, p, this.startLocation, this.annotations);
            }
        }
    }

    abstract class DefinitionState
    extends PatternContainerState {
        GrammarSection.Combine combine;
        final GrammarSection section;

        DefinitionState(GrammarSection section) {
            this.combine = null;
            this.section = section;
        }

        @Override
        void setOtherAttribute(String name, String value) throws SAXException {
            if (name.equals("combine")) {
                if ((value = value.trim()).equals("choice")) {
                    this.combine = GrammarSection.COMBINE_CHOICE;
                } else if (value.equals("interleave")) {
                    this.combine = GrammarSection.COMBINE_INTERLEAVE;
                } else {
                    SchemaParser.this.error("combine_attribute_bad_value", value);
                }
            } else {
                super.setOtherAttribute(name, value);
            }
        }

        @Override
        ParsedPattern buildPattern(List<ParsedPattern> patterns, Location loc, Annotations anno) throws SAXException {
            return super.buildPattern(patterns, loc, null);
        }
    }

    class DivState
    extends GrammarSectionState {
        final Div div;

        DivState(Div div) {
            super(div);
            this.div = div;
        }

        @Override
        void end() throws SAXException {
            super.end();
            this.div.endDiv(this.startLocation, this.annotations);
        }
    }

    class ElementState
    extends PatternContainerState
    implements NameClassRef {
        ParsedNameClass nameClass;
        boolean nameClassWasAttribute;
        String name;

        ElementState() {
        }

        @Override
        void setName(String name) {
            this.name = name;
        }

        @Override
        public void setNameClass(ParsedNameClass nc) {
            this.nameClass = nc;
        }

        @Override
        void endAttributes() throws SAXException {
            if (this.name != null) {
                this.nameClass = SchemaParser.this.expandName(this.name, this.getNs(), null);
                this.nameClassWasAttribute = true;
            } else {
                new NameClassChildState(this, this).set();
            }
        }

        @Override
        State create() {
            return new ElementState();
        }

        @Override
        ParsedPattern buildPattern(List<ParsedPattern> patterns, Location loc, Annotations anno) throws SAXException {
            return SchemaParser.this.schemaBuilder.makeElement(this.nameClass, super.buildPattern(patterns, loc, null), loc, anno);
        }

        @Override
        void endForeignChild(ParsedElementAnnotation ea) {
            if (this.nameClassWasAttribute || this.childPatterns != null || this.nameClass == null) {
                super.endForeignChild(ea);
            } else {
                this.nameClass = SchemaParser.this.nameClassBuilder.annotateAfter(this.nameClass, ea);
            }
        }
    }

    abstract class EmptyContentState
    extends State {
        EmptyContentState() {
        }

        @Override
        State createChildState(String localName) throws SAXException {
            SchemaParser.this.error("expected_empty", localName);
            return null;
        }

        abstract ParsedPattern makePattern() throws SAXException;

        @Override
        void end() throws SAXException {
            if (this.comments != null) {
                if (this.annotations == null) {
                    this.annotations = SchemaParser.this.schemaBuilder.makeAnnotations(null, SchemaParser.this.getContext());
                }
                this.annotations.addComment(this.comments);
                this.comments = null;
            }
            this.parent.endChild(this.makePattern());
        }
    }

    class EmptyState
    extends EmptyContentState {
        EmptyState() {
        }

        @Override
        State create() {
            return new EmptyState();
        }

        @Override
        ParsedPattern makePattern() {
            return SchemaParser.this.schemaBuilder.makeEmpty(this.startLocation, this.annotations);
        }
    }

    class ExternalRefState
    extends EmptyContentState {
        String href;

        ExternalRefState() {
        }

        @Override
        State create() {
            return new ExternalRefState();
        }

        @Override
        void setOtherAttribute(String name, String value) throws SAXException {
            if (name.equals("href")) {
                this.href = value;
                SchemaParser.this.checkUri(this.href);
            } else {
                super.setOtherAttribute(name, value);
            }
        }

        @Override
        void endAttributes() throws SAXException {
            if (this.href == null) {
                SchemaParser.this.error("missing_href_attribute");
            } else {
                this.href = SchemaParser.this.resolve(this.href);
            }
        }

        @Override
        ParsedPattern makePattern() {
            if (this.href != null) {
                try {
                    return SchemaParser.this.schemaBuilder.makeExternalRef(SchemaParser.this.parseable, this.href, this.getNs(), this.scope, this.startLocation, this.annotations);
                } catch (IllegalSchemaException illegalSchemaException) {
                    // empty catch block
                }
            }
            return SchemaParser.this.schemaBuilder.makeErrorPattern();
        }
    }

    class ForeignElementHandler
    extends Handler {
        final State nextState;
        ElementAnnotationBuilder builder;
        final Stack builderStack;
        StringBuffer textBuf;
        Location textLoc;

        ForeignElementHandler(State nextState, CommentList comments) {
            this.builderStack = new Stack();
            this.nextState = nextState;
            this.comments = comments;
        }

        @Override
        public void startElement(String namespaceURI, String localName, String qName, Attributes atts) {
            this.flushText();
            if (this.builder != null) {
                this.builderStack.push(this.builder);
            }
            Location loc = SchemaParser.this.makeLocation();
            this.builder = SchemaParser.this.schemaBuilder.makeElementAnnotationBuilder(namespaceURI, localName, SchemaParser.this.findPrefix(qName, namespaceURI), loc, this.getComments(), SchemaParser.this.getContext());
            int len = atts.getLength();
            for (int i = 0; i < len; ++i) {
                String uri = atts.getURI(i);
                this.builder.addAttribute(uri, atts.getLocalName(i), SchemaParser.this.findPrefix(atts.getQName(i), uri), atts.getValue(i), loc);
            }
        }

        @Override
        public void endElement(String namespaceURI, String localName, String qName) {
            this.flushText();
            if (this.comments != null) {
                this.builder.addComment(this.getComments());
            }
            Object ea = this.builder.makeElementAnnotation();
            if (this.builderStack.empty()) {
                this.nextState.endForeignChild((ParsedElementAnnotation)ea);
                this.nextState.set();
            } else {
                this.builder = (ElementAnnotationBuilder)this.builderStack.pop();
                this.builder.addElement(ea);
            }
        }

        @Override
        public void characters(char[] ch, int start, int length) {
            if (this.textBuf == null) {
                this.textBuf = new StringBuffer();
            }
            this.textBuf.append(ch, start, length);
            if (this.textLoc == null) {
                this.textLoc = SchemaParser.this.makeLocation();
            }
        }

        @Override
        public void comment(String value) {
            this.flushText();
            super.comment(value);
        }

        void flushText() {
            if (this.textBuf != null && this.textBuf.length() != 0) {
                this.builder.addText(this.textBuf.toString(), this.textLoc, this.getComments());
                this.textBuf.setLength(0);
            }
            this.textLoc = null;
        }
    }

    class GrammarSectionState
    extends State {
        GrammarSection section;

        GrammarSectionState() {
        }

        GrammarSectionState(GrammarSection section) {
            this.section = section;
        }

        @Override
        State create() {
            return new GrammarSectionState(null);
        }

        @Override
        State createChildState(String localName) throws SAXException {
            Include include;
            if (localName.equals("define")) {
                return new DefineState(this.section);
            }
            if (localName.equals("start")) {
                return new StartState(this.section);
            }
            if (localName.equals("include") && (include = this.section.makeInclude()) != null) {
                return new IncludeState(include);
            }
            if (localName.equals("div")) {
                return new DivState(this.section.makeDiv());
            }
            SchemaParser.this.error("expected_define", localName);
            return null;
        }

        @Override
        void end() throws SAXException {
            if (this.comments != null) {
                this.section.topLevelComment(this.comments);
                this.comments = null;
            }
        }

        @Override
        void endForeignChild(ParsedElementAnnotation ea) {
            this.section.topLevelAnnotation(ea);
        }
    }

    class GrammarState
    extends GrammarSectionState {
        Grammar grammar;

        GrammarState() {
        }

        @Override
        void setParent(State parent) {
            super.setParent(parent);
            this.grammar = SchemaParser.this.schemaBuilder.makeGrammar(this.scope);
            this.section = this.grammar;
            this.scope = this.grammar;
        }

        @Override
        State create() {
            return new GrammarState();
        }

        @Override
        void end() throws SAXException {
            super.end();
            this.parent.endChild((ParsedPattern)this.grammar.endGrammar(this.startLocation, this.annotations));
        }
    }

    class GroupState
    extends PatternContainerState {
        GroupState() {
        }

        @Override
        State create() {
            return new GroupState();
        }
    }

    abstract class Handler
    implements ContentHandler,
    CommentHandler {
        CommentList comments;

        Handler() {
        }

        CommentList getComments() {
            CommentList tem = this.comments;
            this.comments = null;
            return tem;
        }

        @Override
        public void comment(String value) {
            if (this.comments == null) {
                this.comments = SchemaParser.this.schemaBuilder.makeCommentList();
            }
            this.comments.addComment(value, SchemaParser.this.makeLocation());
        }

        @Override
        public void processingInstruction(String target, String date) {
        }

        @Override
        public void skippedEntity(String name) {
        }

        @Override
        public void ignorableWhitespace(char[] ch, int start, int len) {
        }

        @Override
        public void startDocument() {
        }

        @Override
        public void endDocument() {
        }

        @Override
        public void startPrefixMapping(String prefix, String uri) {
            ((SchemaParser)SchemaParser.this).context.prefixMapping = new PrefixMapping(prefix, uri, ((SchemaParser)SchemaParser.this).context.prefixMapping);
        }

        @Override
        public void endPrefixMapping(String prefix) {
            ((SchemaParser)SchemaParser.this).context.prefixMapping = ((SchemaParser)SchemaParser.this).context.prefixMapping.next;
        }

        @Override
        public void setDocumentLocator(Locator loc) {
            SchemaParser.this.locator = loc;
            SchemaParser.this.xmlBaseHandler.setLocator(loc);
        }
    }

    class IncludeState
    extends GrammarSectionState {
        String href;
        final Include include;

        IncludeState(Include include) {
            super(include);
            this.include = include;
        }

        @Override
        void setOtherAttribute(String name, String value) throws SAXException {
            if (name.equals("href")) {
                this.href = value;
                SchemaParser.this.checkUri(this.href);
            } else {
                super.setOtherAttribute(name, value);
            }
        }

        @Override
        void endAttributes() throws SAXException {
            if (this.href == null) {
                SchemaParser.this.error("missing_href_attribute");
            } else {
                this.href = SchemaParser.this.resolve(this.href);
            }
        }

        @Override
        void end() throws SAXException {
            super.end();
            if (this.href != null) {
                try {
                    this.include.endInclude(SchemaParser.this.parseable, this.href, this.getNs(), this.startLocation, this.annotations);
                } catch (IllegalSchemaException illegalSchemaException) {
                    // empty catch block
                }
            }
        }
    }

    class InterleaveState
    extends PatternContainerState {
        InterleaveState() {
        }

        @Override
        State create() {
            return new InterleaveState();
        }

        @Override
        ParsedPattern buildPattern(List<ParsedPattern> patterns, Location loc, Annotations anno) {
            return SchemaParser.this.schemaBuilder.makeInterleave(patterns, loc, anno);
        }
    }

    class LexicalHandlerImpl
    extends AbstractLexicalHandler {
        private boolean inDtd = false;

        LexicalHandlerImpl() {
        }

        @Override
        public void startDTD(String s, String s1, String s2) throws SAXException {
            this.inDtd = true;
        }

        @Override
        public void endDTD() throws SAXException {
            this.inDtd = false;
        }

        @Override
        public void comment(char[] chars, int start, int length) throws SAXException {
            if (!this.inDtd) {
                ((CommentHandler)((Object)SchemaParser.this.xr.getContentHandler())).comment(new String(chars, start, length));
            }
        }
    }

    class ListState
    extends PatternContainerState {
        ListState() {
        }

        @Override
        State create() {
            return new ListState();
        }

        @Override
        ParsedPattern buildPattern(List<ParsedPattern> patterns, Location loc, Annotations anno) throws SAXException {
            return SchemaParser.this.schemaBuilder.makeList(super.buildPattern(patterns, loc, null), loc, anno);
        }
    }

    class MergeGrammarState
    extends GrammarSectionState {
        final IncludedGrammar grammar;

        MergeGrammarState(IncludedGrammar grammar) {
            super(grammar);
            this.grammar = grammar;
        }

        @Override
        void end() throws SAXException {
            super.end();
            this.parent.endChild((ParsedPattern)this.grammar.endIncludedGrammar(this.startLocation, this.annotations));
        }
    }

    class MixedState
    extends PatternContainerState {
        MixedState() {
        }

        @Override
        State create() {
            return new MixedState();
        }

        @Override
        ParsedPattern buildPattern(List<ParsedPattern> patterns, Location loc, Annotations anno) throws SAXException {
            return SchemaParser.this.schemaBuilder.makeMixed(super.buildPattern(patterns, loc, null), loc, anno);
        }
    }

    abstract class NameClassBaseState
    extends State {
        NameClassBaseState() {
        }

        abstract ParsedNameClass makeNameClass() throws SAXException;

        @Override
        void end() throws SAXException {
            this.parent.endChild(this.makeNameClass());
        }
    }

    class NameClassChildState
    extends NameClassContainerState {
        final State prevState;
        final NameClassRef nameClassRef;

        @Override
        State create() {
            return null;
        }

        NameClassChildState(State prevState, NameClassRef nameClassRef) {
            this.prevState = prevState;
            this.nameClassRef = nameClassRef;
            this.setParent(prevState.parent);
            this.ns = prevState.ns;
        }

        @Override
        void endChild(ParsedNameClass nameClass) {
            this.nameClassRef.setNameClass(nameClass);
            this.prevState.set();
        }

        @Override
        void endForeignChild(ParsedElementAnnotation ea) {
            this.prevState.endForeignChild(ea);
        }

        @Override
        void end() throws SAXException {
            this.nameClassRef.setNameClass((ParsedNameClass)SchemaParser.this.nameClassBuilder.makeErrorNameClass());
            SchemaParser.this.error("missing_name_class");
            this.prevState.set();
            this.prevState.end();
        }
    }

    class NameClassChoiceState
    extends NameClassContainerState {
        private ParsedNameClass[] nameClasses;
        private int nNameClasses;
        private int context;

        NameClassChoiceState() {
            this.context = 0;
        }

        NameClassChoiceState(int context) {
            this.context = context;
        }

        @Override
        void setParent(State parent) {
            super.setParent(parent);
            if (parent instanceof NameClassChoiceState) {
                this.context = ((NameClassChoiceState)parent).context;
            }
        }

        @Override
        State create() {
            return new NameClassChoiceState();
        }

        @Override
        State createChildState(String localName) throws SAXException {
            if (localName.equals("anyName")) {
                if (this.context >= 1) {
                    SchemaParser.this.error(this.context == 1 ? "any_name_except_contains_any_name" : "ns_name_except_contains_any_name");
                    return null;
                }
            } else if (localName.equals("nsName") && this.context == 2) {
                SchemaParser.this.error("ns_name_except_contains_ns_name");
                return null;
            }
            return super.createChildState(localName);
        }

        @Override
        void endChild(ParsedNameClass nc) {
            if (this.nameClasses == null) {
                this.nameClasses = new ParsedNameClass[5];
            } else if (this.nNameClasses >= this.nameClasses.length) {
                ParsedNameClass[] newNameClasses = new ParsedNameClass[this.nameClasses.length * 2];
                System.arraycopy(this.nameClasses, 0, newNameClasses, 0, this.nameClasses.length);
                this.nameClasses = newNameClasses;
            }
            this.nameClasses[this.nNameClasses++] = nc;
        }

        @Override
        void endForeignChild(ParsedElementAnnotation ea) {
            if (this.nNameClasses == 0) {
                super.endForeignChild(ea);
            } else {
                this.nameClasses[this.nNameClasses - 1] = SchemaParser.this.nameClassBuilder.annotateAfter(this.nameClasses[this.nNameClasses - 1], ea);
            }
        }

        @Override
        void end() throws SAXException {
            if (this.nNameClasses == 0) {
                SchemaParser.this.error("missing_name_class");
                this.parent.endChild((ParsedNameClass)SchemaParser.this.nameClassBuilder.makeErrorNameClass());
                return;
            }
            if (this.comments != null) {
                this.nameClasses[this.nNameClasses - 1] = SchemaParser.this.nameClassBuilder.commentAfter(this.nameClasses[this.nNameClasses - 1], this.comments);
                this.comments = null;
            }
            this.parent.endChild(SchemaParser.this.nameClassBuilder.makeChoice(Arrays.asList(this.nameClasses).subList(0, this.nNameClasses), this.startLocation, this.annotations));
        }
    }

    abstract class NameClassContainerState
    extends State {
        NameClassContainerState() {
        }

        @Override
        State createChildState(String localName) throws SAXException {
            State state = (State)SchemaParser.this.nameClassTable.get(localName);
            if (state == null) {
                SchemaParser.this.error("expected_name_class", localName);
                return null;
            }
            return state.create();
        }
    }

    static interface NameClassRef {
        public void setNameClass(ParsedNameClass var1);
    }

    class NameState
    extends NameClassBaseState {
        final StringBuffer buf = new StringBuffer();

        NameState() {
        }

        @Override
        State createChildState(String localName) throws SAXException {
            SchemaParser.this.error("expected_name", localName);
            return null;
        }

        @Override
        State create() {
            return new NameState();
        }

        @Override
        public void characters(char[] ch, int start, int len) {
            this.buf.append(ch, start, len);
        }

        @Override
        void checkForeignElement() throws SAXException {
            SchemaParser.this.error("name_contains_foreign_element");
        }

        @Override
        ParsedNameClass makeNameClass() throws SAXException {
            this.mergeLeadingComments();
            return SchemaParser.this.expandName(this.buf.toString().trim(), this.getNs(), this.annotations);
        }
    }

    class NotAllowedState
    extends EmptyContentState {
        NotAllowedState() {
        }

        @Override
        State create() {
            return new NotAllowedState();
        }

        @Override
        ParsedPattern makePattern() {
            return SchemaParser.this.schemaBuilder.makeNotAllowed(this.startLocation, this.annotations);
        }
    }

    class NsNameState
    extends AnyNameState {
        NsNameState() {
        }

        @Override
        State create() {
            return new NsNameState();
        }

        @Override
        ParsedNameClass makeNameClassNoExcept() {
            return SchemaParser.this.nameClassBuilder.makeNsName(this.getNs(), null, null);
        }

        @Override
        ParsedNameClass makeNameClassExcept(ParsedNameClass except) {
            return SchemaParser.this.nameClassBuilder.makeNsName(this.getNs(), except, null, null);
        }

        @Override
        int getContext() {
            return 2;
        }
    }

    class OneOrMoreState
    extends PatternContainerState {
        OneOrMoreState() {
        }

        @Override
        State create() {
            return new OneOrMoreState();
        }

        @Override
        ParsedPattern buildPattern(List<ParsedPattern> patterns, Location loc, Annotations anno) throws SAXException {
            return SchemaParser.this.schemaBuilder.makeOneOrMore(super.buildPattern(patterns, loc, null), loc, anno);
        }
    }

    class OptionalState
    extends PatternContainerState {
        OptionalState() {
        }

        @Override
        State create() {
            return new OptionalState();
        }

        @Override
        ParsedPattern buildPattern(List<ParsedPattern> patterns, Location loc, Annotations anno) throws SAXException {
            return SchemaParser.this.schemaBuilder.makeOptional(super.buildPattern(patterns, loc, null), loc, anno);
        }
    }

    class ParamState
    extends State {
        private final StringBuffer buf;
        private final DataPatternBuilder dpb;
        private String name;

        ParamState(DataPatternBuilder dpb) {
            this.buf = new StringBuffer();
            this.dpb = dpb;
        }

        @Override
        State create() {
            return new ParamState(null);
        }

        @Override
        void setName(String name) throws SAXException {
            this.name = SchemaParser.this.checkNCName(name);
        }

        @Override
        void endAttributes() throws SAXException {
            if (this.name == null) {
                SchemaParser.this.error("missing_name_attribute");
            }
        }

        @Override
        State createChildState(String localName) throws SAXException {
            SchemaParser.this.error("expected_empty", localName);
            return null;
        }

        @Override
        public void characters(char[] ch, int start, int len) {
            this.buf.append(ch, start, len);
        }

        @Override
        void checkForeignElement() throws SAXException {
            SchemaParser.this.error("param_contains_foreign_element");
        }

        @Override
        void end() throws SAXException {
            if (this.name == null) {
                return;
            }
            if (this.dpb == null) {
                return;
            }
            this.mergeLeadingComments();
            this.dpb.addParam(this.name, this.buf.toString(), SchemaParser.this.getContext(), this.getNs(), this.startLocation, this.annotations);
        }
    }

    class ParentRefState
    extends RefState {
        ParentRefState() {
        }

        @Override
        State create() {
            return new ParentRefState();
        }

        @Override
        ParsedPattern makePattern() throws SAXException {
            if (this.name == null) {
                return SchemaParser.this.schemaBuilder.makeErrorPattern();
            }
            if (this.scope == null) {
                SchemaParser.this.error("parent_ref_outside_grammar", this.name);
                return SchemaParser.this.schemaBuilder.makeErrorPattern();
            }
            return this.scope.makeParentRef(this.name, this.startLocation, this.annotations);
        }
    }

    abstract class PatternContainerState
    extends State {
        List<ParsedPattern> childPatterns;

        PatternContainerState() {
        }

        @Override
        State createChildState(String localName) throws SAXException {
            State state = (State)SchemaParser.this.patternTable.get(localName);
            if (state == null) {
                SchemaParser.this.error("expected_pattern", localName);
                return null;
            }
            return state.create();
        }

        ParsedPattern buildPattern(List<ParsedPattern> patterns, Location loc, Annotations anno) throws SAXException {
            if (patterns.size() == 1 && anno == null) {
                return patterns.get(0);
            }
            return SchemaParser.this.schemaBuilder.makeGroup(patterns, loc, anno);
        }

        @Override
        void endChild(ParsedPattern pattern) {
            if (this.childPatterns == null) {
                this.childPatterns = new ArrayList<ParsedPattern>(5);
            }
            this.childPatterns.add(pattern);
        }

        @Override
        void endForeignChild(ParsedElementAnnotation ea) {
            super.endForeignChild(ea);
            if (this.childPatterns != null) {
                int idx = this.childPatterns.size() - 1;
                this.childPatterns.set(idx, SchemaParser.this.schemaBuilder.annotateAfter(this.childPatterns.get(idx), ea));
            }
        }

        @Override
        void end() throws SAXException {
            if (this.childPatterns == null) {
                SchemaParser.this.error("missing_children");
                this.endChild((ParsedPattern)SchemaParser.this.schemaBuilder.makeErrorPattern());
            }
            if (this.comments != null) {
                int idx = this.childPatterns.size() - 1;
                this.childPatterns.set(idx, SchemaParser.this.schemaBuilder.commentAfter(this.childPatterns.get(idx), this.comments));
                this.comments = null;
            }
            this.sendPatternToParent(this.buildPattern(this.childPatterns, this.startLocation, this.annotations));
        }

        void sendPatternToParent(ParsedPattern p) {
            this.parent.endChild(p);
        }
    }

    static class PrefixMapping {
        final String prefix;
        final String uri;
        final PrefixMapping next;

        PrefixMapping(String prefix, String uri, PrefixMapping next) {
            this.prefix = prefix;
            this.uri = uri;
            this.next = next;
        }
    }

    class RefState
    extends EmptyContentState {
        String name;

        RefState() {
        }

        @Override
        State create() {
            return new RefState();
        }

        @Override
        void endAttributes() throws SAXException {
            if (this.name == null) {
                SchemaParser.this.error("missing_name_attribute");
            }
        }

        @Override
        void setName(String name) throws SAXException {
            this.name = SchemaParser.this.checkNCName(name);
        }

        @Override
        ParsedPattern makePattern() throws SAXException {
            if (this.name == null) {
                return SchemaParser.this.schemaBuilder.makeErrorPattern();
            }
            if (this.scope == null) {
                SchemaParser.this.error("ref_outside_grammar", this.name);
                return SchemaParser.this.schemaBuilder.makeErrorPattern();
            }
            return this.scope.makeRef(this.name, this.startLocation, this.annotations);
        }
    }

    class RootState
    extends PatternContainerState {
        IncludedGrammar grammar;

        RootState() {
        }

        RootState(IncludedGrammar grammar, Scope scope, String ns) {
            this.grammar = grammar;
            this.scope = scope;
            this.nsInherit = ns;
            this.datatypeLibrary = "";
        }

        @Override
        State create() {
            return new RootState();
        }

        @Override
        State createChildState(String localName) throws SAXException {
            if (this.grammar == null) {
                return super.createChildState(localName);
            }
            if (localName.equals("grammar")) {
                return new MergeGrammarState(this.grammar);
            }
            SchemaParser.this.error("expected_grammar", localName);
            return null;
        }

        @Override
        void checkForeignElement() throws SAXException {
            SchemaParser.this.error("root_bad_namespace_uri", SchemaParser.relaxng10URI);
        }

        @Override
        void endChild(ParsedPattern pattern) {
            SchemaParser.this.startPattern = pattern;
        }

        @Override
        boolean isRelaxNGElement(String uri) throws SAXException {
            if (!uri.startsWith(relaxngURIPrefix)) {
                return false;
            }
            if (!uri.equals(SchemaParser.relaxng10URI)) {
                SchemaParser.this.warning("wrong_uri_version", SchemaParser.relaxng10URI.substring(relaxngURIPrefix.length()), uri.substring(relaxngURIPrefix.length()));
            }
            SchemaParser.this.relaxngURI = uri;
            return true;
        }
    }

    static class SavedContext
    extends AbstractContext {
        private final String baseUri;

        SavedContext(AbstractContext context) {
            super(context);
            this.baseUri = context.getBaseUri();
        }

        @Override
        public String getBaseUri() {
            return this.baseUri;
        }
    }

    abstract class SinglePatternContainerState
    extends PatternContainerState {
        SinglePatternContainerState() {
        }

        @Override
        State createChildState(String localName) throws SAXException {
            if (this.childPatterns == null) {
                return super.createChildState(localName);
            }
            SchemaParser.this.error("too_many_children");
            return null;
        }
    }

    static class Skipper
    extends DefaultHandler
    implements CommentHandler {
        int level = 1;
        final State nextState;

        Skipper(State nextState) {
            this.nextState = nextState;
        }

        @Override
        public void startElement(String namespaceURI, String localName, String qName, Attributes atts) throws SAXException {
            ++this.level;
        }

        @Override
        public void endElement(String namespaceURI, String localName, String qName) throws SAXException {
            if (--this.level == 0) {
                this.nextState.set();
            }
        }

        @Override
        public void comment(String value) {
        }
    }

    class StartState
    extends DefinitionState {
        StartState(GrammarSection section) {
            super(section);
        }

        @Override
        State create() {
            return new StartState(null);
        }

        @Override
        void sendPatternToParent(ParsedPattern p) {
            this.section.define("\u0000#start\u0000", this.combine, p, this.startLocation, this.annotations);
        }

        @Override
        State createChildState(String localName) throws SAXException {
            State tem = super.createChildState(localName);
            if (tem != null && this.childPatterns != null) {
                SchemaParser.this.error("start_multi_pattern");
            }
            return tem;
        }
    }

    abstract class State
    extends Handler {
        State parent;
        String nsInherit;
        String ns;
        String datatypeLibrary;
        Scope scope;
        Location startLocation;
        Annotations annotations;

        State() {
        }

        void set() {
            SchemaParser.this.xr.setContentHandler(this);
        }

        abstract State create();

        abstract State createChildState(String var1) throws SAXException;

        void setParent(State parent) {
            this.parent = parent;
            this.nsInherit = parent.getNs();
            this.datatypeLibrary = parent.datatypeLibrary;
            this.scope = parent.scope;
            this.startLocation = SchemaParser.this.makeLocation();
            if (parent.comments != null) {
                this.annotations = SchemaParser.this.schemaBuilder.makeAnnotations(parent.comments, SchemaParser.this.getContext());
                parent.comments = null;
            } else if (parent instanceof RootState) {
                this.annotations = SchemaParser.this.schemaBuilder.makeAnnotations(null, SchemaParser.this.getContext());
            }
        }

        String getNs() {
            return this.ns == null ? this.nsInherit : this.ns;
        }

        boolean isRelaxNGElement(String uri) throws SAXException {
            return uri.equals(SchemaParser.this.relaxngURI);
        }

        @Override
        public void startElement(String namespaceURI, String localName, String qName, Attributes atts) throws SAXException {
            SchemaParser.this.xmlBaseHandler.startElement();
            if (this.isRelaxNGElement(namespaceURI)) {
                State state = this.createChildState(localName);
                if (state == null) {
                    SchemaParser.this.xr.setContentHandler(new Skipper(this));
                    return;
                }
                state.setParent(this);
                state.set();
                state.attributes(atts);
            } else {
                this.checkForeignElement();
                ForeignElementHandler feh = new ForeignElementHandler(this, this.getComments());
                feh.startElement(namespaceURI, localName, qName, atts);
                SchemaParser.this.xr.setContentHandler(feh);
            }
        }

        @Override
        public void endElement(String namespaceURI, String localName, String qName) throws SAXException {
            SchemaParser.this.xmlBaseHandler.endElement();
            this.parent.set();
            this.end();
        }

        void setName(String name) throws SAXException {
            SchemaParser.this.error("illegal_name_attribute");
        }

        void setOtherAttribute(String name, String value) throws SAXException {
            SchemaParser.this.error("illegal_attribute_ignored", name);
        }

        void endAttributes() throws SAXException {
        }

        void checkForeignElement() throws SAXException {
        }

        void attributes(Attributes atts) throws SAXException {
            int len = atts.getLength();
            for (int i = 0; i < len; ++i) {
                String uri = atts.getURI(i);
                if (uri.length() == 0) {
                    String name = atts.getLocalName(i);
                    if (name.equals("name")) {
                        this.setName(atts.getValue(i).trim());
                        continue;
                    }
                    if (name.equals("ns")) {
                        this.ns = atts.getValue(i);
                        continue;
                    }
                    if (name.equals("datatypeLibrary")) {
                        this.datatypeLibrary = atts.getValue(i);
                        SchemaParser.this.checkUri(this.datatypeLibrary);
                        if (!this.datatypeLibrary.equals("") && !Uri.isAbsolute(this.datatypeLibrary)) {
                            SchemaParser.this.error("relative_datatype_library");
                        }
                        if (Uri.hasFragmentId(this.datatypeLibrary)) {
                            SchemaParser.this.error("fragment_identifier_datatype_library");
                        }
                        this.datatypeLibrary = Uri.escapeDisallowedChars(this.datatypeLibrary);
                        continue;
                    }
                    this.setOtherAttribute(name, atts.getValue(i));
                    continue;
                }
                if (uri.equals(SchemaParser.this.relaxngURI)) {
                    SchemaParser.this.error("qualified_attribute", atts.getLocalName(i));
                    continue;
                }
                if (uri.equals("http://www.w3.org/XML/1998/namespace") && atts.getLocalName(i).equals("base")) {
                    SchemaParser.this.xmlBaseHandler.xmlBaseAttribute(atts.getValue(i));
                    continue;
                }
                if (this.annotations == null) {
                    this.annotations = SchemaParser.this.schemaBuilder.makeAnnotations(null, SchemaParser.this.getContext());
                }
                this.annotations.addAttribute(uri, atts.getLocalName(i), SchemaParser.this.findPrefix(atts.getQName(i), uri), atts.getValue(i), this.startLocation);
            }
            this.endAttributes();
        }

        abstract void end() throws SAXException;

        void endChild(ParsedPattern pattern) {
        }

        void endChild(ParsedNameClass nc) {
        }

        @Override
        public void startDocument() {
        }

        @Override
        public void endDocument() {
            if (this.comments != null && SchemaParser.this.startPattern != null) {
                SchemaParser.this.startPattern = SchemaParser.this.schemaBuilder.commentAfter(SchemaParser.this.startPattern, this.comments);
                this.comments = null;
            }
        }

        @Override
        public void characters(char[] ch, int start, int len) throws SAXException {
            block3: for (int i = 0; i < len; ++i) {
                switch (ch[start + i]) {
                    case '\t': 
                    case '\n': 
                    case '\r': 
                    case ' ': {
                        continue block3;
                    }
                    default: {
                        SchemaParser.this.error("illegal_characters_ignored");
                    }
                }
            }
        }

        boolean isPatternNamespaceURI(String s) {
            return s.equals(SchemaParser.this.relaxngURI);
        }

        void endForeignChild(ParsedElementAnnotation ea) {
            if (this.annotations == null) {
                this.annotations = SchemaParser.this.schemaBuilder.makeAnnotations(null, SchemaParser.this.getContext());
            }
            this.annotations.addElement(ea);
        }

        void mergeLeadingComments() {
            if (this.comments != null) {
                if (this.annotations == null) {
                    this.annotations = SchemaParser.this.schemaBuilder.makeAnnotations(this.comments, SchemaParser.this.getContext());
                } else {
                    this.annotations.addLeadingComment(this.comments);
                }
                this.comments = null;
            }
        }
    }

    class TextState
    extends EmptyContentState {
        TextState() {
        }

        @Override
        State create() {
            return new TextState();
        }

        @Override
        ParsedPattern makePattern() {
            return SchemaParser.this.schemaBuilder.makeText(this.startLocation, this.annotations);
        }
    }

    class ValueState
    extends EmptyContentState {
        final StringBuffer buf = new StringBuffer();
        String type;

        ValueState() {
        }

        @Override
        State create() {
            return new ValueState();
        }

        @Override
        void setOtherAttribute(String name, String value) throws SAXException {
            if (name.equals("type")) {
                this.type = SchemaParser.this.checkNCName(value.trim());
            } else {
                super.setOtherAttribute(name, value);
            }
        }

        @Override
        public void characters(char[] ch, int start, int len) {
            this.buf.append(ch, start, len);
        }

        @Override
        void checkForeignElement() throws SAXException {
            SchemaParser.this.error("value_contains_foreign_element");
        }

        @Override
        ParsedPattern makePattern() throws SAXException {
            if (this.type == null) {
                return this.makePattern("", "token");
            }
            return this.makePattern(this.datatypeLibrary, this.type);
        }

        @Override
        void end() throws SAXException {
            this.mergeLeadingComments();
            super.end();
        }

        ParsedPattern makePattern(String datatypeLibrary, String type) {
            return SchemaParser.this.schemaBuilder.makeValue(datatypeLibrary, type, this.buf.toString(), SchemaParser.this.getContext(), this.getNs(), this.startLocation, this.annotations);
        }
    }

    class ZeroOrMoreState
    extends PatternContainerState {
        ZeroOrMoreState() {
        }

        @Override
        State create() {
            return new ZeroOrMoreState();
        }

        @Override
        ParsedPattern buildPattern(List<ParsedPattern> patterns, Location loc, Annotations anno) throws SAXException {
            return SchemaParser.this.schemaBuilder.makeZeroOrMore(super.buildPattern(patterns, loc, null), loc, anno);
        }
    }
}

