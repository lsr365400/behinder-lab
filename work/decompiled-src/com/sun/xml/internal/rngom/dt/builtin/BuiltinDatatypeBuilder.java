/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.dt.builtin;

import com.sun.xml.internal.rngom.util.Localizer;
import org.relaxng.datatype.Datatype;
import org.relaxng.datatype.DatatypeBuilder;
import org.relaxng.datatype.DatatypeException;
import org.relaxng.datatype.ValidationContext;

class BuiltinDatatypeBuilder
implements DatatypeBuilder {
    private final Datatype dt;
    private static final Localizer localizer = new Localizer(BuiltinDatatypeBuilder.class);

    BuiltinDatatypeBuilder(Datatype dt) {
        this.dt = dt;
    }

    @Override
    public void addParameter(String name, String value, ValidationContext context) throws DatatypeException {
        throw new DatatypeException(localizer.message("builtin_param"));
    }

    @Override
    public Datatype createDatatype() {
        return this.dt;
    }
}

