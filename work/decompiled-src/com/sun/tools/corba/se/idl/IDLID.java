/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.RepositoryID;

public class IDLID
extends RepositoryID {
    private String _prefix;
    private String _name;
    private String _version;

    public IDLID() {
        this._prefix = "";
        this._name = "";
        this._version = "1.0";
    }

    public IDLID(String string, String string2, String string3) {
        this._prefix = string;
        this._name = string2;
        this._version = string3;
    }

    @Override
    public String ID() {
        if (this._prefix.equals("")) {
            return "IDL:" + this._name + ':' + this._version;
        }
        return "IDL:" + this._prefix + '/' + this._name + ':' + this._version;
    }

    public String prefix() {
        return this._prefix;
    }

    void prefix(String string) {
        this._prefix = string == null ? "" : string;
    }

    public String name() {
        return this._name;
    }

    void name(String string) {
        this._name = string == null ? "" : string;
    }

    public String version() {
        return this._version;
    }

    void version(String string) {
        this._version = string == null ? "" : string;
    }

    void appendToName(String string) {
        if (string != null) {
            this._name = this._name.equals("") ? string : this._name + '/' + string;
        }
    }

    void replaceName(String string) {
        int n;
        this._name = string == null ? "" : ((n = this._name.lastIndexOf(47)) < 0 ? string : this._name.substring(0, n + 1) + string);
    }

    @Override
    public Object clone() {
        return new IDLID(this._prefix, this._name, this._version);
    }
}

