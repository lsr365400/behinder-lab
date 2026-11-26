/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi.connect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import jdk.Exported;

@Exported
public class IllegalConnectorArgumentsException
extends Exception {
    private static final long serialVersionUID = -3042212603611350941L;
    List<String> names;

    public IllegalConnectorArgumentsException(String string, String string2) {
        super(string);
        this.names = new ArrayList<String>(1);
        this.names.add(string2);
    }

    public IllegalConnectorArgumentsException(String string, List<String> list) {
        super(string);
        this.names = new ArrayList<String>(list);
    }

    public List<String> argumentNames() {
        return Collections.unmodifiableList(this.names);
    }
}

