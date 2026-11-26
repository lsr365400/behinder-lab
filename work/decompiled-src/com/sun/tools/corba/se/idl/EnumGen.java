/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.EnumEntry;
import com.sun.tools.corba.se.idl.Generator;
import java.io.PrintWriter;
import java.util.Hashtable;

public interface EnumGen
extends Generator {
    public void generate(Hashtable var1, EnumEntry var2, PrintWriter var3);
}

