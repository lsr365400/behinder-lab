/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.ValueBoxGen;
import com.sun.tools.corba.se.idl.ValueEntry;
import java.io.PrintWriter;
import java.util.Hashtable;

public class ValueBoxEntry
extends ValueEntry {
    static ValueBoxGen valueBoxGen;

    protected ValueBoxEntry() {
    }

    protected ValueBoxEntry(ValueBoxEntry valueBoxEntry) {
        super(valueBoxEntry);
    }

    protected ValueBoxEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        super(symtabEntry, iDLID);
    }

    @Override
    public Object clone() {
        return new ValueBoxEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        valueBoxGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return valueBoxGen;
    }
}

