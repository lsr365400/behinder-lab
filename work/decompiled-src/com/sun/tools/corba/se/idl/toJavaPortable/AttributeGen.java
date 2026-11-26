/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.AttributeEntry;
import com.sun.tools.corba.se.idl.InterfaceEntry;
import com.sun.tools.corba.se.idl.MethodEntry;
import com.sun.tools.corba.se.idl.ParameterEntry;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.toJavaPortable.Compile;
import com.sun.tools.corba.se.idl.toJavaPortable.MethodGen;
import com.sun.tools.corba.se.idl.toJavaPortable.Util;
import java.io.PrintWriter;
import java.util.Enumeration;
import java.util.Hashtable;

public class AttributeGen
extends MethodGen
implements com.sun.tools.corba.se.idl.AttributeGen {
    private SymtabEntry realType = null;

    private boolean unique(InterfaceEntry interfaceEntry, String string) {
        Object object;
        Enumeration enumeration = interfaceEntry.methods().elements();
        while (enumeration.hasMoreElements()) {
            object = (SymtabEntry)enumeration.nextElement();
            if (!string.equals(((SymtabEntry)object).name())) continue;
            return false;
        }
        object = interfaceEntry.derivedFrom().elements();
        while (object.hasMoreElements()) {
            if (this.unique((InterfaceEntry)object.nextElement(), string)) continue;
            return false;
        }
        return true;
    }

    @Override
    public void generate(Hashtable hashtable, AttributeEntry attributeEntry, PrintWriter printWriter) {
    }

    @Override
    protected void interfaceMethod(Hashtable hashtable, MethodEntry methodEntry, PrintWriter printWriter) {
        AttributeEntry attributeEntry = (AttributeEntry)methodEntry;
        super.interfaceMethod(hashtable, attributeEntry, printWriter);
        if (!attributeEntry.readOnly()) {
            this.setupForSetMethod();
            super.interfaceMethod(hashtable, attributeEntry, printWriter);
            this.clear();
        }
    }

    @Override
    protected void stub(String string, boolean bl, Hashtable hashtable, MethodEntry methodEntry, PrintWriter printWriter, int n) {
        AttributeEntry attributeEntry = (AttributeEntry)methodEntry;
        super.stub(string, bl, hashtable, attributeEntry, printWriter, n);
        if (!attributeEntry.readOnly()) {
            this.setupForSetMethod();
            super.stub(string, bl, hashtable, attributeEntry, printWriter, n + 1);
            this.clear();
        }
    }

    @Override
    protected void skeleton(Hashtable hashtable, MethodEntry methodEntry, PrintWriter printWriter, int n) {
        AttributeEntry attributeEntry = (AttributeEntry)methodEntry;
        super.skeleton(hashtable, attributeEntry, printWriter, n);
        if (!attributeEntry.readOnly()) {
            this.setupForSetMethod();
            super.skeleton(hashtable, attributeEntry, printWriter, n + 1);
            this.clear();
        }
    }

    @Override
    protected void dispatchSkeleton(Hashtable hashtable, MethodEntry methodEntry, PrintWriter printWriter, int n) {
        AttributeEntry attributeEntry = (AttributeEntry)methodEntry;
        super.dispatchSkeleton(hashtable, attributeEntry, printWriter, n);
        if (!attributeEntry.readOnly()) {
            this.setupForSetMethod();
            super.dispatchSkeleton(hashtable, methodEntry, printWriter, n + 1);
            this.clear();
        }
    }

    protected void setupForSetMethod() {
        ParameterEntry parameterEntry = Compile.compiler.factory.parameterEntry();
        parameterEntry.type(this.m.type());
        parameterEntry.name("new" + Util.capitalize(this.m.name()));
        this.m.parameters().addElement(parameterEntry);
        this.realType = this.m.type();
        this.m.type(null);
    }

    protected void clear() {
        this.m.parameters().removeAllElements();
        this.m.type(this.realType);
    }
}

