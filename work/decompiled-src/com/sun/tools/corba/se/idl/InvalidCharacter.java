/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.corba.se.idl;

import com.sun.tools.corba.se.idl.Util;
import java.io.IOException;

public class InvalidCharacter
extends IOException {
    private String message = null;

    public InvalidCharacter(String string, String string2, int n, int n2, char c) {
        Object[] objectArray;
        String string3 = "^";
        if (n2 > 1) {
            objectArray = new byte[n2 - 1];
            for (int i = 0; i < n2 - 1; ++i) {
                objectArray[i] = 32;
            }
            string3 = new String((byte[])objectArray) + string3;
        }
        objectArray = new String[]{string, Integer.toString(n), "" + c, Integer.toString(c), string2, string3};
        this.message = Util.getMessage("InvalidCharacter.1", (String[])objectArray);
    }

    @Override
    public String getMessage() {
        return this.message;
    }
}

