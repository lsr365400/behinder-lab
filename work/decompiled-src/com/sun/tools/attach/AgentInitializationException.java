/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.attach;

import jdk.Exported;

@Exported
public class AgentInitializationException
extends Exception {
    static final long serialVersionUID = -1508756333332806353L;
    private int returnValue;

    public AgentInitializationException() {
        this.returnValue = 0;
    }

    public AgentInitializationException(String string) {
        super(string);
        this.returnValue = 0;
    }

    public AgentInitializationException(String string, int n) {
        super(string);
        this.returnValue = n;
    }

    public int returnValue() {
        return this.returnValue;
    }
}

