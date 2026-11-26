/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.toJavaPortable.TCOffsets;
import java.io.PrintWriter;

public interface JavaGenerator {
    public int helperType(int var1, String var2, TCOffsets var3, String var4, SymtabEntry var5, PrintWriter var6);

    public void helperRead(String var1, SymtabEntry var2, PrintWriter var3);

    public void helperWrite(SymtabEntry var1, PrintWriter var2);

    public int read(int var1, String var2, String var3, SymtabEntry var4, PrintWriter var5);

    public int write(int var1, String var2, String var3, SymtabEntry var4, PrintWriter var5);

    public int type(int var1, String var2, TCOffsets var3, String var4, SymtabEntry var5, PrintWriter var6);
}

