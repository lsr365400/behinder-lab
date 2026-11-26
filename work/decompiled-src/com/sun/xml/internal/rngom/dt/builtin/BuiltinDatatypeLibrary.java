/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.dt.builtin;

import com.sun.xml.internal.rngom.dt.builtin.BuiltinDatatypeBuilder;
import org.relaxng.datatype.Datatype;
import org.relaxng.datatype.DatatypeBuilder;
import org.relaxng.datatype.DatatypeException;
import org.relaxng.datatype.DatatypeLibrary;
import org.relaxng.datatype.DatatypeLibraryFactory;

public class BuiltinDatatypeLibrary
implements DatatypeLibrary {
    private final DatatypeLibraryFactory factory;
    private DatatypeLibrary xsdDatatypeLibrary = null;

    BuiltinDatatypeLibrary(DatatypeLibraryFactory factory2) {
        this.factory = factory2;
    }

    @Override
    public DatatypeBuilder createDatatypeBuilder(String type) throws DatatypeException {
        this.xsdDatatypeLibrary = this.factory.createDatatypeLibrary("http://www.w3.org/2001/XMLSchema-datatypes");
        if (this.xsdDatatypeLibrary == null) {
            throw new DatatypeException();
        }
        if (type.equals("string") || type.equals("token")) {
            return new BuiltinDatatypeBuilder(this.xsdDatatypeLibrary.createDatatype(type));
        }
        throw new DatatypeException();
    }

    @Override
    public Datatype createDatatype(String type) throws DatatypeException {
        return this.createDatatypeBuilder(type).createDatatype();
    }
}

