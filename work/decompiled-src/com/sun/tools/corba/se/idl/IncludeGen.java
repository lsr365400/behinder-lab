/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Generator;
import com.sun.tools.corba.se.idl.IncludeEntry;
import java.io.PrintWriter;
import java.util.Hashtable;

public interface IncludeGen
extends Generator {
    public void generate(Hashtable var1, IncludeEntry var2, PrintWriter var3);
}

