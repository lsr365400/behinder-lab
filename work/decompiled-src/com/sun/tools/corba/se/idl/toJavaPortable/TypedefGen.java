/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.InterfaceEntry;
import com.sun.tools.corba.se.idl.InterfaceState;
import com.sun.tools.corba.se.idl.PrimitiveEntry;
import com.sun.tools.corba.se.idl.SequenceEntry;
import com.sun.tools.corba.se.idl.StringEntry;
import com.sun.tools.corba.se.idl.StructEntry;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.TypedefEntry;
import com.sun.tools.corba.se.idl.UnionEntry;
import com.sun.tools.corba.se.idl.constExpr.Expression;
import com.sun.tools.corba.se.idl.toJavaPortable.Compile;
import com.sun.tools.corba.se.idl.toJavaPortable.Factories;
import com.sun.tools.corba.se.idl.toJavaPortable.JavaGenerator;
import com.sun.tools.corba.se.idl.toJavaPortable.TCOffsets;
import com.sun.tools.corba.se.idl.toJavaPortable.Util;
import java.io.PrintWriter;
import java.util.Enumeration;
import java.util.Hashtable;

public class TypedefGen
implements com.sun.tools.corba.se.idl.TypedefGen,
JavaGenerator {
    protected Hashtable symbolTable = null;
    protected TypedefEntry t = null;

    @Override
    public void generate(Hashtable hashtable, TypedefEntry typedefEntry, PrintWriter printWriter) {
        this.symbolTable = hashtable;
        this.t = typedefEntry;
        if (typedefEntry.arrayInfo().size() > 0 || typedefEntry.type() instanceof SequenceEntry) {
            this.generateHolder();
        }
        this.generateHelper();
    }

    protected void generateHolder() {
        ((Factories)Compile.compiler.factories()).holder().generate(this.symbolTable, this.t);
    }

    protected void generateHelper() {
        ((Factories)Compile.compiler.factories()).helper().generate(this.symbolTable, this.t);
    }

    private boolean inStruct(TypedefEntry typedefEntry) {
        InterfaceEntry interfaceEntry;
        boolean bl = false;
        if (typedefEntry.container() instanceof StructEntry || typedefEntry.container() instanceof UnionEntry) {
            bl = true;
        } else if (typedefEntry.container() instanceof InterfaceEntry && (interfaceEntry = (InterfaceEntry)typedefEntry.container()).state() != null) {
            Enumeration enumeration = interfaceEntry.state().elements();
            while (enumeration.hasMoreElements()) {
                if (((InterfaceState)enumeration.nextElement()).entry != typedefEntry) continue;
                bl = true;
                break;
            }
        }
        return bl;
    }

    @Override
    public int helperType(int n, String string, TCOffsets tCOffsets, String string2, SymtabEntry symtabEntry, PrintWriter printWriter) {
        TypedefEntry typedefEntry = (TypedefEntry)symtabEntry;
        boolean bl = this.inStruct(typedefEntry);
        if (bl) {
            tCOffsets.setMember(symtabEntry);
        } else {
            tCOffsets.set(symtabEntry);
        }
        n = ((JavaGenerator)((Object)typedefEntry.type().generator())).type(n, string, tCOffsets, string2, typedefEntry.type(), printWriter);
        if (bl && typedefEntry.arrayInfo().size() != 0) {
            tCOffsets.bumpCurrentOffset(4);
        }
        int n2 = typedefEntry.arrayInfo().size();
        for (int i = 0; i < n2; ++i) {
            String string3 = Util.parseExpression((Expression)typedefEntry.arrayInfo().elementAt(i));
            printWriter.println(string + string2 + " = org.omg.CORBA.ORB.init ().create_array_tc (" + string3 + ", " + string2 + " );");
        }
        if (!bl) {
            printWriter.println(string + string2 + " = org.omg.CORBA.ORB.init ().create_alias_tc (" + Util.helperName(typedefEntry, true) + ".id (), \"" + Util.stripLeadingUnderscores(typedefEntry.name()) + "\", " + string2 + ");");
        }
        return n;
    }

    @Override
    public int type(int n, String string, TCOffsets tCOffsets, String string2, SymtabEntry symtabEntry, PrintWriter printWriter) {
        return this.helperType(n, string, tCOffsets, string2, symtabEntry, printWriter);
    }

    @Override
    public void helperRead(String string, SymtabEntry symtabEntry, PrintWriter printWriter) {
        Util.writeInitializer("    ", "value", "", symtabEntry, printWriter);
        this.read(0, "    ", "value", symtabEntry, printWriter);
        printWriter.println("    return value;");
    }

    @Override
    public void helperWrite(SymtabEntry symtabEntry, PrintWriter printWriter) {
        this.write(0, "    ", "value", symtabEntry, printWriter);
    }

    @Override
    public int read(int n, String string, String string2, SymtabEntry symtabEntry, PrintWriter printWriter) {
        TypedefEntry typedefEntry = (TypedefEntry)symtabEntry;
        String string3 = Util.arrayInfo(typedefEntry.arrayInfo());
        if (!string3.equals("")) {
            int n2;
            int n3;
            String string4;
            int n4 = 0;
            String string5 = "";
            try {
                string4 = (String)typedefEntry.dynamicVariable(Compile.typedefInfo);
            } catch (NoSuchFieldException noSuchFieldException) {
                string4 = typedefEntry.name();
            }
            int n5 = string4.indexOf(91);
            String string6 = Util.sansArrayInfo(string4.substring(n5)) + "[]";
            string4 = string4.substring(0, n5);
            SymtabEntry symtabEntry2 = (SymtabEntry)Util.symbolTable.get(string4.replace('.', '/'));
            if (symtabEntry2 instanceof InterfaceEntry && ((InterfaceEntry)symtabEntry2).state() != null) {
                string4 = Util.javaName((InterfaceEntry)symtabEntry2);
            }
            while (!string3.equals("")) {
                n3 = string3.indexOf(93);
                String string7 = string3.substring(1, n3);
                n2 = string6.indexOf(93);
                string6 = '[' + string7 + string6.substring(n2 + 2);
                printWriter.println(string + string2 + " = new " + string4 + string6 + ';');
                string5 = "_o" + n++;
                printWriter.println(string + "for (int " + string5 + " = 0;" + string5 + " < (" + string7 + "); ++" + string5 + ')');
                printWriter.println(string + '{');
                ++n4;
                string3 = string3.substring(n3 + 1);
                string = string + "  ";
                string2 = string2 + '[' + string5 + ']';
            }
            n2 = string6.indexOf(93);
            if (typedefEntry.type() instanceof SequenceEntry || typedefEntry.type() instanceof PrimitiveEntry || typedefEntry.type() instanceof StringEntry) {
                n = ((JavaGenerator)((Object)typedefEntry.type().generator())).read(n, string, string2, typedefEntry.type(), printWriter);
            } else if (typedefEntry.type() instanceof InterfaceEntry && typedefEntry.type().fullName().equals("org/omg/CORBA/Object")) {
                printWriter.println(string + string2 + " = istream.read_Object ();");
            } else {
                printWriter.println(string + string2 + " = " + Util.helperName(typedefEntry.type(), true) + ".read (istream);");
            }
            for (n3 = 0; n3 < n4; ++n3) {
                string = string.substring(2);
                printWriter.println(string + '}');
            }
        } else {
            SymtabEntry symtabEntry3 = Util.typeOf(typedefEntry.type());
            if (symtabEntry3 instanceof SequenceEntry || symtabEntry3 instanceof PrimitiveEntry || symtabEntry3 instanceof StringEntry) {
                n = ((JavaGenerator)((Object)symtabEntry3.generator())).read(n, string, string2, symtabEntry3, printWriter);
            } else if (symtabEntry3 instanceof InterfaceEntry && symtabEntry3.fullName().equals("org/omg/CORBA/Object")) {
                printWriter.println(string + string2 + " = istream.read_Object ();");
            } else {
                printWriter.println(string + string2 + " = " + Util.helperName(symtabEntry3, true) + ".read (istream);");
            }
        }
        return n;
    }

    @Override
    public int write(int n, String string, String string2, SymtabEntry symtabEntry, PrintWriter printWriter) {
        TypedefEntry typedefEntry = (TypedefEntry)symtabEntry;
        String string3 = Util.arrayInfo(typedefEntry.arrayInfo());
        if (!string3.equals("")) {
            int n2;
            int n3 = 0;
            String string4 = "";
            while (!string3.equals("")) {
                n2 = string3.indexOf(93);
                String string5 = string3.substring(1, n2);
                printWriter.println(string + "if (" + string2 + ".length != (" + string5 + "))");
                printWriter.println(string + "  throw new org.omg.CORBA.MARSHAL (0, org.omg.CORBA.CompletionStatus.COMPLETED_MAYBE);");
                string4 = "_i" + n++;
                printWriter.println(string + "for (int " + string4 + " = 0;" + string4 + " < (" + string5 + "); ++" + string4 + ')');
                printWriter.println(string + '{');
                ++n3;
                string3 = string3.substring(n2 + 1);
                string = string + "  ";
                string2 = string2 + '[' + string4 + ']';
            }
            if (typedefEntry.type() instanceof SequenceEntry || typedefEntry.type() instanceof PrimitiveEntry || typedefEntry.type() instanceof StringEntry) {
                n = ((JavaGenerator)((Object)typedefEntry.type().generator())).write(n, string, string2, typedefEntry.type(), printWriter);
            } else if (typedefEntry.type() instanceof InterfaceEntry && typedefEntry.type().fullName().equals("org/omg/CORBA/Object")) {
                printWriter.println(string + "ostream.write_Object (" + string2 + ");");
            } else {
                printWriter.println(string + Util.helperName(typedefEntry.type(), true) + ".write (ostream, " + string2 + ");");
            }
            for (n2 = 0; n2 < n3; ++n2) {
                string = string.substring(2);
                printWriter.println(string + '}');
            }
        } else {
            SymtabEntry symtabEntry2 = Util.typeOf(typedefEntry.type());
            if (symtabEntry2 instanceof SequenceEntry || symtabEntry2 instanceof PrimitiveEntry || symtabEntry2 instanceof StringEntry) {
                n = ((JavaGenerator)((Object)symtabEntry2.generator())).write(n, string, string2, symtabEntry2, printWriter);
            } else if (symtabEntry2 instanceof InterfaceEntry && symtabEntry2.fullName().equals("org/omg/CORBA/Object")) {
                printWriter.println(string + "ostream.write_Object (" + string2 + ");");
            } else {
                printWriter.println(string + Util.helperName(symtabEntry2, true) + ".write (ostream, " + string2 + ");");
            }
        }
        return n;
    }
}

