/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.AttributeEntry;
import com.sun.tools.corba.se.idl.MethodEntry;
import com.sun.tools.corba.se.idl.toJavaPortable.MethodGenClone24;
import java.io.PrintWriter;
import java.util.Hashtable;

public class AttributeGen24
extends MethodGenClone24 {
    @Override
    protected void abstractMethod(Hashtable hashtable, MethodEntry methodEntry, PrintWriter printWriter) {
        AttributeEntry attributeEntry = (AttributeEntry)methodEntry;
        super.abstractMethod(hashtable, attributeEntry, printWriter);
        if (!attributeEntry.readOnly()) {
            this.setupForSetMethod();
            super.abstractMethod(hashtable, attributeEntry, printWriter);
            this.clear();
        }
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
}

