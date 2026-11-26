/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.ExceptionGen;
import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.StructEntry;
import com.sun.tools.corba.se.idl.SymtabEntry;
import java.io.PrintWriter;
import java.util.Hashtable;

public class ExceptionEntry
extends StructEntry {
    static ExceptionGen exceptionGen;

    protected ExceptionEntry() {
    }

    protected ExceptionEntry(ExceptionEntry exceptionEntry) {
        super(exceptionEntry);
    }

    protected ExceptionEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        super(symtabEntry, iDLID);
    }

    @Override
    public Object clone() {
        return new ExceptionEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        exceptionGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return exceptionGen;
    }
}

