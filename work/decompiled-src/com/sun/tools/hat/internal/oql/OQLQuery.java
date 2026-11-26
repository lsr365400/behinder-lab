/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.oql;

class OQLQuery {
    String selectExpr;
    boolean isInstanceOf;
    String className;
    String identifier;
    String whereExpr;

    OQLQuery(String string, boolean bl, String string2, String string3, String string4) {
        this.selectExpr = string;
        this.isInstanceOf = bl;
        this.className = string2;
        this.identifier = string3;
        this.whereExpr = string4;
    }
}

