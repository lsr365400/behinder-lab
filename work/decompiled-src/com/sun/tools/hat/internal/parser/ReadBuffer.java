/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.parser;

import java.io.IOException;

public interface ReadBuffer {
    public void get(long var1, byte[] var3) throws IOException;

    public char getChar(long var1) throws IOException;

    public byte getByte(long var1) throws IOException;

    public short getShort(long var1) throws IOException;

    public int getInt(long var1) throws IOException;

    public long getLong(long var1) throws IOException;
}

