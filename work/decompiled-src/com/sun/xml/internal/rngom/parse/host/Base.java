/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.parse.host;

import com.sun.xml.internal.rngom.ast.builder.Annotations;
import com.sun.xml.internal.rngom.ast.om.Location;
import com.sun.xml.internal.rngom.parse.host.AnnotationsHost;
import com.sun.xml.internal.rngom.parse.host.LocationHost;

public class Base {
    private static final AnnotationsHost nullAnnotations = new AnnotationsHost(null, null);
    private static final LocationHost nullLocation = new LocationHost(null, null);

    protected AnnotationsHost cast(Annotations ann) {
        if (ann == null) {
            return nullAnnotations;
        }
        return (AnnotationsHost)ann;
    }

    protected LocationHost cast(Location loc) {
        if (loc == null) {
            return nullLocation;
        }
        return (LocationHost)loc;
    }
}

