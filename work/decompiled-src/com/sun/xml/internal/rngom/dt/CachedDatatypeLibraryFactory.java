/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.dt;

import org.relaxng.datatype.DatatypeLibrary;
import org.relaxng.datatype.DatatypeLibraryFactory;

public class CachedDatatypeLibraryFactory
implements DatatypeLibraryFactory {
    private String lastUri;
    private DatatypeLibrary lastLib;
    private final DatatypeLibraryFactory core;

    public CachedDatatypeLibraryFactory(DatatypeLibraryFactory core) {
        this.core = core;
    }

    @Override
    public DatatypeLibrary createDatatypeLibrary(String namespaceURI) {
        if (this.lastUri == namespaceURI) {
            return this.lastLib;
        }
        this.lastUri = namespaceURI;
        this.lastLib = this.core.createDatatypeLibrary(namespaceURI);
        return this.lastLib;
    }
}

