/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.logs;

import com.unboundid.util.LDAPSDKException;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import com.unboundid.util.Validator;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class LogException
extends LDAPSDKException {
    private static final long serialVersionUID = -5936254058683765082L;
    @NotNull
    private final String logMessage;

    public LogException(@NotNull String logMessage, @NotNull String explanation) {
        this(logMessage, explanation, null);
    }

    public LogException(@NotNull String logMessage, @NotNull String explanation, @Nullable Throwable cause) {
        super(explanation, cause);
        Validator.ensureNotNull(logMessage, explanation);
        this.logMessage = logMessage;
    }

    @NotNull
    public String getLogMessage() {
        return this.logMessage;
    }
}

