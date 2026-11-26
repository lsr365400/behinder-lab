/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.ForwardValueEntry;
import com.sun.tools.corba.se.idl.Generator;
import java.io.PrintWriter;
import java.util.Hashtable;

public interface ForwardValueGen
extends Generator {
    public void generate(Hashtable var1, ForwardValueEntry var2, PrintWriter var3);
}

