/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.MethodEntry;
import com.sun.tools.corba.se.idl.ParameterEntry;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.toJavaPortable.MethodGen;
import com.sun.tools.corba.se.idl.toJavaPortable.Util;
import java.io.PrintWriter;
import java.util.Enumeration;
import java.util.Hashtable;

public class MethodGen24
extends MethodGen {
    protected void writeParmList(MethodEntry methodEntry, boolean bl, PrintWriter printWriter) {
        boolean bl2 = true;
        Enumeration enumeration = methodEntry.parameters().elements();
        while (enumeration.hasMoreElements()) {
            if (bl2) {
                bl2 = false;
            } else {
                printWriter.print(", ");
            }
            ParameterEntry parameterEntry = (ParameterEntry)enumeration.nextElement();
            if (bl) {
                this.writeParmType(parameterEntry.type(), parameterEntry.passType());
                printWriter.print(' ');
            }
            printWriter.print(parameterEntry.name());
        }
    }

    protected void helperFactoryMethod(Hashtable hashtable, MethodEntry methodEntry, SymtabEntry symtabEntry, PrintWriter printWriter) {
        this.symbolTable = hashtable;
        this.m = methodEntry;
        this.stream = printWriter;
        String string = methodEntry.name();
        String string2 = Util.javaName(symtabEntry);
        String string3 = string2 + "ValueFactory";
        printWriter.print("  public static " + string2 + " " + string + " (org.omg.CORBA.ORB $orb");
        if (!methodEntry.parameters().isEmpty()) {
            printWriter.print(", ");
        }
        this.writeParmList(methodEntry, true, printWriter);
        printWriter.println(")");
        printWriter.println("  {");
        printWriter.println("    try {");
        printWriter.println("      " + string3 + " $factory = (" + string3 + ")");
        printWriter.println("          ((org.omg.CORBA_2_3.ORB) $orb).lookup_value_factory(id());");
        printWriter.print("      return $factory." + string + " (");
        this.writeParmList(methodEntry, false, printWriter);
        printWriter.println(");");
        printWriter.println("    } catch (ClassCastException $ex) {");
        printWriter.println("      throw new org.omg.CORBA.BAD_PARAM ();");
        printWriter.println("    }");
        printWriter.println("  }");
        printWriter.println();
    }

    protected void abstractMethod(Hashtable hashtable, MethodEntry methodEntry, PrintWriter printWriter) {
        this.symbolTable = hashtable;
        this.m = methodEntry;
        this.stream = printWriter;
        if (methodEntry.comment() != null) {
            methodEntry.comment().generate("  ", printWriter);
        }
        printWriter.print("  ");
        printWriter.print("public abstract ");
        this.writeMethodSignature();
        printWriter.println(";");
        printWriter.println();
    }

    protected void defaultFactoryMethod(Hashtable hashtable, MethodEntry methodEntry, PrintWriter printWriter) {
        this.symbolTable = hashtable;
        this.m = methodEntry;
        this.stream = printWriter;
        String string = methodEntry.container().name();
        printWriter.println();
        if (methodEntry.comment() != null) {
            methodEntry.comment().generate("  ", printWriter);
        }
        printWriter.print("  public " + string + " " + methodEntry.name() + " (");
        this.writeParmList(methodEntry, true, printWriter);
        printWriter.println(")");
        printWriter.println("  {");
        printWriter.print("    return new " + string + "Impl (");
        this.writeParmList(methodEntry, false, printWriter);
        printWriter.println(");");
        printWriter.println("  }");
    }

    @Override
    protected void writeMethodSignature() {
        if (this.m.type() == null) {
            if (this.isValueInitializer()) {
                this.stream.print(this.m.container().name());
            } else {
                this.stream.print("void");
            }
        } else {
            this.stream.print(Util.javaName(this.m.type()));
        }
        this.stream.print(' ' + this.m.name() + " (");
        boolean bl = true;
        Enumeration enumeration = this.m.parameters().elements();
        while (enumeration.hasMoreElements()) {
            if (bl) {
                bl = false;
            } else {
                this.stream.print(", ");
            }
            ParameterEntry parameterEntry = (ParameterEntry)enumeration.nextElement();
            this.writeParmType(parameterEntry.type(), parameterEntry.passType());
            this.stream.print(' ' + parameterEntry.name());
        }
        if (this.m.contexts().size() > 0) {
            if (!bl) {
                this.stream.print(", ");
            }
            this.stream.print("org.omg.CORBA.Context $context");
        }
        if (this.m.exceptions().size() > 0) {
            this.stream.print(") throws ");
            enumeration = this.m.exceptions().elements();
            bl = true;
            while (enumeration.hasMoreElements()) {
                if (bl) {
                    bl = false;
                } else {
                    this.stream.print(", ");
                }
                this.stream.print(Util.javaName((SymtabEntry)enumeration.nextElement()));
            }
        } else {
            this.stream.print(')');
        }
    }

    @Override
    protected void interfaceMethod(Hashtable hashtable, MethodEntry methodEntry, PrintWriter printWriter) {
        this.symbolTable = hashtable;
        this.m = methodEntry;
        this.stream = printWriter;
        if (methodEntry.comment() != null) {
            methodEntry.comment().generate("  ", printWriter);
        }
        printWriter.print("  ");
        this.writeMethodSignature();
        printWriter.println(";");
    }
}

