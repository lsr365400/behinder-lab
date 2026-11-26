/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.ast.builder.BuildException;
import com.sun.xml.internal.rngom.ast.builder.DataPatternBuilder;
import com.sun.xml.internal.rngom.ast.builder.ElementAnnotationBuilder;
import com.sun.xml.internal.rngom.ast.builder.Grammar;
import com.sun.xml.internal.rngom.ast.builder.NameClassBuilder;
import com.sun.xml.internal.rngom.ast.builder.SchemaBuilder;
import com.sun.xml.internal.rngom.ast.builder.Scope;
import com.sun.xml.internal.rngom.ast.om.ParsedPattern;
import com.sun.xml.internal.rngom.ast.util.LocatorImpl;
import com.sun.xml.internal.rngom.digested.Annotation;
import com.sun.xml.internal.rngom.digested.CommentListImpl;
import com.sun.xml.internal.rngom.digested.DAttributePattern;
import com.sun.xml.internal.rngom.digested.DChoicePattern;
import com.sun.xml.internal.rngom.digested.DContainerPattern;
import com.sun.xml.internal.rngom.digested.DElementPattern;
import com.sun.xml.internal.rngom.digested.DEmptyPattern;
import com.sun.xml.internal.rngom.digested.DGrammarPattern;
import com.sun.xml.internal.rngom.digested.DGroupPattern;
import com.sun.xml.internal.rngom.digested.DInterleavePattern;
import com.sun.xml.internal.rngom.digested.DListPattern;
import com.sun.xml.internal.rngom.digested.DMixedPattern;
import com.sun.xml.internal.rngom.digested.DNotAllowedPattern;
import com.sun.xml.internal.rngom.digested.DOneOrMorePattern;
import com.sun.xml.internal.rngom.digested.DOptionalPattern;
import com.sun.xml.internal.rngom.digested.DPattern;
import com.sun.xml.internal.rngom.digested.DTextPattern;
import com.sun.xml.internal.rngom.digested.DUnaryPattern;
import com.sun.xml.internal.rngom.digested.DValuePattern;
import com.sun.xml.internal.rngom.digested.DZeroOrMorePattern;
import com.sun.xml.internal.rngom.digested.DataPatternBuilderImpl;
import com.sun.xml.internal.rngom.digested.ElementAnnotationBuilderImpl;
import com.sun.xml.internal.rngom.digested.ElementWrapper;
import com.sun.xml.internal.rngom.digested.GrammarBuilderImpl;
import com.sun.xml.internal.rngom.nc.NameClass;
import com.sun.xml.internal.rngom.nc.NameClassBuilderImpl;
import com.sun.xml.internal.rngom.parse.Context;
import com.sun.xml.internal.rngom.parse.IllegalSchemaException;
import com.sun.xml.internal.rngom.parse.Parseable;
import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;

