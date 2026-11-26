/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Comment;
import com.sun.tools.corba.se.idl.ForwardEntry;
import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.IncludeEntry;
import com.sun.tools.corba.se.idl.InterfaceEntry;
import com.sun.tools.corba.se.idl.ModuleEntry;
import com.sun.tools.corba.se.idl.RepositoryID;
import com.sun.tools.corba.se.idl.SequenceEntry;
import com.sun.tools.corba.se.idl.StructEntry;
import com.sun.tools.corba.se.idl.UnionEntry;
import java.io.PrintWriter;
import java.util.Hashtable;
import java.util.Stack;
import java.util.Vector;

public class SymtabEntry {
    static Stack includeStack = new Stack();
    static boolean setEmit = true;
    static int maxKey = -1;
    private SymtabEntry _container = null;
    private String _module = "";
    private String _name = "";
    private String _typeName = "";
    private SymtabEntry _type = null;
    private IncludeEntry _sourceFile = null;
    private Object _info = null;
    private RepositoryID _repID = new IDLID("", "", "1.0");
    private boolean _emit = setEmit;
    private Comment _comment = null;
    private Vector _dynamicVars;
    private boolean _isReferencable = true;

    public SymtabEntry() {
        this.initDynamicVars();
    }

    SymtabEntry(SymtabEntry symtabEntry, IDLID iDLID) {
        this._module = symtabEntry._module;
        this._name = symtabEntry._name;
        this._type = symtabEntry._type;
        this._typeName = symtabEntry._typeName;
        this._sourceFile = symtabEntry._sourceFile;
        this._info = symtabEntry._info;
        this._repID = (RepositoryID)iDLID.clone();
        ((IDLID)this._repID).appendToName(this._name);
        this._container = symtabEntry instanceof InterfaceEntry || symtabEntry instanceof ModuleEntry || symtabEntry instanceof StructEntry || symtabEntry instanceof UnionEntry || symtabEntry instanceof SequenceEntry && this instanceof SequenceEntry ? symtabEntry : symtabEntry._container;
        this.initDynamicVars();
        this._comment = symtabEntry._comment;
    }

    SymtabEntry(SymtabEntry symtabEntry) {
        this._module = symtabEntry._module;
        this._name = symtabEntry._name;
        this._type = symtabEntry._type;
        this._typeName = symtabEntry._typeName;
        this._sourceFile = symtabEntry._sourceFile;
        this._info = symtabEntry._info;
        this._repID = (RepositoryID)symtabEntry._repID.clone();
        this._container = symtabEntry._container;
        if (this._type instanceof ForwardEntry) {
            ((ForwardEntry)this._type).types.addElement(this);
        }
        this.initDynamicVars();
        this._comment = symtabEntry._comment;
    }

    void initDynamicVars() {
        this._dynamicVars = new Vector(maxKey + 1);
        for (int i = 0; i <= maxKey; ++i) {
            this._dynamicVars.addElement(null);
        }
    }

    public Object clone() {
        return new SymtabEntry(this);
    }

    public final String fullName() {
        return this._module.equals("") ? this._name : this._module + '/' + this._name;
    }

    public String module() {
        return this._module;
    }

    public void module(String string) {
        this._module = string == null ? "" : string;
    }

    public String name() {
        return this._name;
    }

    public void name(String string) {
        this._name = string == null ? "" : string;
        if (this._repID instanceof IDLID) {
            ((IDLID)this._repID).replaceName(string);
        }
    }

    public String typeName() {
        return this._typeName;
    }

    protected void typeName(String string) {
        this._typeName = string;
    }

    public SymtabEntry type() {
        return this._type;
    }

    public void type(SymtabEntry symtabEntry) {
        if (symtabEntry == null) {
            this.typeName("");
        } else {
            this.typeName(symtabEntry.fullName());
        }
        this._type = symtabEntry;
        if (this._type instanceof ForwardEntry) {
            ((ForwardEntry)this._type).types.addElement(this);
        }
    }

    public IncludeEntry sourceFile() {
        return this._sourceFile;
    }

    public void sourceFile(IncludeEntry includeEntry) {
        this._sourceFile = includeEntry;
    }

    public SymtabEntry container() {
        return this._container;
    }

    public void container(SymtabEntry symtabEntry) {
        if (symtabEntry instanceof InterfaceEntry || symtabEntry instanceof ModuleEntry) {
            this._container = symtabEntry;
        }
    }

    public RepositoryID repositoryID() {
        return this._repID;
    }

    public void repositoryID(RepositoryID repositoryID) {
        this._repID = repositoryID;
    }

    public boolean emit() {
        return this._emit && this._isReferencable;
    }

    public void emit(boolean bl) {
        this._emit = bl;
    }

    public Comment comment() {
        return this._comment;
    }

    public void comment(Comment comment) {
        this._comment = comment;
    }

    public boolean isReferencable() {
        return this._isReferencable;
    }

    public void isReferencable(boolean bl) {
        this._isReferencable = bl;
    }

    static void enteringInclude() {
        includeStack.push(new Boolean(setEmit));
        setEmit = false;
    }

    static void exitingInclude() {
        setEmit = (Boolean)includeStack.pop();
    }

    public static int getVariableKey() {
        return ++maxKey;
    }

    public void dynamicVariable(int n, Object object) throws NoSuchFieldException {
        if (n > maxKey) {
            throw new NoSuchFieldException(Integer.toString(n));
        }
        if (n >= this._dynamicVars.size()) {
            this.growVars();
        }
        this._dynamicVars.setElementAt(object, n);
    }

    public Object dynamicVariable(int n) throws NoSuchFieldException {
        if (n > maxKey) {
            throw new NoSuchFieldException(Integer.toString(n));
        }
        if (n >= this._dynamicVars.size()) {
            this.growVars();
        }
        return this._dynamicVars.elementAt(n);
    }

    void growVars() {
        int n = maxKey - this._dynamicVars.size() + 1;
        for (int i = 0; i < n; ++i) {
            this._dynamicVars.addElement(null);
        }
    }

    public void generate(Hashtable hashtable, PrintWriter printWriter) {
    }

    public Generator generator() {
        return null;
    }
}

