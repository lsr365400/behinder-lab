/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.PrimitiveEntry;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.toJavaPortable.JavaGenerator;
import com.sun.tools.corba.se.idl.toJavaPortable.TCOffsets;
import com.sun.tools.corba.se.idl.toJavaPortable.Util;
import java.io.PrintWriter;
import java.util.Hashtable;

public class PrimitiveGen
implements com.sun.tools.corba.se.idl.PrimitiveGen,
JavaGenerator {
    @Override
    public void generate(Hashtable hashtable, PrimitiveEntry primitiveEntry, PrintWriter printWriter) {
    }

    @Override
    public int helperType(int n, String string, TCOffsets tCOffsets, String string2, SymtabEntry symtabEntry, PrintWriter printWriter) {
        return this.type(n, string, tCOffsets, string2, symtabEntry, printWriter);
    }

    @Override
    public int type(int n, String string, TCOffsets tCOffsets, String string2, SymtabEntry symtabEntry, PrintWriter printWriter) {
        tCOffsets.set(symtabEntry);
        String string3 = "tk_null";
        if (symtabEntry.name().equals("null")) {
            string3 = "tk_null";
        } else if (symtabEntry.name().equals("void")) {
            string3 = "tk_void";
        } else if (symtabEntry.name().equals("short")) {
            string3 = "tk_short";
        } else if (symtabEntry.name().equals("long")) {
            string3 = "tk_long";
        } else if (symtabEntry.name().equals("long long")) {
            string3 = "tk_longlong";
        } else if (symtabEntry.name().equals("unsigned short")) {
            string3 = "tk_ushort";
        } else if (symtabEntry.name().equals("unsigned long")) {
            string3 = "tk_ulong";
        } else if (symtabEntry.name().equals("unsigned long long")) {
            string3 = "tk_ulonglong";
        } else if (symtabEntry.name().equals("float")) {
            string3 = "tk_float";
        } else if (symtabEntry.name().equals("double")) {
            string3 = "tk_double";
        } else if (symtabEntry.name().equals("boolean")) {
            string3 = "tk_boolean";
        } else if (symtabEntry.name().equals("char")) {
            string3 = "tk_char";
        } else if (symtabEntry.name().equals("octet")) {
            string3 = "tk_octet";
        } else if (symtabEntry.name().equals("any")) {
            string3 = "tk_any";
        } else if (symtabEntry.name().equals("TypeCode")) {
            string3 = "tk_TypeCode";
        } else if (symtabEntry.name().equals("wchar")) {
            string3 = "tk_wchar";
        } else if (symtabEntry.name().equals("Principal")) {
            string3 = "tk_Principal";
        } else if (symtabEntry.name().equals("wchar")) {
            string3 = "tk_wchar";
        }
        printWriter.println(string + string2 + " = org.omg.CORBA.ORB.init ().get_primitive_tc (org.omg.CORBA.TCKind." + string3 + ");");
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
        printWriter.println(string + string2 + " = istream.read_" + Util.collapseName(symtabEntry.name()) + " ();");
        return n;
    }

    @Override
    public int write(int n, String string, String string2, SymtabEntry symtabEntry, PrintWriter printWriter) {
        printWriter.println(string + "ostream.write_" + Util.collapseName(symtabEntry.name()) + " (" + string2 + ");");
        return n;
    }
}

