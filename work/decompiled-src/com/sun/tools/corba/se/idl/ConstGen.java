/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.ConstEntry;
import com.sun.tools.corba.se.idl.Generator;
import java.io.PrintWriter;
import java.util.Hashtable;

public interface ConstGen
extends Generator {
    public void generate(Hashtable var1, ConstEntry var2, PrintWriter var3);
}

