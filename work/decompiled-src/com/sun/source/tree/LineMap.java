/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.source.tree;

import jdk.Exported;

@Exported
public interface LineMap {
    public long getStartPosition(long var1);

    public long getPosition(long var1, long var3);

    public long getLineNumber(long var1);

    public long getColumnNumber(long var1);
}

