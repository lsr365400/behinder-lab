/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.ast.builder.Annotations;
import com.sun.xml.internal.rngom.ast.builder.BuildException;
import com.sun.xml.internal.rngom.ast.builder.CommentList;
import com.sun.xml.internal.rngom.ast.builder.Div;
import com.sun.xml.internal.rngom.ast.builder.Grammar;
import com.sun.xml.internal.rngom.ast.builder.GrammarSection;
import com.sun.xml.internal.rngom.ast.builder.Include;
import com.sun.xml.internal.rngom.ast.builder.Scope;
import com.sun.xml.internal.rngom.ast.om.Location;
import com.sun.xml.internal.rngom.ast.om.ParsedElementAnnotation;
import com.sun.xml.internal.rngom.ast.om.ParsedPattern;
import com.sun.xml.internal.rngom.ast.util.LocatorImpl;
import com.sun.xml.internal.rngom.digested.Annotation;
import com.sun.xml.internal.rngom.digested.DAnnotation;
import com.sun.xml.internal.rngom.digested.DDefine;
import com.sun.xml.internal.rngom.digested.DGrammarPattern;
import com.sun.xml.internal.rngom.digested.DPattern;
import com.sun.xml.internal.rngom.digested.DRefPattern;
import com.sun.xml.internal.rngom.digested.DSchemaBuilderImpl;
import com.sun.xml.internal.rngom.digested.ElementWrapper;
import com.sun.xml.internal.rngom.digested.IncludeImpl;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;

class GrammarBuilderImpl
implements Grammar,
Div {
    protected final DGrammarPattern grammar;
    protected final Scope parent;
    protected final DSchemaBuilderImpl sb;
    private List<Element> additionalElementAnnotations;

    public GrammarBuilderImpl(DGrammarPattern p, Scope parent, DSchemaBuilderImpl sb) {
        this.grammar = p;
        this.parent = parent;
        this.sb = sb;
    }

    public ParsedPattern endGrammar(Location loc, Annotations anno) throws BuildException {
        if (anno != null && this.grammar.annotation != null) {
            this.grammar.annotation.contents.addAll(((Annotation)anno).getResult().contents);
        }
        return this.grammar;
    }

    public void endDiv(Location loc, Annotations anno) throws BuildException {
    }

    @Override
    public void define(String name, GrammarSection.Combine combine, ParsedPattern pattern, Location loc, Annotations anno) throws BuildException {
        if (name == "\u0000#start\u0000") {
            this.grammar.start = (DPattern)pattern;
        } else {
            DDefine d = this.grammar.getOrAdd(name);
            d.setPattern((DPattern)pattern);
            if (anno != null) {
                d.annotation = ((Annotation)anno).getResult();
            }
        }
    }

    @Override
    public void topLevelAnnotation(ParsedElementAnnotation ea) throws BuildException {
        if (this.additionalElementAnnotations == null) {
            this.additionalElementAnnotations = new ArrayList<Element>();
        }
        this.additionalElementAnnotations.add(((ElementWrapper)ea).element);
        if (this.grammar.annotation == null) {
            this.grammar.annotation = new DAnnotation();
        }
        this.grammar.annotation.contents.addAll(this.additionalElementAnnotations);
    }

    @Override
    public void topLevelComment(CommentList comments) throws BuildException {
    }

    @Override
    public Div makeDiv() {
        return this;
    }

    @Override
    public Include makeInclude() {
        return new IncludeImpl(this.grammar, this.parent, this.sb);
    }

    @Override
    public ParsedPattern makeParentRef(String name, Location loc, Annotations anno) throws BuildException {
        return this.parent.makeRef(name, loc, anno);
    }

    @Override
    public ParsedPattern makeRef(String name, Location loc, Annotations anno) throws BuildException {
        return DSchemaBuilderImpl.wrap(new DRefPattern(this.grammar.getOrAdd(name)), (LocatorImpl)loc, (Annotation)anno);
    }
}

