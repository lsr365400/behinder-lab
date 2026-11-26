/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Util;

public class InvalidArgument
extends Exception {
    private String message = null;

    public InvalidArgument(String string) {
        this.message = Util.getMessage("InvalidArgument.1", string) + "\n\n" + Util.getMessage("usage");
    }

    public InvalidArgument() {
        this.message = Util.getMessage("InvalidArgument.2") + "\n\n" + Util.getMessage("usage");
    }

    @Override
    public String getMessage() {
        return this.message;
    }
}

