/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.unboundid.ldap.sdk;

import com.unboundid.ldap.protocol.LDAPResponse;
import com.unboundid.ldap.sdk.ResultCode;
import com.unboundid.util.InternalUseOnly;
import com.unboundid.util.NotMutable;
import com.unboundid.util.NotNull;
import com.unboundid.util.Nullable;
import com.unboundid.util.ThreadSafety;
import com.unboundid.util.ThreadSafetyLevel;
import java.io.Serializable;

@InternalUseOnly
@NotMutable
@ThreadSafety(level=ThreadSafetyLevel.COMPLETELY_THREADSAFE)
final class ConnectionClosedResponse
implements LDAPResponse,
Serializable {
    private static final long serialVersionUID = -3931112652935496193L;
    @NotNull
    private final ResultCode resultCode;
    @Nullable
    private final String message;

    ConnectionClosedResponse(@NotNull ResultCode resultCode, @Nullable String message) {
        this.resultCode = resultCode;
        this.message = message;
    }

    @Override
    public int getMessageID() {
        return -1;
    }

    @Nullable
    String getMessage() {
        return this.message;
    }

    @NotNull
    ResultCode getResultCode() {
        return this.resultCode;
    }

    @NotNull
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        this.toString(buffer);
        return buffer.toString();
    }

    @Override
    public void toString(@NotNull StringBuilder buffer) {
        buffer.append("ConnectionClosedResponse(resultCode='");
        buffer.append(this.resultCode);
        buffer.append('\'');
        if (this.message != null) {
            buffer.append(", message='");
            buffer.append(this.message);
            buffer.append('\'');
        }
        buffer.append(')');
    }
}

