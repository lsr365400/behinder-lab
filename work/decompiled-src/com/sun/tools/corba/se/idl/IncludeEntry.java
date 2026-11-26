/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.IncludeGen;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.Util;
import java.io.PrintWriter;
import java.util.Hashtable;
import java.util.Vector;

public class IncludeEntry
extends SymtabEntry {
    static IncludeGen includeGen;
    private Vector includeList = new Vector();
    private String _absFilename = null;

    protected IncludeEntry() {
        this.repositoryID(Util.emptyID);
    }

    protected IncludeEntry(SymtabEntry symtabEntry) {
        super(symtabEntry, new IDLID());
        this.module(symtabEntry.name());
        this.name("");
    }

    protected IncludeEntry(IncludeEntry includeEntry) {
        super(includeEntry);
    }

    @Override
    public Object clone() {
        return new IncludeEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        includeGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return includeGen;
    }

    public void absFilename(String string) {
        this._absFilename = string;
    }

    public String absFilename() {
        return this._absFilename;
    }

    public void addInclude(IncludeEntry includeEntry) {
        this.includeList.addElement(includeEntry);
    }

    public Vector includes() {
        return this.includeList;
    }
}

