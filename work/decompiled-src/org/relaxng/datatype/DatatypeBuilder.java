/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package org.relaxng.datatype;

import org.relaxng.datatype.Datatype;
import org.relaxng.datatype.DatatypeException;
import org.relaxng.datatype.ValidationContext;

public interface DatatypeBuilder {
    public void addParameter(String var1, String var2, ValidationContext var3) throws DatatypeException;

    public Datatype createDatatype() throws DatatypeException;
}

