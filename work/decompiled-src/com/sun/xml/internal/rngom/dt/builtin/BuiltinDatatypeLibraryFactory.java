/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.rngom.dt.builtin;

import com.sun.xml.internal.rngom.dt.builtin.BuiltinDatatypeLibrary;
import com.sun.xml.internal.rngom.dt.builtin.CompatibilityDatatypeLibrary;
import org.relaxng.datatype.DatatypeLibrary;
import org.relaxng.datatype.DatatypeLibraryFactory;

public class BuiltinDatatypeLibraryFactory
implements DatatypeLibraryFactory {
    private final DatatypeLibrary builtinDatatypeLibrary;
    private final DatatypeLibrary compatibilityDatatypeLibrary;
    private final DatatypeLibraryFactory core;

    public BuiltinDatatypeLibraryFactory(DatatypeLibraryFactory coreFactory) {
        this.builtinDatatypeLibrary = new BuiltinDatatypeLibrary(coreFactory);
        this.compatibilityDatatypeLibrary = new CompatibilityDatatypeLibrary(coreFactory);
        this.core = coreFactory;
    }

    @Override
    public DatatypeLibrary createDatatypeLibrary(String uri) {
        if (uri.equals("")) {
            return this.builtinDatatypeLibrary;
        }
        if (uri.equals("http://relaxng.org/ns/compatibility/datatypes/1.0")) {
            return this.compatibilityDatatypeLibrary;
        }
        return this.core.createDatatypeLibrary(uri);
    }
}

