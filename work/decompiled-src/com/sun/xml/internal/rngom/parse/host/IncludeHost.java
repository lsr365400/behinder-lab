/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.parse.host;

import com.sun.xml.internal.rngom.ast.builder.Annotations;
import com.sun.xml.internal.rngom.ast.builder.BuildException;
import com.sun.xml.internal.rngom.ast.builder.Include;
import com.sun.xml.internal.rngom.ast.om.Location;
import com.sun.xml.internal.rngom.parse.IllegalSchemaException;
import com.sun.xml.internal.rngom.parse.Parseable;
import com.sun.xml.internal.rngom.parse.host.AnnotationsHost;
import com.sun.xml.internal.rngom.parse.host.GrammarSectionHost;
import com.sun.xml.internal.rngom.parse.host.LocationHost;

public class IncludeHost
extends GrammarSectionHost
implements Include {
    private final Include lhs;
    private final Include rhs;

    IncludeHost(Include lhs, Include rhs) {
        super(lhs, rhs);
        this.lhs = lhs;
        this.rhs = rhs;
    }

    public void endInclude(Parseable current, String uri, String ns, Location _loc, Annotations _anno) throws BuildException, IllegalSchemaException {
        LocationHost loc = this.cast(_loc);
        AnnotationsHost anno = this.cast(_anno);
        this.lhs.endInclude(current, uri, ns, loc.lhs, anno.lhs);
        this.rhs.endInclude(current, uri, ns, loc.rhs, anno.rhs);
    }
}

