/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.MethodEntry;
import com.sun.tools.corba.se.idl.ValueBoxEntry;
import com.sun.tools.corba.se.idl.ValueEntry;
import com.sun.tools.corba.se.idl.toJavaPortable.Helper;
import com.sun.tools.corba.se.idl.toJavaPortable.MethodGen24;
import com.sun.tools.corba.se.idl.toJavaPortable.Util;
import java.util.Vector;

public class Helper24
extends Helper {
    @Override
    protected void writeHeading() {
        Util.writePackage(this.stream, this.entry, (short)2);
        Util.writeProlog(this.stream, this.stream.name());
        if (this.entry.comment() != null) {
            this.entry.comment().generate("", this.stream);
        }
        if (this.entry instanceof ValueBoxEntry) {
            this.stream.print("public final class " + this.helperClass);
            this.stream.println(" implements org.omg.CORBA.portable.BoxedValueHelper");
        } else {
            this.stream.println("abstract public class " + this.helperClass);
        }
        this.stream.println('{');
    }

    @Override
    protected void writeInstVars() {
        this.stream.println("  private static String  _id = \"" + Util.stripLeadingUnderscoresFromID(this.entry.repositoryID().ID()) + "\";");
        if (this.entry instanceof ValueEntry) {
            this.stream.println();
            if (this.entry instanceof ValueBoxEntry) {
                this.stream.println("  private static " + this.helperClass + " _instance = new " + this.helperClass + " ();");
                this.stream.println();
            }
        }
        this.stream.println();
    }

    @Override
    protected void writeValueHelperInterface() {
        if (this.entry instanceof ValueBoxEntry) {
            this.writeGetID();
        } else if (this.entry instanceof ValueEntry) {
            this.writeHelperFactories();
        }
    }

    protected void writeHelperFactories() {
        Vector vector = ((ValueEntry)this.entry).initializers();
        if (vector != null) {
            this.stream.println();
            for (int i = 0; i < vector.size(); ++i) {
                MethodEntry methodEntry = (MethodEntry)vector.elementAt(i);
                methodEntry.valueMethod(true);
                ((MethodGen24)methodEntry.generator()).helperFactoryMethod(this.symbolTable, methodEntry, this.entry, this.stream);
            }
        }
    }

    @Override
    protected void writeCtors() {
        if (this.entry instanceof ValueBoxEntry) {
            this.stream.println("  public " + this.helperClass + "()");
            this.stream.println("  {");
            this.stream.println("  }");
            this.stream.println();
        }
    }
}

