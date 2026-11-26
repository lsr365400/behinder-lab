/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.ForwardEntry;
import com.sun.tools.corba.se.idl.ForwardValueGen;
import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.SymtabEntry;
import java.io.PrintWriter;
import java.util.Hashtable;

public class ForwardValueEntry
extends ForwardEntry {
    static ForwardValueGen forwardValueGen;

    protected ForwardValueEntry() {
    }

    protected ForwardValueEntry(ForwardValueEntry forwardValueEntry) {
        super(forwardValueEntry);
    }

    protected ForwardValueEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        super(symtabEntry, iDLID);
    }

    @Override
    public Object clone() {
        return new ForwardValueEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        forwardValueGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return forwardValueGen;
    }
}

