/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.AttributeEntry;
import com.sun.tools.corba.se.idl.GenFileStream;
import com.sun.tools.corba.se.idl.InterfaceEntry;
import com.sun.tools.corba.se.idl.InterfaceState;
import com.sun.tools.corba.se.idl.MethodEntry;
import com.sun.tools.corba.se.idl.PrimitiveEntry;
import com.sun.tools.corba.se.idl.SequenceEntry;
import com.sun.tools.corba.se.idl.StringEntry;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.TypedefEntry;
import com.sun.tools.corba.se.idl.ValueEntry;
import com.sun.tools.corba.se.idl.toJavaPortable.AttributeGen24;
import com.sun.tools.corba.se.idl.toJavaPortable.Compile;
import com.sun.tools.corba.se.idl.toJavaPortable.Factories;
import com.sun.tools.corba.se.idl.toJavaPortable.JavaGenerator;
import com.sun.tools.corba.se.idl.toJavaPortable.MethodGen24;
import com.sun.tools.corba.se.idl.toJavaPortable.Util;
import com.sun.tools.corba.se.idl.toJavaPortable.ValueGen;
import java.io.PrintWriter;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;

public class ValueGen24
extends ValueGen {
    @Override
    protected void writeConstructor() {
    }

    @Override
    public void helperWrite(SymtabEntry symtabEntry, PrintWriter printWriter) {
        printWriter.println("    ((org.omg.CORBA_2_3.portable.OutputStream) ostream).write_value (value, id ());");
    }

    @Override
    public void helperRead(String string, SymtabEntry symtabEntry, PrintWriter printWriter) {
        printWriter.println("    return (" + string + ")((org.omg.CORBA_2_3.portable.InputStream) istream).read_value (id ());");
    }

    @Override
    protected void writeInitializers() {
    }

    @Override
    protected void writeTruncatable() {
        if (!this.v.isAbstract()) {
            this.stream.println("  private static String[] _truncatable_ids = {");
            this.stream.print("    " + Util.helperName(this.v, true) + ".id ()");
            ValueEntry valueEntry = this.v;
            while (valueEntry.isSafe()) {
                this.stream.println(",");
                ValueEntry valueEntry2 = (ValueEntry)valueEntry.derivedFrom().elementAt(0);
                this.stream.print("    \"" + Util.stripLeadingUnderscoresFromID(valueEntry2.repositoryID().ID()) + "\"");
                valueEntry = valueEntry2;
            }
            this.stream.println();
            this.stream.println("  };");
            this.stream.println();
            this.stream.println("  public String[] _truncatable_ids() {");
            this.stream.println("    return _truncatable_ids;");
            this.stream.println("  }");
            this.stream.println();
        }
    }

    @Override
    protected void writeHeading() {
        ImplStreamWriter implStreamWriter = new ImplStreamWriter();
        Util.writePackage(this.stream, this.v);
        Util.writeProlog(this.stream, ((GenFileStream)this.stream).name());
        if (this.v.comment() != null) {
            this.v.comment().generate("", this.stream);
        }
        if (this.v.isAbstract()) {
            this.writeAbstract();
            return;
        }
        this.stream.print("public abstract class " + this.v.name());
        SymtabEntry symtabEntry = (SymtabEntry)this.v.derivedFrom().elementAt(0);
        String string = Util.javaName(symtabEntry);
        boolean bl = false;
        if (string.equals("java.io.Serializable")) {
            if (this.v.isCustom()) {
                implStreamWriter.writeClassName("org.omg.CORBA.portable.CustomValue");
                bl = true;
            } else {
                implStreamWriter.writeClassName("org.omg.CORBA.portable.StreamableValue");
            }
        } else if (!((ValueEntry)symtabEntry).isAbstract()) {
            this.stream.print(" extends " + string);
        }
        for (int i = 0; i < this.v.derivedFrom().size(); ++i) {
            symtabEntry = (SymtabEntry)this.v.derivedFrom().elementAt(i);
            if (!((ValueEntry)symtabEntry).isAbstract()) continue;
            implStreamWriter.writeClassName(Util.javaName(symtabEntry));
        }
        Enumeration enumeration = this.v.supports().elements();
        while (enumeration.hasMoreElements()) {
            InterfaceEntry interfaceEntry = (InterfaceEntry)enumeration.nextElement();
            String string2 = Util.javaName(interfaceEntry);
            if (!interfaceEntry.isAbstract()) {
                string2 = string2 + "Operations";
            }
            implStreamWriter.writeClassName(string2);
        }
        if (this.v.isCustom() && !bl) {
            implStreamWriter.writeClassName("org.omg.CORBA.portable.CustomValue");
        }
        this.stream.println();
        this.stream.println("{");
    }

    @Override
    protected void writeMembers() {
        if (this.v.state() == null) {
            return;
        }
        for (int i = 0; i < this.v.state().size(); ++i) {
            InterfaceState interfaceState = (InterfaceState)this.v.state().elementAt(i);
            TypedefEntry typedefEntry = interfaceState.entry;
            Util.fillInfo(typedefEntry);
            if (typedefEntry.comment() != null) {
                typedefEntry.comment().generate(" ", this.stream);
            }
            String string = "  ";
            string = interfaceState.modifier == 2 ? "  public " : "  protected ";
            Util.writeInitializer(string, typedefEntry.name(), "", typedefEntry, this.stream);
        }
        this.stream.println();
    }

    @Override
    protected void writeMethods() {
        Enumeration enumeration = this.v.contained().elements();
        while (enumeration.hasMoreElements()) {
            MethodEntry methodEntry;
            SymtabEntry symtabEntry = (SymtabEntry)enumeration.nextElement();
            if (symtabEntry instanceof AttributeEntry) {
                methodEntry = (AttributeEntry)symtabEntry;
                ((AttributeGen24)((AttributeEntry)methodEntry).generator()).abstractMethod(this.symbolTable, methodEntry, this.stream);
                continue;
            }
            if (symtabEntry instanceof MethodEntry) {
                methodEntry = (MethodEntry)symtabEntry;
                ((MethodGen24)methodEntry.generator()).abstractMethod(this.symbolTable, methodEntry, this.stream);
                continue;
            }
            if (symtabEntry instanceof TypedefEntry) {
                symtabEntry.type().generate(this.symbolTable, this.stream);
            }
            symtabEntry.generate(this.symbolTable, this.stream);
        }
        if (this.v.isAbstract()) {
            return;
        }
        if (!this.v.isCustom() && !this.v.isAbstract()) {
            this.writeStreamableMethods();
        }
    }

    @Override
    public int read(int n, String string, String string2, SymtabEntry symtabEntry, PrintWriter printWriter) {
        Object object;
        Vector vector = ((ValueEntry)symtabEntry).derivedFrom();
        if (vector != null && vector.size() != 0) {
            object = (ValueEntry)vector.elementAt(0);
            if (object == null) {
                return n;
            }
            if (!((InterfaceEntry)object).isAbstract() && !Util.javaQualifiedName((SymtabEntry)object).equals("java.io.Serializable")) {
                printWriter.println(string + "super._read (istream);");
            }
        }
        int n2 = (object = ((ValueEntry)symtabEntry).state()) == null ? 0 : ((Vector)object).size();
        for (int i = 0; i < n2; ++i) {
            TypedefEntry typedefEntry = ((InterfaceState)((Vector)object).elementAt((int)i)).entry;
            String string3 = typedefEntry.name();
            SymtabEntry symtabEntry2 = typedefEntry.type();
            if (symtabEntry2 instanceof PrimitiveEntry || symtabEntry2 instanceof TypedefEntry || symtabEntry2 instanceof SequenceEntry || symtabEntry2 instanceof StringEntry || !typedefEntry.arrayInfo().isEmpty()) {
                n = ((JavaGenerator)((Object)typedefEntry.generator())).read(n, string, string2 + '.' + string3, typedefEntry, printWriter);
                continue;
            }
            printWriter.println(string + string2 + '.' + string3 + " = " + Util.helperName(symtabEntry2, true) + ".read (istream);");
        }
        return n;
    }

    @Override
    public int write(int n, String string, String string2, SymtabEntry symtabEntry, PrintWriter printWriter) {
        Object object;
        Vector vector = ((ValueEntry)symtabEntry).derivedFrom();
        if (vector != null && vector.size() != 0) {
            object = (ValueEntry)vector.elementAt(0);
            if (object == null) {
                return n;
            }
            if (!((InterfaceEntry)object).isAbstract() && !Util.javaQualifiedName((SymtabEntry)object).equals("java.io.Serializable")) {
                printWriter.println(string + "super._write (ostream);");
            }
        }
        int n2 = (object = ((ValueEntry)symtabEntry).state()) == null ? 0 : ((Vector)object).size();
        for (int i = 0; i < n2; ++i) {
            TypedefEntry typedefEntry = ((InterfaceState)((Vector)object).elementAt((int)i)).entry;
            String string3 = typedefEntry.name();
            SymtabEntry symtabEntry2 = typedefEntry.type();
            if (symtabEntry2 instanceof PrimitiveEntry || symtabEntry2 instanceof TypedefEntry || symtabEntry2 instanceof SequenceEntry || symtabEntry2 instanceof StringEntry || !typedefEntry.arrayInfo().isEmpty()) {
                n = ((JavaGenerator)((Object)typedefEntry.generator())).write(n, string, string2 + '.' + string3, typedefEntry, printWriter);
                continue;
            }
            printWriter.println(string + Util.helperName(symtabEntry2, true) + ".write (ostream, " + string2 + '.' + string3 + ");");
        }
        return n;
    }

    @Override
    public void generate(Hashtable hashtable, ValueEntry valueEntry, PrintWriter printWriter) {
        this.symbolTable = hashtable;
        this.v = valueEntry;
        this.init();
        this.openStream();
        if (this.stream == null) {
            return;
        }
        this.generateTie();
        this.generateHelper();
        this.generateHolder();
        if (!valueEntry.isAbstract()) {
            this.generateValueFactory();
            this.generateDefaultFactory();
        }
        this.writeHeading();
        this.writeBody();
        this.writeClosing();
        this.closeStream();
    }

    protected void generateValueFactory() {
        ((Factories)Compile.compiler.factories()).valueFactory().generate(this.symbolTable, this.v);
    }

    protected void generateDefaultFactory() {
        ((Factories)Compile.compiler.factories()).defaultFactory().generate(this.symbolTable, this.v);
    }

    class ImplStreamWriter {
        private boolean isImplementsWritten = false;

        ImplStreamWriter() {
        }

        public void writeClassName(String string) {
            if (!this.isImplementsWritten) {
                ValueGen24.this.stream.print(" implements ");
                this.isImplementsWritten = true;
            } else {
                ValueGen24.this.stream.print(", ");
            }
            ValueGen24.this.stream.print(string);
        }
    }
}

