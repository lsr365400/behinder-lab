/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.logs;

import com.unboundid.ldap.sdk.unboundidds.logs.AccessLogOperationType;
import com.unboundid.ldap.sdk.unboundidds.logs.LogException;
import com.unboundid.ldap.sdk.unboundidds.logs.LogMessage;
import com.unboundid.ldap.sdk.unboundidds.logs.OperationRequestAccessLogMessage;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotExtensible
@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public class ExtendedRequestAccessLogMessage
extends OperationRequestAccessLogMessage {
    private static final long serialVersionUID = -4278715896574532061L;
    @Nullable
    private final String requestOID = this.getNamedValue("requestOID");
    @Nullable
    private final String requestType = this.getNamedValue("requestType");

    public ExtendedRequestAccessLogMessage(@NotNull String s) throws LogException {
        this(new LogMessage(s));
    }

    public ExtendedRequestAccessLogMessage(@NotNull LogMessage m) {
        super(m);
    }

    @Nullable
    public final String getRequestOID() {
        return this.requestOID;
    }

    @Nullable
    public final String getRequestType() {
        return this.requestType;
    }

    @Override
    @NotNull
    public final AccessLogOperationType getOperationType() {
        return AccessLogOperationType.EXTENDED;
    }
}

