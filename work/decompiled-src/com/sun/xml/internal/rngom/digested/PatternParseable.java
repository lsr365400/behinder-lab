/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.digested;

import com.sun.xml.internal.rngom.ast.builder.Annotations;
import com.sun.xml.internal.rngom.ast.builder.BuildException;
import com.sun.xml.internal.rngom.ast.builder.IncludedGrammar;
import com.sun.xml.internal.rngom.ast.builder.SchemaBuilder;
import com.sun.xml.internal.rngom.ast.builder.Scope;
import com.sun.xml.internal.rngom.ast.om.Location;
import com.sun.xml.internal.rngom.ast.om.ParsedNameClass;
import com.sun.xml.internal.rngom.ast.om.ParsedPattern;
import com.sun.xml.internal.rngom.digested.DAttributePattern;
import com.sun.xml.internal.rngom.digested.DChoicePattern;
import com.sun.xml.internal.rngom.digested.DDataPattern;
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
import com.sun.xml.internal.rngom.digested.DPatternVisitor;
import com.sun.xml.internal.rngom.digested.DRefPattern;
import com.sun.xml.internal.rngom.digested.DTextPattern;
import com.sun.xml.internal.rngom.digested.DValuePattern;
import com.sun.xml.internal.rngom.digested.DZeroOrMorePattern;
import com.sun.xml.internal.rngom.nc.NameClass;
import com.sun.xml.internal.rngom.parse.Parseable;
import java.util.ArrayList;
import org.xml.sax.Locator;

final class PatternParseable
implements Parseable {
    private final DPattern pattern;

    public PatternParseable(DPattern p) {
        this.pattern = p;
    }

    public ParsedPattern parse(SchemaBuilder sb) throws BuildException {
        return this.pattern.accept(new Parser(sb));
    }

    public ParsedPattern parseInclude(String uri, SchemaBuilder f, IncludedGrammar g, String inheritedNs) throws BuildException {
        throw new UnsupportedOperationException();
    }

    public ParsedPattern parseExternal(String uri, SchemaBuilder f, Scope s, String inheritedNs) throws BuildException {
        throw new UnsupportedOperationException();
    }

    private static class Parser
    implements DPatternVisitor<ParsedPattern> {
        private final SchemaBuilder sb;

        public Parser(SchemaBuilder sb) {
            this.sb = sb;
        }

        private Annotations parseAnnotation(DPattern p) {
            return null;
        }

        private Location parseLocation(DPattern p) {
            Locator l = p.getLocation();
            return this.sb.makeLocation(l.getSystemId(), l.getLineNumber(), l.getColumnNumber());
        }

        private ParsedNameClass parseNameClass(NameClass name) {
            return name;
        }

        @Override
        public ParsedPattern onAttribute(DAttributePattern p) {
            return this.sb.makeAttribute(this.parseNameClass(p.getName()), p.getChild().accept(this), this.parseLocation(p), this.parseAnnotation(p));
        }

        @Override
        public ParsedPattern onChoice(DChoicePattern p) {
            ArrayList<ParsedPattern> kids = new ArrayList<ParsedPattern>();
            DPattern c = p.firstChild();
            while (c != null) {
                kids.add(c.accept(this));
                c = c.next;
            }
            return this.sb.makeChoice(kids, this.parseLocation(p), null);
        }

        @Override
        public ParsedPattern onData(DDataPattern p) {
            return null;
        }

        @Override
        public ParsedPattern onElement(DElementPattern p) {
            return this.sb.makeElement(this.parseNameClass(p.getName()), p.getChild().accept(this), this.parseLocation(p), this.parseAnnotation(p));
        }

        @Override
        public ParsedPattern onEmpty(DEmptyPattern p) {
            return this.sb.makeEmpty(this.parseLocation(p), this.parseAnnotation(p));
        }

        @Override
        public ParsedPattern onGrammar(DGrammarPattern p) {
            return null;
        }

        @Override
        public ParsedPattern onGroup(DGroupPattern p) {
            ArrayList<ParsedPattern> kids = new ArrayList<ParsedPattern>();
            DPattern c = p.firstChild();
            while (c != null) {
                kids.add(c.accept(this));
                c = c.next;
            }
            return this.sb.makeGroup(kids, this.parseLocation(p), null);
        }

        @Override
        public ParsedPattern onInterleave(DInterleavePattern p) {
            ArrayList<ParsedPattern> kids = new ArrayList<ParsedPattern>();
            DPattern c = p.firstChild();
            while (c != null) {
                kids.add(c.accept(this));
                c = c.next;
            }
            return this.sb.makeInterleave(kids, this.parseLocation(p), null);
        }

        @Override
        public ParsedPattern onList(DListPattern p) {
            return this.sb.makeList(p.getChild().accept(this), this.parseLocation(p), this.parseAnnotation(p));
        }

        @Override
        public ParsedPattern onMixed(DMixedPattern p) {
            return this.sb.makeMixed(p.getChild().accept(this), this.parseLocation(p), this.parseAnnotation(p));
        }

        @Override
        public ParsedPattern onNotAllowed(DNotAllowedPattern p) {
            return this.sb.makeNotAllowed(this.parseLocation(p), this.parseAnnotation(p));
        }

        @Override
        public ParsedPattern onOneOrMore(DOneOrMorePattern p) {
            return this.sb.makeOneOrMore(p.getChild().accept(this), this.parseLocation(p), this.parseAnnotation(p));
        }

        @Override
        public ParsedPattern onOptional(DOptionalPattern p) {
            return this.sb.makeOptional(p.getChild().accept(this), this.parseLocation(p), this.parseAnnotation(p));
        }

        @Override
        public ParsedPattern onRef(DRefPattern p) {
            return null;
        }

        @Override
        public ParsedPattern onText(DTextPattern p) {
            return this.sb.makeText(this.parseLocation(p), this.parseAnnotation(p));
        }

        @Override
        public ParsedPattern onValue(DValuePattern p) {
            return this.sb.makeValue(p.getDatatypeLibrary(), p.getType(), p.getValue(), p.getContext(), p.getNs(), this.parseLocation(p), this.parseAnnotation(p));
        }

        @Override
        public ParsedPattern onZeroOrMore(DZeroOrMorePattern p) {
            return this.sb.makeZeroOrMore(p.getChild().accept(this), this.parseLocation(p), this.parseAnnotation(p));
        }
    }
}

