/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.javadoc;

import java.io.File;

public interface SourcePosition {
    public File file();

    public int line();

    public int column();

    public String toString();
}

