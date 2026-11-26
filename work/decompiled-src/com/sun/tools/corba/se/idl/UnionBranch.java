/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.TypedefEntry;
import java.util.Vector;

public class UnionBranch {
    public TypedefEntry typedef;
    public Vector labels = new Vector();
    public boolean isDefault = false;
}

