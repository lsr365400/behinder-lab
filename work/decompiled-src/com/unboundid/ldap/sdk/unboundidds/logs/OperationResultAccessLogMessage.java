/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.logs;

import com.unboundid.ldap.sdk.unboundidds.logs.MinimalOperationResultAccessLogMessage;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.util.List;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.INTERFACE_THREADSAFE)
public interface OperationResultAccessLogMessage
extends MinimalOperationResultAccessLogMessage {
    @Nullable
    public Long getIntermediateResponsesReturned();

    @NotNull
    public List<String> getResponseControlOIDs();

    @NotNull
    public List<String> getServersAccessed();

    @Nullable
    public String getIntermediateClientResult();
}

