/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.AttributeGen;
import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IDLID;
import com.sun.tools.corba.se.idl.InterfaceEntry;
import com.sun.tools.corba.se.idl.MethodEntry;
import java.io.PrintWriter;
import java.util.Hashtable;

public class AttributeEntry
extends MethodEntry {
    static AttributeGen attributeGen;
    public boolean _readOnly = false;

    protected AttributeEntry() {
    }

    protected AttributeEntry(AttributeEntry attributeEntry) {
        super(attributeEntry);
        this._readOnly = attributeEntry._readOnly;
    }

    protected AttributeEntry(InterfaceEntry interfaceEntry, IDLID iDLID) {
        super(interfaceEntry, iDLID);
    }

    @Override
    public Object clone() {
        return new AttributeEntry(this);
    }

    @Override
    public void generate(Hashtable hashtable, PrintWriter printWriter) {
        attributeGen.generate(hashtable, this, printWriter);
    }

    @Override
    public Generator generator() {
        return attributeGen;
    }

    public boolean readOnly() {
        return this._readOnly;
    }

    public void readOnly(boolean bl) {
        this._readOnly = bl;
    }
}

