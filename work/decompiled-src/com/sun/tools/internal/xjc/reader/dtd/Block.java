/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.xjc.reader.dtd;

import com.sun.tools.internal.xjc.reader.dtd.Element;
import java.util.LinkedHashSet;
import java.util.Set;

final class Block {
    final boolean isOptional;
    final boolean isRepeated;
    final Set<Element> elements = new LinkedHashSet<Element>();

    Block(boolean optional, boolean repeated) {
        this.isOptional = optional;
        this.isRepeated = repeated;
    }
}

