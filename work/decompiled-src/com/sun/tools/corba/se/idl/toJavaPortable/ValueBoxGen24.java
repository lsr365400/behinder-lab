/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.InterfaceState;
import com.sun.tools.corba.se.idl.PrimitiveEntry;
import com.sun.tools.corba.se.idl.SequenceEntry;
import com.sun.tools.corba.se.idl.StringEntry;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.TypedefEntry;
import com.sun.tools.corba.se.idl.ValueBoxEntry;
import com.sun.tools.corba.se.idl.ValueEntry;
import com.sun.tools.corba.se.idl.toJavaPortable.JavaGenerator;
import com.sun.tools.corba.se.idl.toJavaPortable.Util;
import com.sun.tools.corba.se.idl.toJavaPortable.ValueBoxGen;
import java.io.PrintWriter;
import java.util.Vector;

public class ValueBoxGen24
extends ValueBoxGen {
    @Override
    protected void writeTruncatable() {
        this.stream.print("  private static String[] _truncatable_ids = {");
        this.stream.println(Util.helperName(this.v, true) + ".id ()};");
        this.stream.println();
        this.stream.println("  public String[] _truncatable_ids() {");
        this.stream.println("    return _truncatable_ids;");
        this.stream.println("  }");
        this.stream.println();
    }

    @Override
    public void helperRead(String string, SymtabEntry symtabEntry, PrintWriter printWriter) {
        printWriter.println("    if (!(istream instanceof org.omg.CORBA_2_3.portable.InputStream)) {");
        printWriter.println("      throw new org.omg.CORBA.BAD_PARAM(); }");
        printWriter.println("    return (" + string + ") ((org.omg.CORBA_2_3.portable.InputStream) istream).read_value (_instance);");
        printWriter.println("  }");
        printWriter.println();
        printWriter.println("  public java.io.Serializable read_value (org.omg.CORBA.portable.InputStream istream)");
        printWriter.println("  {");
        String string2 = "    ";
        Vector vector = ((ValueBoxEntry)symtabEntry).state();
        TypedefEntry typedefEntry = ((InterfaceState)vector.elementAt((int)0)).entry;
        SymtabEntry symtabEntry2 = typedefEntry.type();
        if (symtabEntry2 instanceof PrimitiveEntry || symtabEntry2 instanceof SequenceEntry || symtabEntry2 instanceof TypedefEntry || symtabEntry2 instanceof StringEntry || !typedefEntry.arrayInfo().isEmpty()) {
            printWriter.println(string2 + Util.javaName(symtabEntry2) + " tmp;");
            ((JavaGenerator)((Object)typedefEntry.generator())).read(0, string2, "tmp", typedefEntry, printWriter);
        } else {
            printWriter.println(string2 + Util.javaName(symtabEntry2) + " tmp = " + Util.helperName(symtabEntry2, true) + ".read (istream);");
        }
        if (symtabEntry2 instanceof PrimitiveEntry) {
            printWriter.println(string2 + "return new " + string + " (tmp);");
        } else {
            printWriter.println(string2 + "return (java.io.Serializable) tmp;");
        }
    }

    @Override
    public void helperWrite(SymtabEntry symtabEntry, PrintWriter printWriter) {
        printWriter.println("    if (!(ostream instanceof org.omg.CORBA_2_3.portable.OutputStream)) {");
        printWriter.println("      throw new org.omg.CORBA.BAD_PARAM(); }");
        printWriter.println("    ((org.omg.CORBA_2_3.portable.OutputStream) ostream).write_value (value, _instance);");
        printWriter.println("  }");
        printWriter.println();
        printWriter.println("  public void write_value (org.omg.CORBA.portable.OutputStream ostream, java.io.Serializable value)");
        printWriter.println("  {");
        String string = Util.javaName(symtabEntry);
        printWriter.println("    if (!(value instanceof " + string + ")) {");
        printWriter.println("      throw new org.omg.CORBA.MARSHAL(); }");
        printWriter.println("    " + string + " valueType = (" + string + ") value;");
        this.write(0, "    ", "valueType", symtabEntry, printWriter);
    }

    @Override
    public int write(int n, String string, String string2, SymtabEntry symtabEntry, PrintWriter printWriter) {
        Vector vector = ((ValueEntry)symtabEntry).state();
        TypedefEntry typedefEntry = ((InterfaceState)vector.elementAt((int)0)).entry;
        SymtabEntry symtabEntry2 = typedefEntry.type();
        if (symtabEntry2 instanceof PrimitiveEntry || !typedefEntry.arrayInfo().isEmpty()) {
            n = ((JavaGenerator)((Object)typedefEntry.generator())).write(n, string, string2 + ".value", typedefEntry, printWriter);
        } else if (symtabEntry2 instanceof SequenceEntry || symtabEntry2 instanceof StringEntry || symtabEntry2 instanceof TypedefEntry || !typedefEntry.arrayInfo().isEmpty()) {
            n = ((JavaGenerator)((Object)typedefEntry.generator())).write(n, string, string2, typedefEntry, printWriter);
        } else {
            printWriter.println(string + Util.helperName(symtabEntry2, true) + ".write (ostream, " + string2 + ");");
        }
        return n;
    }
}

