/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.parser;

import com.sun.tools.hat.internal.parser.ReadBuffer;
import java.io.IOException;
import java.io.RandomAccessFile;

class FileReadBuffer
implements ReadBuffer {
    private RandomAccessFile file;

    FileReadBuffer(RandomAccessFile randomAccessFile) {
        this.file = randomAccessFile;
    }

    private void seek(long l) throws IOException {
        this.file.getChannel().position(l);
    }

    @Override
    public synchronized void get(long l, byte[] byArray) throws IOException {
        this.seek(l);
        this.file.read(byArray);
    }

    @Override
    public synchronized char getChar(long l) throws IOException {
        this.seek(l);
        return this.file.readChar();
    }

    @Override
    public synchronized byte getByte(long l) throws IOException {
        this.seek(l);
        return (byte)this.file.read();
    }

    @Override
    public synchronized short getShort(long l) throws IOException {
        this.seek(l);
        return this.file.readShort();
    }

    @Override
    public synchronized int getInt(long l) throws IOException {
        this.seek(l);
        return this.file.readInt();
    }

    @Override
    public synchronized long getLong(long l) throws IOException {
        this.seek(l);
        return this.file.readLong();
    }
}

