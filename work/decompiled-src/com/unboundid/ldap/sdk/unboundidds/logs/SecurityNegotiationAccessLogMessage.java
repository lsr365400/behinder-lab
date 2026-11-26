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
public final class SecurityNegotiationAccessLogMessage
extends AccessLogMessage {
    private static final long serialVersionUID = -8588250275523891216L;
    @Nullable
    private final String cipher;
    @Nullable
    private final String protocol = this.getNamedValue("protocol");

    public SecurityNegotiationAccessLogMessage(@NotNull String s) throws LogException {
        this(new LogMessage(s));
    }

    public SecurityNegotiationAccessLogMessage(@NotNull LogMessage m) {
        super(m);
        this.cipher = this.getNamedValue("cipher");
    }

    @Nullable
    public String getProtocol() {
        return this.protocol;
    }

    @Nullable
    public String getCipher() {
        return this.cipher;
    }

    @Override
    @NotNull
    public AccessLogMessageType getMessageType() {
        return AccessLogMessageType.SECURITY_NEGOTIATION;
    }
}

