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
public final class ClientCertificateAccessLogMessage
extends AccessLogMessage {
    private static final long serialVersionUID = -2585979292882352926L;
    @Nullable
    private final String issuerSubject;
    @Nullable
    private final String peerSubject = this.getNamedValue("peerSubject");

    public ClientCertificateAccessLogMessage(@NotNull String s) throws LogException {
        this(new LogMessage(s));
    }

    public ClientCertificateAccessLogMessage(@NotNull LogMessage m) {
        super(m);
        this.issuerSubject = this.getNamedValue("issuerSubject");
    }

    @Nullable
    public String getPeerSubject() {
        return this.peerSubject;
    }

    @Nullable
    public String getIssuerSubject() {
        return this.issuerSubject;
    }

    @Override
    @NotNull
    public AccessLogMessageType getMessageType() {
        return AccessLogMessageType.CLIENT_CERTIFICATE;
    }
}

