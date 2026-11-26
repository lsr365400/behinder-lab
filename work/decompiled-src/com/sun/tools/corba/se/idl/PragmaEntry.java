/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.PragmaGen;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.Util;
import java.io.PrintWriter;
import java.util.Hashtable;

public class PragmaEntry
extends SymtabEntry {
    static PragmaGen pragmaGen;
    private String _data = null;

    protected PragmaEntry() {
        this.repositoryID(Util.emptyID);
    }

    protected PragmaEntry(SymtabEntry symtabEntry) {
        super(symtabEntry, new IDLID());
        this.module(symtabEntry.name());
        this.name("");
    }

    protected PragmaEntry(PragmaEntry pragmaEntry) {
        super(pragmaEntry);
    }

    @Override
    public Object clone() {
        return new PragmaEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        pragmaGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return pragmaGen;
    }

    public String data() {
        return this._data;
    }

    public void data(String string) {
        this._data = string;
    }
}

