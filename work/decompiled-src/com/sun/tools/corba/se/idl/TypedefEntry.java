/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.TypedefGen;
import com.sun.tools.corba.se.idl.constExpr.Expression;
import java.io.PrintWriter;
import java.util.Hashtable;
import java.util.Vector;

public class TypedefEntry
extends SymtabEntry {
    private Vector _arrayInfo = new Vector();
    static TypedefGen typedefGen;

    protected TypedefEntry() {
    }

    protected TypedefEntry(TypedefEntry typedefEntry) {
        super(typedefEntry);
        this._arrayInfo = (Vector)typedefEntry._arrayInfo.clone();
    }

    protected TypedefEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        super(symtabEntry, iDLID);
        if (this.module().equals("")) {
            this.module(this.name());
        } else if (!this.name().equals("")) {
            this.module(this.module() + "/" + this.name());
        }
    }

    public Vector arrayInfo() {
        return this._arrayInfo;
    }

    public void addArrayInfo(Expression expression) {
        this._arrayInfo.addElement(expression);
    }

    @Override
    public Object clone() {
        return new TypedefEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        typedefGen.generate(hashtable, this, printWriter);
    }

    @Override
    public boolean isReferencable() {
        return this.type().isReferencable();
    }

    @Override
    public void isReferencable(boolean bl) {
    }

    @Override
    public Generator generator() {
        return typedefGen;
    }
}

