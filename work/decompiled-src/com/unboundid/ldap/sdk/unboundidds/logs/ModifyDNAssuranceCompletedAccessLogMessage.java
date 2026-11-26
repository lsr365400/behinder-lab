/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.logs;

import com.unboundid.ldap.sdk.unboundidds.logs.AccessLogMessageType;
import com.unboundid.ldap.sdk.unboundidds.logs.LogException;
import com.unboundid.ldap.sdk.unboundidds.logs.LogMessage;
import com.unboundid.ldap.sdk.unboundidds.logs.ModifyDNResultAccessLogMessage;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public final class ModifyDNAssuranceCompletedAccessLogMessage
extends ModifyDNResultAccessLogMessage {
    private static final long serialVersionUID = 7999628814120272821L;
    @Nullable
    private final Boolean localAssuranceSatisfied = this.getNamedValueAsBoolean("localAssuranceSatisfied");
    @Nullable
    private final Boolean remoteAssuranceSatisfied = this.getNamedValueAsBoolean("remoteAssuranceSatisfied");
    @Nullable
    private final String serverAssuranceResults = this.getNamedValue("serverAssuranceResults");

    public ModifyDNAssuranceCompletedAccessLogMessage(@NotNull String s) throws LogException {
        this(new LogMessage(s));
    }

    public ModifyDNAssuranceCompletedAccessLogMessage(@NotNull LogMessage m) {
        super(m);
    }

    @Nullable
    public Boolean getLocalAssuranceSatisfied() {
        return this.localAssuranceSatisfied;
    }

    @Nullable
    public Boolean getRemoteAssuranceSatisfied() {
        return this.remoteAssuranceSatisfied;
    }

    @Nullable
    public String getServerAssuranceResults() {
        return this.serverAssuranceResults;
    }

    @Override
    @NotNull
    public AccessLogMessageType getMessageType() {
        return AccessLogMessageType.ASSURANCE_COMPLETE;
    }
}

