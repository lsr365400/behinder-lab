/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.runtime;

import javax.xml.bind.DatatypeConverter;
import javax.xml.bind.annotation.adapters.XmlAdapter;

public class ZeroOneBooleanAdapter
extends XmlAdapter<String, Boolean> {
    @Override
    public Boolean unmarshal(String v) {
        if (v == null) {
            return null;
        }
        return DatatypeConverter.parseBoolean(v);
    }

    @Override
    public String marshal(Boolean v) {
        if (v == null) {
            return null;
        }
        if (v.booleanValue()) {
            return "1";
        }
        return "0";
    }
}

