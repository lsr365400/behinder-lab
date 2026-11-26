/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.jdi;

import com.sun.jdi.ObjectReference;
import jdk.Exported;

@Exported
public interface StringReference
extends ObjectReference {
    public String value();
}

