/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util.args;

import com.unboundid.util.LDAPSDKException;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ArgumentException
extends LDAPSDKException {
    private static final long serialVersionUID = 8353938257797371099L;

    public ArgumentException(@NotNull String message) {
        super(message);
    }

    public ArgumentException(@NotNull String message, @Nullable Throwable cause) {
        super(message, cause);
    }
}

