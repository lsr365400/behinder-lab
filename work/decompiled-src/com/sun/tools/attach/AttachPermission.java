/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.attach;

import java.security.BasicPermission;
import jdk.Exported;

@Exported
public final class AttachPermission
extends BasicPermission {
    static final long serialVersionUID = -4619447669752976181L;

    public AttachPermission(String string) {
        super(string);
        if (!string.equals("attachVirtualMachine") && !string.equals("createAttachProvider")) {
            throw new IllegalArgumentException("name: " + string);
        }
    }

    public AttachPermission(String string, String string2) {
        super(string);
        if (!string.equals("attachVirtualMachine") && !string.equals("createAttachProvider")) {
            throw new IllegalArgumentException("name: " + string);
        }
        if (string2 != null && string2.length() > 0) {
            throw new IllegalArgumentException("actions: " + string2);
        }
    }
}

