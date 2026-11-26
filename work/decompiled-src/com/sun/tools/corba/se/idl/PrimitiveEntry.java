/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.PrimitiveGen;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.Util;
import java.io.PrintWriter;
import java.util.Hashtable;

public class PrimitiveEntry
extends SymtabEntry {
    static PrimitiveGen primitiveGen;

    protected PrimitiveEntry() {
        this.repositoryID(Util.emptyID);
    }

    protected PrimitiveEntry(String string) {
        this.name(string);
        this.module("");
        this.repositoryID(Util.emptyID);
    }

    protected PrimitiveEntry(PrimitiveEntry primitiveEntry) {
        super(primitiveEntry);
    }

    @Override
    public Object clone() {
        return new PrimitiveEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        primitiveGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return primitiveGen;
    }
}

