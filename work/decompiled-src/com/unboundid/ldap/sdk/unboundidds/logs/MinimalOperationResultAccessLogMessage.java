/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.logs;

import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.List;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_THREADSAFE)
public interface MinimalOperationResultAccessLogMessage {
    @Nullable
    public ResultCode getResultCode();

    @Nullable
    public String getDiagnosticMessage();

    @Nullable
    public String getAdditionalInformation();

    @Nullable
    public String getMatchedDN();

    @NotNull
    public List<String> getReferralURLs();

    @Nullable
    public Double getProcessingTimeMillis();

    @Nullable
    public Double getQueueTimeMillis();
}

