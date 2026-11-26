/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.ParameterGen;
import com.sun.tools.corba.se.idl.SymtabEntry;
import java.io.PrintWriter;
import java.util.Hashtable;

public class ParameterEntry
extends SymtabEntry {
    public static final int In = 0;
    public static final int Inout = 1;
    public static final int Out = 2;
    private int _passType = 0;
    static ParameterGen parameterGen;

    protected ParameterEntry() {
    }

    protected ParameterEntry(ParameterEntry parameterEntry) {
        super(parameterEntry);
        this._passType = parameterEntry._passType;
    }

    protected ParameterEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        super(symtabEntry, iDLID);
        if (this.module().equals("")) {
            this.module(this.name());
        } else if (!this.name().equals("")) {
            this.module(this.module() + "/" + this.name());
        }
    }

    @Override
    public Object clone() {
        return new ParameterEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        parameterGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return parameterGen;
    }

    public void passType(int n) {
        if (n >= 0 && n <= 2) {
            this._passType = n;
        }
    }

    public int passType() {
        return this._passType;
    }
}

