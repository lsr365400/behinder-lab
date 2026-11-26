/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.gbind;

import com.sun.tools.internal.xjc.reader.gbind.Element;

public final class SourceNode
extends Element {
    public String toString() {
        return "#source";
    }

    @Override
    boolean isSource() {
        return true;
    }
}

