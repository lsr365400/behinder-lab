/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.dt.builtin;

import org.relaxng.datatype.Datatype;
import org.relaxng.datatype.DatatypeBuilder;
import org.relaxng.datatype.DatatypeException;
import org.relaxng.datatype.DatatypeLibrary;
import org.relaxng.datatype.DatatypeLibraryFactory;

class CompatibilityDatatypeLibrary
implements DatatypeLibrary {
    private final DatatypeLibraryFactory factory;
    private DatatypeLibrary xsdDatatypeLibrary = null;

    CompatibilityDatatypeLibrary(DatatypeLibraryFactory factory2) {
        this.factory = factory2;
    }

    @Override
    public DatatypeBuilder createDatatypeBuilder(String type) throws DatatypeException {
        if (type.equals("ID") || type.equals("IDREF") || type.equals("IDREFS")) {
            if (this.xsdDatatypeLibrary == null) {
                this.xsdDatatypeLibrary = this.factory.createDatatypeLibrary("http://www.w3.org/2001/XMLSchema-datatypes");
                if (this.xsdDatatypeLibrary == null) {
                    throw new DatatypeException();
                }
            }
            return this.xsdDatatypeLibrary.createDatatypeBuilder(type);
        }
        throw new DatatypeException();
    }

    @Override
    public Datatype createDatatype(String type) throws DatatypeException {
        return this.createDatatypeBuilder(type).createDatatype();
    }
}

