/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.classfile;

public class ConstantPoolException
extends Exception {
    private static final long serialVersionUID = -2324397349644754565L;
    public final int index;

    ConstantPoolException(int n) {
        this.index = n;
    }
}

