/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.logs;

import com.unboundid.ldap.sdk.unboundidds.logs.AccessLogMessageType;
import com.unboundid.ldap.sdk.unboundidds.logs.ExtendedRequestAccessLogMessage;
import com.unboundid.ldap.sdk.unboundidds.logs.LogException;
import com.unboundid.ldap.sdk.unboundidds.logs.LogMessage;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ExtendedForwardAccessLogMessage
extends ExtendedRequestAccessLogMessage {
    private static final long serialVersionUID = -5613225815966193548L;
    @Nullable
    private final Integer targetPort;
    @Nullable
    private final String targetHost = this.getNamedValue("targetHost");
    @Nullable
    private final String targetProtocol;

    public ExtendedForwardAccessLogMessage(@NotNull String s) throws LogException {
        this(new LogMessage(s));
    }

    public ExtendedForwardAccessLogMessage(@NotNull LogMessage m) {
        super(m);
        this.targetPort = this.getNamedValueAsInteger("targetPort");
        this.targetProtocol = this.getNamedValue("targetProtocol");
    }

    @Nullable
    public String getTargetHost() {
        return this.targetHost;
    }

    @Nullable
    public Integer getTargetPort() {
        return this.targetPort;
    }

    @Nullable
    public String getTargetProtocol() {
        return this.targetProtocol;
    }

    @Override
    @NotNull
    public AccessLogMessageType getMessageType() {
        return AccessLogMessageType.FORWARD;
    }
}

