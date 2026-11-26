/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.StringEntry;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.toJavaPortable.JavaGenerator;
import com.sun.tools.corba.se.idl.toJavaPortable.TCOffsets;
import com.sun.tools.corba.se.idl.toJavaPortable.Util;
import java.io.PrintWriter;
import java.util.Hashtable;

public class StringGen
implements com.sun.tools.corba.se.idl.StringGen,
JavaGenerator {
    @Override
    public void generate(Hashtable hashtable, StringEntry stringEntry, PrintWriter printWriter) {
    }

    @Override
    public int helperType(int n, String string, TCOffsets tCOffsets, String string2, SymtabEntry symtabEntry, PrintWriter printWriter) {
        return this.type(n, string, tCOffsets, string2, symtabEntry, printWriter);
    }

    @Override
    public int type(int n, String string, TCOffsets tCOffsets, String string2, SymtabEntry symtabEntry, PrintWriter printWriter) {
        tCOffsets.set(symtabEntry);
        StringEntry stringEntry = (StringEntry)symtabEntry;
        String string3 = stringEntry.maxSize() == null ? "0" : Util.parseExpression(stringEntry.maxSize());
        printWriter.println(string + string2 + " = org.omg.CORBA.ORB.init ().create_" + symtabEntry.name() + "_tc (" + string3 + ");");
        return n;
    }

    @Override
    public void helperRead(String string, SymtabEntry symtabEntry, PrintWriter printWriter) {
    }

    @Override
    public void helperWrite(SymtabEntry symtabEntry, PrintWriter printWriter) {
    }

    @Override
    public int read(int n, String string, String string2, SymtabEntry symtabEntry, PrintWriter printWriter) {
        StringEntry stringEntry = (StringEntry)symtabEntry;
        String string3 = symtabEntry.name();
        if (string3.equals("string")) {
            printWriter.println(string + string2 + " = istream.read_string ();");
        } else if (string3.equals("wstring")) {
            printWriter.println(string + string2 + " = istream.read_wstring ();");
        }
        if (stringEntry.maxSize() != null) {
            printWriter.println(string + "if (" + string2 + ".length () > (" + Util.parseExpression(stringEntry.maxSize()) + "))");
            printWriter.println(string + "  throw new org.omg.CORBA.MARSHAL (0, org.omg.CORBA.CompletionStatus.COMPLETED_MAYBE);");
        }
        return n;
    }

    @Override
    public int write(int n, String string, String string2, SymtabEntry symtabEntry, PrintWriter printWriter) {
        String string3;
        StringEntry stringEntry = (StringEntry)symtabEntry;
        if (stringEntry.maxSize() != null) {
            printWriter.print(string + "if (" + string2 + ".length () > (" + Util.parseExpression(stringEntry.maxSize()) + "))");
            printWriter.println(string + "  throw new org.omg.CORBA.MARSHAL (0, org.omg.CORBA.CompletionStatus.COMPLETED_MAYBE);");
        }
        if ((string3 = symtabEntry.name()).equals("string")) {
            printWriter.println(string + "ostream.write_string (" + string2 + ");");
        } else if (string3.equals("wstring")) {
            printWriter.println(string + "ostream.write_wstring (" + string2 + ");");
        }
        return n;
    }
}

