/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.parser;

import com.sun.tools.hat.internal.parser.PositionInputStream;
import java.io.DataInputStream;
import java.io.InputStream;

public class PositionDataInputStream
extends DataInputStream {
    public PositionDataInputStream(InputStream inputStream2) {
        super(inputStream2 instanceof PositionInputStream ? inputStream2 : new PositionInputStream(inputStream2));
    }

    @Override
    public boolean markSupported() {
        return false;
    }

    @Override
    public void mark(int n) {
        throw new UnsupportedOperationException("mark");
    }

    @Override
    public void reset() {
        throw new UnsupportedOperationException("reset");
    }

    public long position() {
        return ((PositionInputStream)this.in).position();
    }
}

