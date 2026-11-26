/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

public interface InterfaceType {
    public static final int NORMAL = 0;
    public static final int ABSTRACT = 1;
    public static final int LOCAL = 2;
    public static final int LOCALSERVANT = 3;
    public static final int LOCAL_SIGNATURE_ONLY = 4;

    public int getInterfaceType();

    public void setInterfaceType(int var1);
}

