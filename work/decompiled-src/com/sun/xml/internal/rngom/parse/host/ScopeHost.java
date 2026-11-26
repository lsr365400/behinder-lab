/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.parse.host;

import com.sun.xml.internal.rngom.ast.builder.Annotations;
import com.sun.xml.internal.rngom.ast.builder.BuildException;
import com.sun.xml.internal.rngom.ast.builder.Scope;
import com.sun.xml.internal.rngom.ast.om.Location;
import com.sun.xml.internal.rngom.ast.om.ParsedPattern;
import com.sun.xml.internal.rngom.parse.host.AnnotationsHost;
import com.sun.xml.internal.rngom.parse.host.GrammarSectionHost;
import com.sun.xml.internal.rngom.parse.host.LocationHost;
import com.sun.xml.internal.rngom.parse.host.ParsedPatternHost;

public class ScopeHost
extends GrammarSectionHost
implements Scope {
    protected final Scope lhs;
    protected final Scope rhs;

    protected ScopeHost(Scope lhs, Scope rhs) {
        super(lhs, rhs);
        this.lhs = lhs;
        this.rhs = rhs;
    }

    public ParsedPattern makeParentRef(String name, Location _loc, Annotations _anno) throws BuildException {
        LocationHost loc = this.cast(_loc);
        AnnotationsHost anno = this.cast(_anno);
        return new ParsedPatternHost((ParsedPattern)this.lhs.makeParentRef(name, loc.lhs, anno.lhs), (ParsedPattern)this.rhs.makeParentRef(name, loc.rhs, anno.rhs));
    }

    public ParsedPattern makeRef(String name, Location _loc, Annotations _anno) throws BuildException {
        LocationHost loc = this.cast(_loc);
        AnnotationsHost anno = this.cast(_anno);
        return new ParsedPatternHost((ParsedPattern)this.lhs.makeRef(name, loc.lhs, anno.lhs), (ParsedPattern)this.rhs.makeRef(name, loc.rhs, anno.rhs));
    }
}