public class DSchemaBuilderImpl
implements SchemaBuilder<NameClass, DPattern, ElementWrapper, LocatorImpl, Annotation, CommentListImpl> {
    private final NameClassBuilder ncb = new NameClassBuilderImpl();
    private final Document dom;

    public DSchemaBuilderImpl() {
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);
            this.dom = dbf.newDocumentBuilder().newDocument();
        } catch (ParserConfigurationException e) {
            throw new InternalError(e.getMessage());
        }
    }

    @Override
    public NameClassBuilder getNameClassBuilder() throws BuildException {
        return this.ncb;
    }

    static DPattern wrap(DPattern p, LocatorImpl loc, Annotation anno) {
        p.location = loc;
        if (anno != null) {
            p.annotation = anno.getResult();
        }
        return p;
    }

    static DContainerPattern addAll(DContainerPattern parent, List<DPattern> children) {
        for (DPattern c : children) {
            parent.add(c);
        }
        return parent;
    }

    static DUnaryPattern addBody(DUnaryPattern parent, ParsedPattern _body, LocatorImpl loc) {
        parent.setChild((DPattern)_body);
        return parent;
    }

    @Override
    public DPattern makeChoice(List<DPattern> patterns, LocatorImpl loc, Annotation anno) throws BuildException {
        return DSchemaBuilderImpl.wrap(DSchemaBuilderImpl.addAll(new DChoicePattern(), patterns), loc, anno);
    }

    @Override
    public DPattern makeInterleave(List<DPattern> patterns, LocatorImpl loc, Annotation anno) throws BuildException {
        return DSchemaBuilderImpl.wrap(DSchemaBuilderImpl.addAll(new DInterleavePattern(), patterns), loc, anno);
    }

    @Override
    public DPattern makeGroup(List<DPattern> patterns, LocatorImpl loc, Annotation anno) throws BuildException {
        return DSchemaBuilderImpl.wrap(DSchemaBuilderImpl.addAll(new DGroupPattern(), patterns), loc, anno);
    }

    @Override
    public DPattern makeOneOrMore(DPattern p, LocatorImpl loc, Annotation anno) throws BuildException {
        return DSchemaBuilderImpl.wrap(DSchemaBuilderImpl.addBody(new DOneOrMorePattern(), p, loc), loc, anno);
    }

    @Override
    public DPattern makeZeroOrMore(DPattern p, LocatorImpl loc, Annotation anno) throws BuildException {
        return DSchemaBuilderImpl.wrap(DSchemaBuilderImpl.addBody(new DZeroOrMorePattern(), p, loc), loc, anno);
    }

    @Override
    public DPattern makeOptional(DPattern p, LocatorImpl loc, Annotation anno) throws BuildException {
        return DSchemaBuilderImpl.wrap(DSchemaBuilderImpl.addBody(new DOptionalPattern(), p, loc), loc, anno);
    }

    @Override
    public DPattern makeList(DPattern p, LocatorImpl loc, Annotation anno) throws BuildException {
        return DSchemaBuilderImpl.wrap(DSchemaBuilderImpl.addBody(new DListPattern(), p, loc), loc, anno);
    }

    @Override
    public DPattern makeMixed(DPattern p, LocatorImpl loc, Annotation anno) throws BuildException {
        return DSchemaBuilderImpl.wrap(DSchemaBuilderImpl.addBody(new DMixedPattern(), p, loc), loc, anno);
    }

    @Override
    public DPattern makeEmpty(LocatorImpl loc, Annotation anno) {
        return DSchemaBuilderImpl.wrap(new DEmptyPattern(), loc, anno);
    }

    @Override
    public DPattern makeNotAllowed(LocatorImpl loc, Annotation anno) {
        return DSchemaBuilderImpl.wrap(new DNotAllowedPattern(), loc, anno);
    }

    @Override
    public DPattern makeText(LocatorImpl loc, Annotation anno) {
        return DSchemaBuilderImpl.wrap(new DTextPattern(), loc, anno);
    }

    @Override
    public DPattern makeAttribute(NameClass nc, DPattern p, LocatorImpl loc, Annotation anno) throws BuildException {
        return DSchemaBuilderImpl.wrap(DSchemaBuilderImpl.addBody(new DAttributePattern(nc), p, loc), loc, anno);
    }

    @Override
    public DPattern makeElement(NameClass nc, DPattern p, LocatorImpl loc, Annotation anno) throws BuildException {
        return DSchemaBuilderImpl.wrap(DSchemaBuilderImpl.addBody(new DElementPattern(nc), p, loc), loc, anno);
    }

    @Override
    public DataPatternBuilder makeDataPatternBuilder(String datatypeLibrary, String type, LocatorImpl loc) throws BuildException {
        return new DataPatternBuilderImpl(datatypeLibrary, type, loc);
    }

    @Override
    public DPattern makeValue(String datatypeLibrary, String type, String value, Context c, String ns, LocatorImpl loc, Annotation anno) throws BuildException {
        return DSchemaBuilderImpl.wrap(new DValuePattern(datatypeLibrary, type, value, c.copy(), ns), loc, anno);
    }

    @Override
    public Grammar makeGrammar(Scope parent) {
        return new GrammarBuilderImpl(new DGrammarPattern(), parent, this);
    }

    @Override
    public DPattern annotate(DPattern p, Annotation anno) throws BuildException {
        return p;
    }

    @Override
    public DPattern annotateAfter(DPattern p, ElementWrapper e) throws BuildException {
        return p;
    }

    @Override
    public DPattern commentAfter(DPattern p, CommentListImpl comments) throws BuildException {
        return p;
    }

    @Override
    public DPattern makeExternalRef(Parseable current, String uri, String ns, Scope<DPattern, ElementWrapper, LocatorImpl, Annotation, CommentListImpl> scope, LocatorImpl loc, Annotation anno) throws BuildException, IllegalSchemaException {
        return null;
    }

    @Override
    public LocatorImpl makeLocation(String systemId, int lineNumber, int columnNumber) {
        return new LocatorImpl(systemId, lineNumber, columnNumber);
    }

    @Override
    public Annotation makeAnnotations(CommentListImpl comments, Context context) {
        return new Annotation();
    }

    @Override
    public ElementAnnotationBuilder makeElementAnnotationBuilder(String ns, String localName, String prefix, LocatorImpl loc, CommentListImpl comments, Context context) {
        String qname2 = prefix == null ? localName : prefix + ':' + localName;
        return new ElementAnnotationBuilderImpl(this.dom.createElementNS(ns, qname2));
    }

    @Override
    public CommentListImpl makeCommentList() {
        return null;
    }

    @Override
    public DPattern makeErrorPattern() {
        return new DNotAllowedPattern();
    }

    @Override
    public boolean usesComments() {
        return false;
    }

    @Override
    public DPattern expandPattern(DPattern p) throws BuildException, IllegalSchemaException {
        return p;
    }
}

