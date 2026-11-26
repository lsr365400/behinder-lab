/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.IncludeEntry;
import com.sun.tools.corba.se.idl.InterfaceEntry;
import com.sun.tools.corba.se.idl.InterfaceState;
import com.sun.tools.corba.se.idl.InvalidArgument;
import com.sun.tools.corba.se.idl.ModuleEntry;
import com.sun.tools.corba.se.idl.PrimitiveEntry;
import com.sun.tools.corba.se.idl.SequenceEntry;
import com.sun.tools.corba.se.idl.StructEntry;
import com.sun.tools.corba.se.idl.SymtabEntry;
import com.sun.tools.corba.se.idl.SymtabFactory;
import com.sun.tools.corba.se.idl.TypedefEntry;
import com.sun.tools.corba.se.idl.UnionBranch;
import com.sun.tools.corba.se.idl.UnionEntry;
import com.sun.tools.corba.se.idl.toJavaPortable.Arguments;
import com.sun.tools.corba.se.idl.toJavaPortable.Factories;
import com.sun.tools.corba.se.idl.toJavaPortable.Util;
import java.io.IOException;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;

public class Compile
extends com.sun.tools.corba.se.idl.Compile {
    public Factories _factories = new Factories();
    ModuleEntry org;
    ModuleEntry omg;
    ModuleEntry corba;
    InterfaceEntry object;
    public Vector importTypes = new Vector();
    public SymtabFactory factory;
    public static int typedefInfo;
    public Hashtable list = new Hashtable();
    public static Compile compiler;

    public static void main(String[] stringArray) {
        compiler = new Compile();
        compiler.start(stringArray);
    }

    @Override
    public void start(String[] stringArray) {
        try {
            Util.registerMessageFile("com/sun/tools/corba/se/idl/toJavaPortable/toJavaPortable.prp");
            this.init(stringArray);
            if (this.arguments.versionRequest) {
                this.displayVersion();
            } else {
                this.preParse();
                Enumeration enumeration = this.parse();
                if (enumeration != null) {
                    this.preEmit(enumeration);
                    this.generate();
                }
            }
        } catch (InvalidArgument invalidArgument) {
            System.err.println(invalidArgument);
        } catch (IOException iOException) {
            System.err.println(iOException);
        }
    }

    protected Compile() {
        this.factory = this.factories().symtabFactory();
    }

    @Override
    protected com.sun.tools.corba.se.idl.Factories factories() {
        return this._factories;
    }

    protected void preParse() {
        Util.setSymbolTable(this.symbolTable);
        Util.setPackageTranslation(((Arguments)this.arguments).packageTranslation);
        this.org = this.factory.moduleEntry();
        this.org.emit(false);
        this.org.name("org");
        this.org.container(null);
        this.omg = this.factory.moduleEntry();
        this.omg.emit(false);
        this.omg.name("omg");
        this.omg.module("org");
        this.omg.container(this.org);
        this.org.addContained(this.omg);
        this.corba = this.factory.moduleEntry();
        this.corba.emit(false);
        this.corba.name("CORBA");
        this.corba.module("org/omg");
        this.corba.container(this.omg);
        this.omg.addContained(this.corba);
        this.symbolTable.put("org", this.org);
        this.symbolTable.put("org/omg", this.omg);
        this.symbolTable.put("org/omg/CORBA", this.corba);
        this.object = (InterfaceEntry)this.symbolTable.get("Object");
        this.object.module("org/omg/CORBA");
        this.object.container(this.corba);
        this.symbolTable.put("org/omg/CORBA/Object", this.object);
        PrimitiveEntry primitiveEntry = this.factory.primitiveEntry();
        primitiveEntry.name("TypeCode");
        primitiveEntry.module("org/omg/CORBA");
        primitiveEntry.container(this.corba);
        this.symbolTable.put("org/omg/CORBA/TypeCode", primitiveEntry);
        this.symbolTable.put("CORBA/TypeCode", primitiveEntry);
        this.overrideNames.put("CORBA/TypeCode", "org/omg/CORBA/TypeCode");
        this.overrideNames.put("org/omg/CORBA/TypeCode", "CORBA/TypeCode");
        primitiveEntry = this.factory.primitiveEntry();
        primitiveEntry.name("Principal");
        primitiveEntry.module("org/omg/CORBA");
        primitiveEntry.container(this.corba);
        this.symbolTable.put("org/omg/CORBA/Principle", primitiveEntry);
        this.symbolTable.put("CORBA/Principal", primitiveEntry);
        this.overrideNames.put("CORBA/Principal", "org/omg/CORBA/Principal");
        this.overrideNames.put("org/omg/CORBA/Principal", "CORBA/Principal");
        this.overrideNames.put("TRUE", "true");
        this.overrideNames.put("FALSE", "false");
        this.symbolTable.put("CORBA", this.corba);
        this.overrideNames.put("CORBA", "org/omg/CORBA");
        this.overrideNames.put("org/omg/CORBA", "CORBA");
    }

    protected void preEmit(Enumeration enumeration) {
        SymtabEntry symtabEntry;
        typedefInfo = SymtabEntry.getVariableKey();
        Hashtable hashtable = (Hashtable)this.symbolTable.clone();
        Enumeration enumeration2 = hashtable.elements();
        while (enumeration2.hasMoreElements()) {
            symtabEntry = (SymtabEntry)enumeration2.nextElement();
            this.preEmitSTElement(symtabEntry);
        }
        enumeration2 = this.symbolTable.elements();
        while (enumeration2.hasMoreElements()) {
            Enumeration enumeration3;
            symtabEntry = (SymtabEntry)enumeration2.nextElement();
            if (symtabEntry instanceof TypedefEntry || symtabEntry instanceof SequenceEntry) {
                Util.fillInfo(symtabEntry);
            } else if (symtabEntry instanceof StructEntry) {
                enumeration3 = ((StructEntry)symtabEntry).members().elements();
                while (enumeration3.hasMoreElements()) {
                    Util.fillInfo((SymtabEntry)enumeration3.nextElement());
                }
            } else if (symtabEntry instanceof InterfaceEntry && ((InterfaceEntry)symtabEntry).state() != null) {
                enumeration3 = ((InterfaceEntry)symtabEntry).state().elements();
                while (enumeration3.hasMoreElements()) {
                    Util.fillInfo(((InterfaceState)enumeration3.nextElement()).entry);
                }
            } else if (symtabEntry instanceof UnionEntry) {
                enumeration3 = ((UnionEntry)symtabEntry).branches().elements();
                while (enumeration3.hasMoreElements()) {
                    Util.fillInfo(((UnionBranch)enumeration3.nextElement()).typedef);
                }
            }
            if (!symtabEntry.module().equals("") || symtabEntry instanceof ModuleEntry || symtabEntry instanceof IncludeEntry || symtabEntry instanceof PrimitiveEntry) continue;
            this.importTypes.addElement(symtabEntry);
        }
        while (enumeration.hasMoreElements()) {
            symtabEntry = (SymtabEntry)enumeration.nextElement();
            this.preEmitELElement(symtabEntry);
        }
    }

    protected void preEmitSTElement(SymtabEntry symtabEntry) {
        String string;
        Hashtable hashtable = ((Arguments)this.arguments).packages;
        if (hashtable.size() > 0 && (string = (String)hashtable.get(symtabEntry.fullName())) != null) {
            String string2 = null;
            SymtabEntry symtabEntry2 = null;
            SymtabEntry symtabEntry3 = null;
            while (string != null) {
                int n = string.indexOf(46);
                if (n < 0) {
                    string2 = string;
                    string = null;
                } else {
                    string2 = string.substring(0, n);
                    string = string.substring(n + 1);
                }
                String string3 = symtabEntry3 == null ? string2 : symtabEntry3.fullName() + '/' + string2;
                symtabEntry2 = (ModuleEntry)this.symbolTable.get(string3);
                if (symtabEntry2 == null) {
                    symtabEntry2 = this.factory.moduleEntry();
                    symtabEntry2.name(string2);
                    symtabEntry2.container(symtabEntry3);
                    if (symtabEntry3 != null) {
                        symtabEntry2.module(symtabEntry3.fullName());
                    }
                    this.symbolTable.put(string2, symtabEntry2);
                }
                symtabEntry3 = symtabEntry2;
            }
            symtabEntry.module(symtabEntry2.fullName());
            symtabEntry.container(symtabEntry2);
        }
    }

    protected void preEmitELElement(SymtabEntry symtabEntry) {
    }

    static {
        compiler = null;
    }
}

