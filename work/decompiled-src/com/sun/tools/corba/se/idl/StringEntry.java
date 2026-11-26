/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.Parser;
import com.sun.tools.corba.se.idl.StringGen;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.Util;
import com.sun.tools.corba.se.idl.constExpr.Expression;
import java.io.PrintWriter;
import java.util.Hashtable;

public class StringEntry
extends SymtabEntry {
    static StringGen stringGen;
    private Expression _maxSize = null;

    protected StringEntry() {
        String string = (String)Parser.overrideNames.get("string");
        if (string == null) {
            this.name("string");
        } else {
            this.name(string);
        }
        this.repositoryID(Util.emptyID);
    }

    protected StringEntry(StringEntry stringEntry) {
        super(stringEntry);
        this._maxSize = stringEntry._maxSize;
    }

    protected StringEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        super(symtabEntry, iDLID);
        this.module("");
        String string = (String)Parser.overrideNames.get("string");
        if (string == null) {
            this.name("string");
        } else {
            this.name(string);
        }
        this.repositoryID(Util.emptyID);
    }

    @Override
    public Object clone() {
        return new StringEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        stringGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return stringGen;
    }

    public void maxSize(Expression expression) {
        this._maxSize = expression;
    }

    public Expression maxSize() {
        return this._maxSize;
    }
}

