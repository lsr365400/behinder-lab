/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.EnumGen;
import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.SymtabEntry;
import java.io.PrintWriter;
import java.util.Hashtable;
import java.util.Vector;

public class EnumEntry
extends SymtabEntry {
    static EnumGen enumGen;
    private Vector _elements = new Vector();

    protected EnumEntry() {
    }

    protected EnumEntry(EnumEntry enumEntry) {
        super(enumEntry);
        this._elements = (Vector)enumEntry._elements.clone();
    }

    protected EnumEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        super(symtabEntry, iDLID);
        if (this.module().equals("")) {
            this.module(this.name());
        } else if (!this.name().equals("")) {
            this.module(this.module() + "/" + this.name());
        }
    }

    @Override
    public Object clone() {
        return new EnumEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        enumGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return enumGen;
    }

    public void addElement(String string) {
        this._elements.addElement(string);
    }

    public Vector elements() {
        return this._elements;
    }
}

