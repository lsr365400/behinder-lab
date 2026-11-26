/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package org.relaxng.datatype;

import org.relaxng.datatype.Datatype;
import org.relaxng.datatype.DatatypeBuilder;
import org.relaxng.datatype.DatatypeException;

public interface DatatypeLibrary {
    public DatatypeBuilder createDatatypeBuilder(String var1) throws DatatypeException;

    public Datatype createDatatype(String var1) throws DatatypeException;
}

