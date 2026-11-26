/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.ConstGen;
import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.constExpr.Expression;
import java.io.PrintWriter;
import java.util.Hashtable;

public class ConstEntry
extends SymtabEntry {
    static ConstGen constGen;
    private Expression _value = null;

    protected ConstEntry() {
    }

    protected ConstEntry(ConstEntry constEntry) {
        super(constEntry);
        if (this.module().equals("")) {
            this.module(this.name());
        } else if (!this.name().equals("")) {
            this.module(this.module() + "/" + this.name());
        }
        this._value = constEntry._value;
    }

    protected ConstEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        super(symtabEntry, iDLID);
        if (this.module().equals("")) {
            this.module(this.name());
        } else if (!this.name().equals("")) {
            this.module(this.module() + "/" + this.name());
        }
    }

    @Override
    public Object clone() {
        return new ConstEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        constGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return constGen;
    }

    public Expression value() {
        return this._value;
    }

    public void value(Expression expression) {
        this._value = expression;
    }
}

