/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.xmlschema.bindinfo;

import javax.xml.bind.annotation.XmlEnum;

@XmlEnum
public enum EnumMemberMode {
    SKIP,
    ERROR,
    GENERATE;


    public EnumMemberMode getModeWithEnum() {
        if (this == SKIP) {
            return ERROR;
        }
        return this;
    }
}

