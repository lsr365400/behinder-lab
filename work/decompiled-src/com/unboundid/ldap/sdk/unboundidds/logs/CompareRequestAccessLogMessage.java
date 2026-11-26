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
public class CompareRequestAccessLogMessage
extends OperationRequestAccessLogMessage {
    private static final long serialVersionUID = 5478010218343234128L;
    @Nullable
    private final String attributeName;
    @Nullable
    private final String dn = this.getNamedValue("dn");

    public CompareRequestAccessLogMessage(@NotNull String s) throws LogException {
        this(new LogMessage(s));
    }

    public CompareRequestAccessLogMessage(@NotNull LogMessage m) {
        super(m);
        this.attributeName = this.getNamedValue("attr");
    }

    @Nullable
    public final String getDN() {
        return this.dn;
    }

    @Nullable
    public final String getAttributeName() {
        return this.attributeName;
    }

    @Override
    @NotNull
    public final AccessLogOperationType getOperationType() {
        return AccessLogOperationType.COMPARE;
    }
}

