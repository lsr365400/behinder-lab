/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.ExceptionEntry;
import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.InterfaceEntry;
import com.sun.tools.corba.se.idl.MethodGen;
import com.sun.tools.corba.se.idl.ParameterEntry;
import com.sun.tools.corba.se.idl.SymtabEntry;
import java.io.PrintWriter;
import java.util.Hashtable;
import java.util.Vector;

public class MethodEntry
extends SymtabEntry {
    private Vector _exceptionNames = new Vector();
    private Vector _exceptions = new Vector();
    private Vector _contexts = new Vector();
    private Vector _parameters = new Vector();
    private boolean _oneway = false;
    private boolean _valueMethod = false;
    static MethodGen methodGen;

    protected MethodEntry() {
    }

    protected MethodEntry(MethodEntry methodEntry) {
        super(methodEntry);
        this._exceptionNames = (Vector)methodEntry._exceptionNames.clone();
        this._exceptions = (Vector)methodEntry._exceptions.clone();
        this._contexts = (Vector)methodEntry._contexts.clone();
        this._parameters = (Vector)methodEntry._parameters.clone();
        this._oneway = methodEntry._oneway;
    }

    protected MethodEntry(InterfaceEntry interfaceEntry, IDLID iDLID) {
        super(interfaceEntry, iDLID);
        if (this.module().equals("")) {
            this.module(this.name());
        } else if (!this.name().equals("")) {
            this.module(this.module() + "/" + this.name());
        }
    }

    @Override
    public Object clone() {
        return new MethodEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        methodGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return methodGen;
    }

    @Override
    public void type(SymtabEntry symtabEntry) {
        super.type(symtabEntry);
        if (symtabEntry == null) {
            this.typeName("void");
        }
    }

    public void addException(ExceptionEntry exceptionEntry) {
        this._exceptions.addElement(exceptionEntry);
    }

    public Vector exceptions() {
        return this._exceptions;
    }

    public void addExceptionName(String string) {
        this._exceptionNames.addElement(string);
    }

    public Vector exceptionNames() {
        return this._exceptionNames;
    }

    public void addContext(String string) {
        this._contexts.addElement(string);
    }

    public Vector contexts() {
        return this._contexts;
    }

    public void addParameter(ParameterEntry parameterEntry) {
        this._parameters.addElement(parameterEntry);
    }

    public Vector parameters() {
        return this._parameters;
    }

    public void oneway(boolean bl) {
        this._oneway = bl;
    }

    public boolean oneway() {
        return this._oneway;
    }

    public void valueMethod(boolean bl) {
        this._valueMethod = bl;
    }

    public boolean valueMethod() {
        return this._valueMethod;
    }

    void exceptionsAddElement(ExceptionEntry exceptionEntry) {
        this.addException(exceptionEntry);
        this.addExceptionName(exceptionEntry.fullName());
    }
}

