/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.TypedefEntry;
import com.sun.tools.corba.se.idl.UnionBranch;
import com.sun.tools.corba.se.idl.UnionGen;
import com.sun.tools.corba.se.idl.constExpr.Expression;
import java.io.PrintWriter;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;

public class UnionEntry
extends SymtabEntry {
    private Vector _branches = new Vector();
    private TypedefEntry _defaultBranch = null;
    private Vector _contained = new Vector();
    static UnionGen unionGen;

    protected UnionEntry() {
    }

    protected UnionEntry(UnionEntry unionEntry) {
        super(unionEntry);
        if (!this.name().equals("")) {
            this.module(this.module() + this.name());
            this.name("");
        }
        this._branches = (Vector)unionEntry._branches.clone();
        this._defaultBranch = unionEntry._defaultBranch;
        this._contained = unionEntry._contained;
    }

    protected UnionEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        super(symtabEntry, iDLID);
        if (this.module().equals("")) {
            this.module(this.name());
        } else if (!this.name().equals("")) {
            this.module(this.module() + "/" + this.name());
        }
    }

    @Override
    public Object clone() {
        return new UnionEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        unionGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return unionGen;
    }

    public void addBranch(UnionBranch unionBranch) {
        this._branches.addElement(unionBranch);
    }

    public Vector branches() {
        return this._branches;
    }

    public void defaultBranch(TypedefEntry typedefEntry) {
        this._defaultBranch = typedefEntry;
    }

    public TypedefEntry defaultBranch() {
        return this._defaultBranch;
    }

    public void addContained(SymtabEntry symtabEntry) {
        this._contained.addElement(symtabEntry);
    }

    public Vector contained() {
        return this._contained;
    }

    boolean has(Expression expression) {
        Enumeration enumeration = this._branches.elements();
        while (enumeration.hasMoreElements()) {
            Enumeration enumeration2 = ((UnionBranch)enumeration.nextElement()).labels.elements();
            while (enumeration2.hasMoreElements()) {
                Expression expression2 = (Expression)enumeration2.nextElement();
                if (!expression2.equals(expression) && !expression2.value().equals(expression.value())) continue;
                return true;
            }
        }
        return false;
    }

    boolean has(TypedefEntry typedefEntry) {
        Enumeration enumeration = this._branches.elements();
        while (enumeration.hasMoreElements()) {
            UnionBranch unionBranch = (UnionBranch)enumeration.nextElement();
            if (unionBranch.typedef.equals(typedefEntry) || !unionBranch.typedef.name().equals(typedefEntry.name())) continue;
            return true;
        }
        return false;
    }
}

