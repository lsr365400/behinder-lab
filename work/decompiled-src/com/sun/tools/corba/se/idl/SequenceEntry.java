/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.SequenceGen;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.Util;
import com.sun.tools.corba.se.idl.constExpr.Expression;
import java.io.PrintWriter;
import java.util.Hashtable;
import java.util.Vector;

public class SequenceEntry
extends SymtabEntry {
    static SequenceGen sequenceGen;
    private Expression _maxSize = null;
    private Vector _contained = new Vector();

    protected SequenceEntry() {
        this.repositoryID(Util.emptyID);
    }

    protected SequenceEntry(SequenceEntry sequenceEntry) {
        super(sequenceEntry);
        this._maxSize = sequenceEntry._maxSize;
    }

    protected SequenceEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        super(symtabEntry, iDLID);
        if (!(symtabEntry instanceof SequenceEntry)) {
            if (this.module().equals("")) {
                this.module(this.name());
            } else if (!this.name().equals("")) {
                this.module(this.module() + "/" + this.name());
            }
        }
        this.repositoryID(Util.emptyID);
    }

    @Override
    public Object clone() {
        return new SequenceEntry(this);
    }

    @Override
    public boolean isReferencable() {
        return this.type().isReferencable();
    }

    @Override
    public void isReferencable(boolean bl) {
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        sequenceGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return sequenceGen;
    }

    public void maxSize(Expression expression) {
        this._maxSize = expression;
    }

    public Expression maxSize() {
        return this._maxSize;
    }

    public void addContained(SymtabEntry symtabEntry) {
        this._contained.addElement(symtabEntry);
    }

    public Vector contained() {
        return this._contained;
    }
}

