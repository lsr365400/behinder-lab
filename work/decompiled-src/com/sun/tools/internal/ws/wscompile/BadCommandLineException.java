/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.internal.ws.wscompile;

import com.sun.istack.internal.Nullable;
import com.sun.tools.internal.ws.wscompile.Options;

public class BadCommandLineException
extends Exception {
    private transient Options options;

    public BadCommandLineException(String msg) {
        super(msg);
    }

    public BadCommandLineException(String message, Throwable cause) {
        super(message, cause);
    }

    public BadCommandLineException() {
        this((String)null);
    }

    public void initOptions(Options opt) {
        assert (this.options == null);
        this.options = opt;
    }

    @Nullable
    public Options getOptions() {
        return this.options;
    }
}

