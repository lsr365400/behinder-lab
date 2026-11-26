/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.som.cff;

import java.io.DataInputStream;
import java.io.InputStream;

class NamedDataInputStream
extends DataInputStream {
    public String fullyQualifiedFileName;
    public boolean inZipFile;

    protected NamedDataInputStream(InputStream inputStream2, String string, boolean bl) {
        super(inputStream2);
        this.fullyQualifiedFileName = string;
        this.inZipFile = bl;
    }
}

