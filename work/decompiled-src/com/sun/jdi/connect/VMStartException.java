/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.connect;

import jdk.Exported;

@Exported
public class VMStartException
extends Exception {
    private static final long serialVersionUID = 6408644824640801020L;
    Process process;

    public VMStartException(Process process) {
        this.process = process;
    }

    public VMStartException(String string, Process process) {
        super(string);
        this.process = process;
    }

    public Process process() {
        return this.process;
    }
}

