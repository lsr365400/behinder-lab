/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.TypedefEntry;

public class InterfaceState {
    public static final int Private = 0;
    public static final int Protected = 1;
    public static final int Public = 2;
    public int modifier = 2;
    public TypedefEntry entry = null;

    public InterfaceState(int n, TypedefEntry typedefEntry) {
        this.modifier = n;
        this.entry = typedefEntry;
        if (this.modifier < 0 || this.modifier > 2) {
            this.modifier = 2;
        }
    }
}

