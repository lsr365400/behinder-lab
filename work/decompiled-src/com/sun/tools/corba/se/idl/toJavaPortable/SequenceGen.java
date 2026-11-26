/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.InterfaceEntry;
import com.sun.tools.corba.se.idl.PrimitiveEntry;
import com.sun.tools.corba.se.idl.SequenceEntry;
import com.sun.tools.corba.se.idl.StringEntry;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.constExpr.Expression;
import com.sun.tools.corba.se.idl.toJavaPortable.Compile;
import com.sun.tools.corba.se.idl.toJavaPortable.JavaGenerator;
import com.sun.tools.corba.se.idl.toJavaPortable.TCOffsets;
import com.sun.tools.corba.se.idl.toJavaPortable.Util;
import java.io.PrintWriter;
import java.util.Hashtable;

public class SequenceGen
implements com.sun.tools.corba.se.idl.SequenceGen,
JavaGenerator {
    @Override
    public void generate(Hashtable hashtable, SequenceEntry sequenceEntry, PrintWriter printWriter) {
    }

    @Override
    public int helperType(int n, String string, TCOffsets tCOffsets, String string2, SymtabEntry symtabEntry, PrintWriter printWriter) {
        int n2 = tCOffsets.offset(symtabEntry.type().fullName());
        if (n2 >= 0) {
            tCOffsets.set(null);
            Expression expression = ((SequenceEntry)symtabEntry).maxSize();
            if (expression == null) {
                printWriter.println(string + string2 + " = org.omg.CORBA.ORB.init ().create_recursive_sequence_tc (0, " + (n2 - tCOffsets.currentOffset()) + ");");
            } else {
                printWriter.println(string + string2 + " = org.omg.CORBA.ORB.init ().create_recursive_sequence_tc (" + Util.parseExpression(expression) + ", " + (n2 - tCOffsets.currentOffset()) + ");");
            }
            tCOffsets.bumpCurrentOffset(4);
        } else {
            tCOffsets.set(symtabEntry);
            n = ((JavaGenerator)((Object)symtabEntry.type().generator())).helperType(n + 1, string, tCOffsets, string2, symtabEntry.type(), printWriter);
            Expression expression = ((SequenceEntry)symtabEntry).maxSize();
            if (expression == null) {
                printWriter.println(string + string2 + " = org.omg.CORBA.ORB.init ().create_sequence_tc (0, " + string2 + ");");
            } else {
                printWriter.println(string + string2 + " = org.omg.CORBA.ORB.init ().create_sequence_tc (" + Util.parseExpression(expression) + ", " + string2 + ");");
            }
        }
        tCOffsets.bumpCurrentOffset(4);
        return n;
    }

    @Override
    public int type(int n, String string, TCOffsets tCOffsets, String string2, SymtabEntry symtabEntry, PrintWriter printWriter) {
        int n2 = tCOffsets.offset(symtabEntry.type().fullName());
        if (n2 >= 0) {
            tCOffsets.set(null);
            printWriter.println(string + string2 + " = org.omg.CORBA.ORB.init ().create_recursive_tc (\"\");");
            tCOffsets.bumpCurrentOffset(4);
        } else {
            tCOffsets.set(symtabEntry);
            n = ((JavaGenerator)((Object)symtabEntry.type().generator())).type(n + 1, string, tCOffsets, string2, symtabEntry.type(), printWriter);
            Expression expression = ((SequenceEntry)symtabEntry).maxSize();
            if (expression == null) {
                printWriter.println(string + string2 + " = org.omg.CORBA.ORB.init ().create_sequence_tc (0, " + string2 + ");");
            } else {
                printWriter.println(string + string2 + " = org.omg.CORBA.ORB.init ().create_sequence_tc (" + Util.parseExpression(expression) + ", " + string2 + ");");
            }
        }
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
        String string3;
        SequenceEntry sequenceEntry = (SequenceEntry)symtabEntry;
        String string4 = "_len" + n++;
        printWriter.println(string + "int " + string4 + " = istream.read_long ();");
        if (sequenceEntry.maxSize() != null) {
            printWriter.println(string + "if (" + string4 + " > (" + Util.parseExpression(sequenceEntry.maxSize()) + "))");
            printWriter.println(string + "  throw new org.omg.CORBA.MARSHAL (0, org.omg.CORBA.CompletionStatus.COMPLETED_MAYBE);");
        }
        try {
            string3 = Util.sansArrayInfo((String)sequenceEntry.dynamicVariable(Compile.typedefInfo));
        } catch (NoSuchFieldException noSuchFieldException) {
            string3 = sequenceEntry.name();
        }
        int n2 = string3.indexOf(91);
        String string5 = string3.substring(n2);
        string3 = string3.substring(0, n2);
        SymtabEntry symtabEntry2 = (SymtabEntry)Util.symbolTable.get(string3.replace('.', '/'));
        if (symtabEntry2 != null && symtabEntry2 instanceof InterfaceEntry && ((InterfaceEntry)symtabEntry2).state() != null) {
            string3 = Util.javaName((InterfaceEntry)symtabEntry2);
        }
        string5 = string5.substring(2);
        printWriter.println(string + string2 + " = new " + string3 + '[' + string4 + ']' + string5 + ';');
        if (sequenceEntry.type() instanceof PrimitiveEntry) {
            if (sequenceEntry.type().name().equals("any") || sequenceEntry.type().name().equals("TypeCode") || sequenceEntry.type().name().equals("Principal")) {
                String string6 = "_o" + n;
                printWriter.println(string + "for (int " + string6 + " = 0;" + string6 + " < " + string2 + ".length; ++" + string6 + ')');
                printWriter.println(string + "  " + string2 + '[' + string6 + "] = istream.read_" + sequenceEntry.type().name() + " ();");
            } else {
                String string7 = string2;
                int n3 = string7.indexOf(32);
                if (n3 != -1) {
                    string7 = string7.substring(n3 + 1);
                }
                printWriter.println(string + "istream.read_" + Util.collapseName(symtabEntry.type().name()) + "_array (" + string7 + ", 0, " + string4 + ");");
            }
        } else if (symtabEntry.type() instanceof StringEntry) {
            String string8 = "_o" + n;
            printWriter.println(string + "for (int " + string8 + " = 0;" + string8 + " < " + string2 + ".length; ++" + string8 + ')');
            printWriter.println(string + "  " + string2 + '[' + string8 + "] = istream.read_" + sequenceEntry.type().name() + " ();");
        } else if (symtabEntry.type() instanceof SequenceEntry) {
            String string9 = "_o" + n;
            printWriter.println(string + "for (int " + string9 + " = 0;" + string9 + " < " + string2 + ".length; ++" + string9 + ')');
            printWriter.println(string + '{');
            n = ((JavaGenerator)((Object)sequenceEntry.type().generator())).read(n, string + "  ", string2 + '[' + string9 + ']', sequenceEntry.type(), printWriter);
            printWriter.println(string + '}');
        } else {
            String string10 = string2;
            int n4 = string10.indexOf(32);
            if (n4 != -1) {
                string10 = string10.substring(n4 + 1);
            }
            String string11 = "_o" + n;
            printWriter.println(string + "for (int " + string11 + " = 0;" + string11 + " < " + string10 + ".length; ++" + string11 + ')');
            printWriter.println(string + "  " + string10 + '[' + string11 + "] = " + Util.helperName(sequenceEntry.type(), true) + ".read (istream);");
        }
        return n;
    }

    @Override
    public int write(int n, String string, String string2, SymtabEntry symtabEntry, PrintWriter printWriter) {
        SequenceEntry sequenceEntry = (SequenceEntry)symtabEntry;
        if (sequenceEntry.maxSize() != null) {
            printWriter.println(string + "if (" + string2 + ".length > (" + Util.parseExpression(sequenceEntry.maxSize()) + "))");
            printWriter.println(string + "  throw new org.omg.CORBA.MARSHAL (0, org.omg.CORBA.CompletionStatus.COMPLETED_MAYBE);");
        }
        printWriter.println(string + "ostream.write_long (" + string2 + ".length);");
        if (symtabEntry.type() instanceof PrimitiveEntry) {
            if (symtabEntry.type().name().equals("any") || symtabEntry.type().name().equals("TypeCode") || symtabEntry.type().name().equals("Principal")) {
                String string3 = "_i" + n++;
                printWriter.println(string + "for (int " + string3 + " = 0;" + string3 + " < " + string2 + ".length; ++" + string3 + ')');
                printWriter.println(string + "  ostream.write_" + sequenceEntry.type().name() + " (" + string2 + '[' + string3 + "]);");
            } else {
                printWriter.println(string + "ostream.write_" + Util.collapseName(symtabEntry.type().name()) + "_array (" + string2 + ", 0, " + string2 + ".length);");
            }
        } else if (symtabEntry.type() instanceof StringEntry) {
            String string4 = "_i" + n++;
            printWriter.println(string + "for (int " + string4 + " = 0;" + string4 + " < " + string2 + ".length; ++" + string4 + ')');
            printWriter.println(string + "  ostream.write_" + sequenceEntry.type().name() + " (" + string2 + '[' + string4 + "]);");
        } else if (symtabEntry.type() instanceof SequenceEntry) {
            String string5 = "_i" + n++;
            printWriter.println(string + "for (int " + string5 + " = 0;" + string5 + " < " + string2 + ".length; ++" + string5 + ')');
            printWriter.println(string + '{');
            n = ((JavaGenerator)((Object)sequenceEntry.type().generator())).write(n, string + "  ", string2 + '[' + string5 + ']', sequenceEntry.type(), printWriter);
            printWriter.println(string + '}');
        } else {
            String string6 = "_i" + n++;
            printWriter.println(string + "for (int " + string6 + " = 0;" + string6 + " < " + string2 + ".length; ++" + string6 + ')');
            printWriter.println(string + "  " + Util.helperName(sequenceEntry.type(), true) + ".write (ostream, " + string2 + '[' + string6 + "]);");
        }
        return n;
    }
}

