/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.NativeGen;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.Util;
import java.io.PrintWriter;
import java.util.Hashtable;

public class NativeEntry
extends SymtabEntry {
    static NativeGen nativeGen;

    protected NativeEntry() {
        this.repositoryID(Util.emptyID);
    }

    protected NativeEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        super(symtabEntry, iDLID);
        if (this.module().equals("")) {
            this.module(this.name());
        } else if (!this.name().equals("")) {
            this.module(this.module() + "/" + this.name());
        }
    }

    protected NativeEntry(NativeEntry nativeEntry) {
        super(nativeEntry);
    }

    @Override
    public Object clone() {
        return new NativeEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        nativeGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return nativeGen;
    }
}

