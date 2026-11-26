/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.ModuleGen;
import com.sun.tools.corba.se.idl.SymtabEntry;
import java.io.PrintWriter;
import java.util.Hashtable;
import java.util.Vector;

public class ModuleEntry
extends SymtabEntry {
    private Vector _contained = new Vector();
    static ModuleGen moduleGen;

    protected ModuleEntry() {
    }

    protected ModuleEntry(ModuleEntry moduleEntry) {
        super(moduleEntry);
        this._contained = (Vector)moduleEntry._contained.clone();
    }

    protected ModuleEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        super(symtabEntry, iDLID);
        if (this.module().equals("")) {
            this.module(this.name());
        } else if (!this.name().equals("")) {
            this.module(this.module() + "/" + this.name());
        }
    }

    @Override
    public Object clone() {
        return new ModuleEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        moduleGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return moduleGen;
    }

    public void addContained(SymtabEntry symtabEntry) {
        this._contained.addElement(symtabEntry);
    }

    public Vector contained() {
        return this._contained;
    }
}

