/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk.unboundidds.logs;

import com.unboundid.ldap.sdk.unboundidds.logs.AccessLogMessage;
import com.unboundid.ldap.sdk.unboundidds.logs.AccessLogOperationType;
import com.unboundid.ldap.sdk.unboundidds.logs.LogMessage;
import com.unboundid.util.NotExtensible;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;

@NotExtensible
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
public abstract class OperationAccessLogMessage
extends AccessLogMessage {
    private static final long serialVersionUID = 5311424730889643655L;
    @Nullable
    private final Integer messageID = this.getNamedValueAsInteger("msgID");
    @Nullable
    private final Long operationID = this.getNamedValueAsLong("op");
    @Nullable
    private final Long triggeredByConnectionID = this.getNamedValueAsLong("triggeredByConn");
    @Nullable
    private final Long triggeredByOperationID = this.getNamedValueAsLong("triggeredByOp");
    @Nullable
    private final String origin = this.getNamedValue("origin");

    protected OperationAccessLogMessage(@NotNull LogMessage m) {
        super(m);
    }

    @Nullable
    public final Long getOperationID() {
        return this.operationID;
    }

    @Nullable
    public final Long getTriggeredByConnectionID() {
        return this.triggeredByConnectionID;
    }

    @Nullable
    public final Long getTriggeredByOperationID() {
        return this.triggeredByOperationID;
    }

    @Nullable
    public final Integer getMessageID() {
        return this.messageID;
    }

    @Nullable
    public final String getOrigin() {
        return this.origin;
    }

    @NotNull
    public abstract AccessLogOperationType getOperationType();
}

