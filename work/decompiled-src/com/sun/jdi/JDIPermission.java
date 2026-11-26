/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import java.security.BasicPermission;
import jdk.Exported;

@Exported
public final class JDIPermission
extends BasicPermission {
    private static final long serialVersionUID = -6988461416938786271L;

    public JDIPermission(String string) {
        super(string);
        if (!string.equals("virtualMachineManager")) {
            throw new IllegalArgumentException("name: " + string);
        }
    }

    public JDIPermission(String string, String string2) throws IllegalArgumentException {
        super(string);
        if (!string.equals("virtualMachineManager")) {
            throw new IllegalArgumentException("name: " + string);
        }
        if (string2 != null && string2.length() > 0) {
            throw new IllegalArgumentException("actions: " + string2);
        }
    }
}

