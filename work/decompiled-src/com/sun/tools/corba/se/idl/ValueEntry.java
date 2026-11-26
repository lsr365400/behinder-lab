/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.ForwardEntry;
import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.InterfaceEntry;
import com.sun.tools.corba.se.idl.InterfaceType;
import com.sun.tools.corba.se.idl.MethodEntry;
import com.sun.tools.corba.se.idl.ParameterEntry;
import com.sun.tools.corba.se.idl.ParseException;
import com.sun.tools.corba.se.idl.Scanner;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.ValueGen;
import java.io.PrintWriter;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;

public class ValueEntry
extends InterfaceEntry {
    private Vector _supportsNames = new Vector();
    private Vector _supports = new Vector();
    private Vector _initializers = new Vector();
    private boolean _custom = false;
    private boolean _isSafe = false;
    static ValueGen valueGen;

    protected ValueEntry() {
    }

    protected ValueEntry(ValueEntry valueEntry) {
        super(valueEntry);
        this._supportsNames = (Vector)valueEntry._supportsNames.clone();
        this._supports = (Vector)valueEntry._supports.clone();
        this._initializers = (Vector)valueEntry._initializers.clone();
        this._custom = valueEntry._custom;
        this._isSafe = valueEntry._isSafe;
    }

    protected ValueEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        super(symtabEntry, iDLID);
    }

    @Override
    public Object clone() {
        return new ValueEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        valueGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return valueGen;
    }

    public void addSupport(SymtabEntry symtabEntry) {
        this._supports.addElement(symtabEntry);
    }

    public Vector supports() {
        return this._supports;
    }

    public void addSupportName(String string) {
        this._supportsNames.addElement(string);
    }

    public Vector supportsNames() {
        return this._supportsNames;
    }

    void derivedFromAddElement(SymtabEntry symtabEntry, boolean bl, Scanner scanner) {
        if (((InterfaceType)((Object)symtabEntry)).getInterfaceType() != 1) {
            if (this.isAbstract()) {
                ParseException.nonAbstractParent2(scanner, this.fullName(), symtabEntry.fullName());
            } else if (this.derivedFrom().size() > 0) {
                ParseException.nonAbstractParent3(scanner, this.fullName(), symtabEntry.fullName());
            }
        }
        if (this.derivedFrom().contains(symtabEntry)) {
            ParseException.alreadyDerived(scanner, symtabEntry.fullName(), this.fullName());
        }
        if (bl) {
            this._isSafe = true;
        }
        this.addDerivedFrom(symtabEntry);
        this.addDerivedFromName(symtabEntry.fullName());
        this.addParentType(symtabEntry, scanner);
    }

    @Override
    void derivedFromAddElement(SymtabEntry symtabEntry, Scanner scanner) {
        this.addSupport(symtabEntry);
        this.addSupportName(symtabEntry.fullName());
        this.addParentType(symtabEntry, scanner);
    }

    @Override
    public boolean replaceForwardDecl(ForwardEntry forwardEntry, InterfaceEntry interfaceEntry) {
        if (super.replaceForwardDecl(forwardEntry, interfaceEntry)) {
            return true;
        }
        int n = this._supports.indexOf(forwardEntry);
        if (n >= 0) {
            this._supports.setElementAt(interfaceEntry, n);
        }
        return n >= 0;
    }

    void initializersAddElement(MethodEntry methodEntry, Scanner scanner) {
        Vector vector = methodEntry.parameters();
        int n = vector.size();
        Enumeration enumeration = this._initializers.elements();
        while (enumeration.hasMoreElements()) {
            int n2;
            Vector vector2 = ((MethodEntry)enumeration.nextElement()).parameters();
            if (n != vector2.size()) continue;
            for (n2 = 0; n2 < n && ((ParameterEntry)vector.elementAt(n2)).type().equals(((ParameterEntry)vector2.elementAt(n2)).type()); ++n2) {
            }
            if (n2 < n) continue;
            ParseException.duplicateInit(scanner);
        }
        this._initializers.addElement(methodEntry);
    }

    public Vector initializers() {
        return this._initializers;
    }

    public void tagMethods() {
        Enumeration enumeration = this.methods().elements();
        while (enumeration.hasMoreElements()) {
            ((MethodEntry)enumeration.nextElement()).valueMethod(true);
        }
    }

    public boolean isCustom() {
        return this._custom;
    }

    public void setCustom(boolean bl) {
        this._custom = bl;
    }

    public boolean isSafe() {
        return this._isSafe;
    }
}

