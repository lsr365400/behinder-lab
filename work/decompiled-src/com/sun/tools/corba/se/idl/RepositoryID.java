/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

public class RepositoryID {
    private String _id;

    public RepositoryID() {
        this._id = "";
    }

    public RepositoryID(String string) {
        this._id = string;
    }

    public String ID() {
        return this._id;
    }

    public Object clone() {
        return new RepositoryID(this._id);
    }

    public String toString() {
        return this.ID();
    }

    public static boolean hasValidForm(String string) {
        return string != null && string.indexOf(58) > 0;
    }
}

