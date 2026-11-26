/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.ModuleEntry;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.toJavaPortable.Util;
import java.io.PrintWriter;
import java.util.Enumeration;
import java.util.Hashtable;

public class ModuleGen
implements com.sun.tools.corba.se.idl.ModuleGen {
    @Override
    public void generate(Hashtable hashtable, ModuleEntry moduleEntry, PrintWriter printWriter) {
        String string = Util.containerFullName(moduleEntry);
        Util.mkdir(string);
        Enumeration enumeration = moduleEntry.contained().elements();
        while (enumeration.hasMoreElements()) {
            SymtabEntry symtabEntry = (SymtabEntry)enumeration.nextElement();
            if (!symtabEntry.emit()) continue;
            symtabEntry.generate(hashtable, printWriter);
        }
    }
}

