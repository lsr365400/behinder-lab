/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.util;

import com.unboundid.util.LDAPSDKRuntimeException;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.StaticUtils;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class LDAPSDKUsageException
extends LDAPSDKRuntimeException {
    private static final long serialVersionUID = 4488711069492709961L;

    public LDAPSDKUsageException(@NotNull String message) {
        super(message);
    }

    public LDAPSDKUsageException(@NotNull String message, @Nullable Throwable cause) {
        super(message, cause);
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("LDAPSDKUsageException(message='");
        buffer.append(this.getMessage());
        buffer.append('\'');
        Throwable cause = this.getCause();
        if (cause != null) {
            buffer.append(", cause=");
            buffer.append(StaticUtils.getExceptionMessage(cause));
        }
        buffer.append(')');
    }
}

