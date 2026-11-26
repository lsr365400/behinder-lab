/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.OutputStream;
import java.io.PrintStream;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class NullOutputStream
extends OutputStream {
    @NotNull
    private static final NullOutputStream INSTANCE = new NullOutputStream();
    @NotNull
    private static final PrintStream PRINT_STREAM = new PrintStream(INSTANCE);

    @NotNull
    public static NullOutputStream getInstance() {
        return INSTANCE;
    }

    @NotNull
    public static PrintStream getPrintStream() {
        return PRINT_STREAM;
    }

    @Override
    public void close() {
    }

    @Override
    public void flush() {
    }

    @Override
    public void write(@NotNull byte[] b) {
    }

    @Override
    public void write(@NotNull byte[] b, int off, int len) {
    }

    @Override
    public void write(int b) {
    }
}

