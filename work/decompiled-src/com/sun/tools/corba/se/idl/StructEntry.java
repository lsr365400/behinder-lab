/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.StructGen;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.TypedefEntry;
import java.io.PrintWriter;
import java.util.Hashtable;
import java.util.Vector;

public class StructEntry
extends SymtabEntry {
    private Vector _members = new Vector();
    private Vector _contained = new Vector();
    static StructGen structGen;

    protected StructEntry() {
    }

    protected StructEntry(StructEntry structEntry) {
        super(structEntry);
        if (!this.name().equals("")) {
            this.module(this.module() + this.name());
            this.name("");
        }
        this._members = (Vector)structEntry._members.clone();
        this._contained = (Vector)structEntry._contained.clone();
    }

    protected StructEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        super(symtabEntry, iDLID);
        if (this.module().equals("")) {
            this.module(this.name());
        } else if (!this.name().equals("")) {
            this.module(this.module() + "/" + this.name());
        }
    }

    @Override
    public Object clone() {
        return new StructEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        structGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return structGen;
    }

    public void addMember(TypedefEntry typedefEntry) {
        this._members.addElement(typedefEntry);
    }

    public Vector members() {
        return this._members;
    }

    public void addContained(SymtabEntry symtabEntry) {
        this._contained.addElement(symtabEntry);
    }

    public Vector contained() {
        return this._contained;
    }
}

