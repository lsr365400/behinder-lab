/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.parse.host;

import com.sun.xml.internal.rngom.ast.builder.Annotations;
import com.sun.xml.internal.rngom.ast.builder.BuildException;
import com.sun.xml.internal.rngom.ast.builder.Grammar;
import com.sun.xml.internal.rngom.ast.om.Location;
import com.sun.xml.internal.rngom.ast.om.ParsedPattern;
import com.sun.xml.internal.rngom.parse.host.AnnotationsHost;
import com.sun.xml.internal.rngom.parse.host.LocationHost;
import com.sun.xml.internal.rngom.parse.host.ParsedPatternHost;
import com.sun.xml.internal.rngom.parse.host.ScopeHost;

public class GrammarHost
extends ScopeHost
implements Grammar {
    final Grammar lhs;
    final Grammar rhs;

    public GrammarHost(Grammar lhs, Grammar rhs) {
        super(lhs, rhs);
        this.lhs = lhs;
        this.rhs = rhs;
    }

    public ParsedPattern endGrammar(Location _loc, Annotations _anno) throws BuildException {
        LocationHost loc = this.cast(_loc);
        AnnotationsHost anno = this.cast(_anno);
        return new ParsedPatternHost((ParsedPattern)this.lhs.endGrammar(loc.lhs, anno.lhs), (ParsedPattern)this.rhs.endGrammar(loc.rhs, anno.rhs));
    }
}

