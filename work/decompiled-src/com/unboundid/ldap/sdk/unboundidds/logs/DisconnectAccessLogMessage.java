/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.logs;

import com.unboundid.ldap.sdk.unboundidds.logs.AccessLogMessage;
import com.unboundid.ldap.sdk.unboundidds.logs.AccessLogMessageType;
import com.unboundid.ldap.sdk.unboundidds.logs.LogException;
import com.unboundid.ldap.sdk.unboundidds.logs.LogMessage;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class DisconnectAccessLogMessage
extends AccessLogMessage {
    private static final long serialVersionUID = -6224280874144845557L;
    @Nullable
    private final String message;
    @Nullable
    private final String reason = this.getNamedValue("reason");

    public DisconnectAccessLogMessage(@NotNull String s) throws LogException {
        this(new LogMessage(s));
    }

    public DisconnectAccessLogMessage(@NotNull LogMessage m) {
        super(m);
        this.message = this.getNamedValue("msg");
    }

    @Nullable
    public String getDisconnectReason() {
        return this.reason;
    }

    @Nullable
    public String getMessage() {
        return this.message;
    }

    @Override
    @NotNull
    public AccessLogMessageType getMessageType() {
        return AccessLogMessageType.DISCONNECT;
    }
}

