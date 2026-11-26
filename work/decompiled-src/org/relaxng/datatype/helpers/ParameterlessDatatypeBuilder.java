/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package org.relaxng.datatype.helpers;

import org.relaxng.datatype.Datatype;
import org.relaxng.datatype.DatatypeBuilder;
import org.relaxng.datatype.DatatypeException;
import org.relaxng.datatype.ValidationContext;

public final class ParameterlessDatatypeBuilder
implements DatatypeBuilder {
    private final Datatype baseType;

    public ParameterlessDatatypeBuilder(Datatype baseType) {
        this.baseType = baseType;
    }

    @Override
    public void addParameter(String name, String strValue, ValidationContext context) throws DatatypeException {
        throw new DatatypeException();
    }

    @Override
    public Datatype createDatatype() throws DatatypeException {
        return this.baseType;
    }
}

