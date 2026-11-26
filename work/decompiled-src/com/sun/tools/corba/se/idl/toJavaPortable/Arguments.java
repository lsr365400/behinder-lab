/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl.toJavaPortable;

import com.sun.tools.corba.se.idl.InvalidArgument;
import com.sun.tools.corba.se.idl.toJavaPortable.NameModifier;
import com.sun.tools.corba.se.idl.toJavaPortable.NameModifierImpl;
import java.io.File;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Properties;
import java.util.Vector;

public class Arguments
extends com.sun.tools.corba.se.idl.Arguments {
    public Hashtable packages = new Hashtable();
    public String separator = null;
    public static final int None = 0;
    public static final int Client = 1;
    public static final int Server = 2;
    public static final int All = 3;
    public int emit = 0;
    public boolean TIEServer = false;
    public boolean POAServer = true;
    public boolean LocalOptimization = false;
    public NameModifier skeletonNameModifier = null;
    public NameModifier tieNameModifier = null;
    public Hashtable packageTranslation = new Hashtable();
    public String targetDir = "";

    public Arguments() {
        this.corbaLevel = 2.4f;
    }

    @Override
    protected void parseOtherArgs(String[] stringArray, Properties properties) throws InvalidArgument {
        String string = null;
        String string2 = null;
        this.packages.put("CORBA", "org.omg");
        this.packageFromProps(properties);
        try {
            Vector vector = new Vector();
            for (int i = 0; i < stringArray.length; ++i) {
                String string3;
                String string4;
                String string5 = stringArray[i].toLowerCase();
                if (string5.charAt(0) != '-' && string5.charAt(0) != '/') {
                    throw new InvalidArgument(stringArray[i]);
                }
                if (string5.charAt(0) == '-') {
                    string5 = string5.substring(1);
                }
                if (string5.startsWith("f")) {
                    if (string5.equals("f")) {
                        string5 = 'f' + stringArray[++i].toLowerCase();
                    }
                    if (string5.equals("fclient")) {
                        this.emit = this.emit == 2 || this.emit == 3 ? 3 : 1;
                        continue;
                    }
                    if (string5.equals("fserver")) {
                        this.emit = this.emit == 1 || this.emit == 3 ? 3 : 2;
                        this.TIEServer = false;
                        continue;
                    }
                    if (string5.equals("fall")) {
                        this.emit = 3;
                        this.TIEServer = false;
                        continue;
                    }
                    if (string5.equals("fservertie")) {
                        this.emit = this.emit == 1 || this.emit == 3 ? 3 : 2;
                        this.TIEServer = true;
                        continue;
                    }
                    if (string5.equals("falltie")) {
                        this.emit = 3;
                        this.TIEServer = true;
                        continue;
                    }
                    i = this.collectUnknownArg(stringArray, i, vector);
                    continue;
                }
                if (string5.equals("pkgtranslate")) {
                    if (i + 2 >= stringArray.length) {
                        throw new InvalidArgument(stringArray[i]);
                    }
                    string4 = stringArray[++i];
                    string3 = stringArray[++i];
                    this.checkPackageNameValid(string4);
                    this.checkPackageNameValid(string3);
                    if (string4.equals("org") || string4.startsWith("org.omg")) {
                        throw new InvalidArgument(stringArray[i]);
                    }
                    string4 = string4.replace('.', '/');
                    string3 = string3.replace('.', '/');
                    this.packageTranslation.put(string4, string3);
                    continue;
                }
                if (string5.equals("pkgprefix")) {
                    if (i + 2 >= stringArray.length) {
                        throw new InvalidArgument(stringArray[i]);
                    }
                    string4 = stringArray[++i];
                    string3 = stringArray[++i];
                    this.checkPackageNameValid(string4);
                    this.checkPackageNameValid(string3);
                    this.packages.put(string4, string3);
                    continue;
                }
                if (string5.equals("td")) {
                    if (i + 1 >= stringArray.length) {
                        throw new InvalidArgument(stringArray[i]);
                    }
                    if ((string4 = stringArray[++i]).charAt(0) == '-') {
                        throw new InvalidArgument(stringArray[i - 1]);
                    }
                    this.targetDir = string4.replace('/', File.separatorChar);
                    if (this.targetDir.charAt(this.targetDir.length() - 1) == File.separatorChar) continue;
                    this.targetDir = this.targetDir + File.separatorChar;
                    continue;
                }
                if (string5.equals("sep")) {
                    if (i + 1 >= stringArray.length) {
                        throw new InvalidArgument(stringArray[i]);
                    }
                    this.separator = stringArray[++i];
                    continue;
                }
                if (string5.equals("oldimplbase")) {
                    this.POAServer = false;
                    continue;
                }
                if (string5.equals("skeletonname")) {
                    if (i + 1 >= stringArray.length) {
                        throw new InvalidArgument(stringArray[i]);
                    }
                    string = stringArray[++i];
                    continue;
                }
                if (string5.equals("tiename")) {
                    if (i + 1 >= stringArray.length) {
                        throw new InvalidArgument(stringArray[i]);
                    }
                    string2 = stringArray[++i];
                    continue;
                }
                if (string5.equals("localoptimization")) {
                    this.LocalOptimization = true;
                    continue;
                }
                i = this.collectUnknownArg(stringArray, i, vector);
            }
            if (vector.size() > 0) {
                Object[] objectArray = new String[vector.size()];
                vector.copyInto(objectArray);
                super.parseOtherArgs((String[])objectArray, properties);
            }
            this.setDefaultEmitter();
            this.setNameModifiers(string, string2);
        } catch (ArrayIndexOutOfBoundsException arrayIndexOutOfBoundsException) {
            throw new InvalidArgument(stringArray[stringArray.length - 1]);
        }
    }

    protected int collectUnknownArg(String[] stringArray, int n, Vector vector) {
        vector.addElement(stringArray[n]);
        ++n;
        while (n < stringArray.length && stringArray[n].charAt(0) != '-' && stringArray[n].charAt(0) != '/') {
            vector.addElement(stringArray[n++]);
        }
        return --n;
    }

    protected void packageFromProps(Properties properties) throws InvalidArgument {
        Enumeration<?> enumeration = properties.propertyNames();
        while (enumeration.hasMoreElements()) {
            String string = (String)enumeration.nextElement();
            if (!string.startsWith("PkgPrefix.")) continue;
            String string2 = string.substring(10);
            String string3 = properties.getProperty(string);
            this.checkPackageNameValid(string3);
            this.checkPackageNameValid(string2);
            this.packages.put(string2, string3);
        }
    }

    protected void setDefaultEmitter() {
        if (this.emit == 0) {
            this.emit = 1;
        }
    }

    protected void setNameModifiers(String string, String string2) {
        if (this.emit > 1) {
            String string3 = string != null ? string : (this.POAServer ? "%POA" : "_%ImplBase");
            String string4 = string2 != null ? string2 : (this.POAServer ? "%POATie" : "%_Tie");
            this.skeletonNameModifier = new NameModifierImpl(string3);
            this.tieNameModifier = new NameModifierImpl(string4);
        }
    }

    private void checkPackageNameValid(String string) throws InvalidArgument {
        if (string.charAt(0) == '.') {
            throw new InvalidArgument(string);
        }
        for (int i = 0; i < string.length(); ++i) {
            if (!(string.charAt(i) == '.' ? i == string.length() - 1 || !Character.isJavaIdentifierStart(string.charAt(++i)) : !Character.isJavaIdentifierPart(string.charAt(i)))) continue;
            throw new InvalidArgument(string);
        }
    }
}

