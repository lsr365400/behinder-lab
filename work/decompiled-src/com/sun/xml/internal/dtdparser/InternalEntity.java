/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.xml.internal.dtdparser;

import com.sun.xml.internal.dtdparser.EntityDecl;

final class InternalEntity
extends EntityDecl {
    char[] buf;

    InternalEntity(String name, char[] value) {
        this.name = name;
        this.buf = value;
    }
}

