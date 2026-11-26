/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.ForwardGen;
import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.InterfaceEntry;
import com.sun.tools.corba.se.idl.InterfaceType;
import com.sun.tools.corba.se.idl.Parser;
import com.sun.tools.corba.se.idl.SymtabEntry;
import java.io.PrintWriter;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;

public class ForwardEntry
extends SymtabEntry
implements InterfaceType {
    static ForwardGen forwardGen;
    Vector derivers = new Vector();
    Vector types = new Vector();
    private int _type = 0;

    protected ForwardEntry() {
    }

    protected ForwardEntry(ForwardEntry forwardEntry) {
        super(forwardEntry);
    }

    protected ForwardEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        super(symtabEntry, iDLID);
        if (this.module().equals("")) {
            this.module(this.name());
        } else if (!this.name().equals("")) {
            this.module(this.module() + "/" + this.name());
        }
    }

    @Override
    public Object clone() {
        return new ForwardEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        forwardGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return forwardGen;
    }

    static boolean replaceForwardDecl(InterfaceEntry interfaceEntry) {
        boolean bl = true;
        try {
            ForwardEntry forwardEntry = (ForwardEntry)Parser.symbolTable.get(interfaceEntry.fullName());
            if (forwardEntry != null) {
                bl = interfaceEntry.getInterfaceType() == forwardEntry.getInterfaceType();
                forwardEntry.type(interfaceEntry);
                interfaceEntry.forwardedDerivers = forwardEntry.derivers;
                Enumeration enumeration = forwardEntry.derivers.elements();
                while (enumeration.hasMoreElements()) {
                    ((InterfaceEntry)enumeration.nextElement()).replaceForwardDecl(forwardEntry, interfaceEntry);
                }
                enumeration = forwardEntry.types.elements();
                while (enumeration.hasMoreElements()) {
                    ((SymtabEntry)enumeration.nextElement()).type(interfaceEntry);
                }
            }
        } catch (Exception exception) {
            // empty catch block
        }
        return bl;
    }

    @Override
    public int getInterfaceType() {
        return this._type;
    }

    @Override
    public void setInterfaceType(int n) {
        this._type = n;
    }
}

