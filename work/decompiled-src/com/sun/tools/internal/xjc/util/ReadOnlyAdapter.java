/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.util;

import javax.xml.bind.annotation.adapters.XmlAdapter;

public abstract class ReadOnlyAdapter<OnTheWire, InMemory>
extends XmlAdapter<OnTheWire, InMemory> {
    @Override
    public final OnTheWire marshal(InMemory onTheWire) {
        return null;
    }
}

